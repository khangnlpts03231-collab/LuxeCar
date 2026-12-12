// Phụ trách: Nguyễn Thành Đạt.
package vn.luxe.servlet;

import com.google.gson.*;
import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;
import vn.luxe.dao.BillDAO;
import vn.luxe.model.*;
import vn.luxe.util.*;

@WebServlet({"/customer/payment-qr", "/customer/payment-check"})
public class PaymentServlet extends WebServletBase {
  private static final HttpClient HTTP =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
  private static final DateTimeFormatter SEPAY_TIME =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  @Override
  protected void doGet(HttpServletRequest r, HttpServletResponse s)
      throws ServletException, IOException {
    if ("/customer/payment-check".equals(r.getServletPath())) {
      checkSepay(r, s);
      return;
    }
    try {
      BillDAO dao = new BillDAO();
      int id = ParamUtil.id(r, "id");
      Bill bill = dao.find(AuthUtil.user(r), id);
      for (Refund refund : dao.refunds(id))
        if (!java.util.Set.of("settled", "rejected").contains(refund.getStatus()))
          throw new IllegalArgumentException("Đơn đang xử lý hủy; không tạo QR thu tiếp.");
      String data = PaymentUtil.payload(getServletContext(), bill);
      com.google.zxing.common.BitMatrix matrix =
          new MultiFormatWriter()
              .encode(
                  data,
                  BarcodeFormat.QR_CODE,
                  400,
                  400,
                  Map.of(
                      EncodeHintType.MARGIN,
                      2,
                      EncodeHintType.ERROR_CORRECTION,
                      com.google.zxing.qrcode.decoder.ErrorCorrectionLevel.M));
      s.setContentType("image/png");
      MatrixToImageWriter.writeToStream(matrix, "PNG", s.getOutputStream());
    } catch (java.sql.SQLException | IllegalArgumentException | WriterException e) {
      s.sendError(400, "Không tạo được QR cho khoản thu này.");
    }
  }

  private void checkSepay(HttpServletRequest r, HttpServletResponse s) throws IOException {
    s.setContentType("application/json; charset=UTF-8");
    s.setHeader("Cache-Control", "no-store");
    try {
      User user = AuthUtil.user(r);
      BillDAO dao = new BillDAO();
      int id = ParamUtil.id(r, "id");
      Bill bill = dao.find(user, id);
      for (Refund refund : dao.refunds(id)) {
        if (!java.util.Set.of("settled", "rejected").contains(refund.getStatus())) {
          writeJson(s, false, false, "Đơn đang xử lý hoàn tiền.");
          return;
        }
      }
      BigDecimal due = PaymentUtil.due(bill);
      if (due.signum() <= 0) {
        writeJson(s, true, false, "Hóa đơn đã ghi nhận thanh toán.");
        return;
      }
      Properties cfg = loadSepayConfig();
      String token = cfg.getProperty("sepay.apiToken", "").trim();
      String account =
          cfg.getProperty(
                  "sepay.accountNumber",
                  String.valueOf(getServletContext().getInitParameter("bankAccount")))
              .trim();
      String apiUrl =
          cfg.getProperty("sepay.apiUrl", "https://my.sepay.vn/userapi/transactions/list").trim();
      if (token.isEmpty() || account.isEmpty()) {
        writeJson(s, false, false, "Chưa cấu hình SePay API Token.");
        return;
      }
      String url =
          apiUrl
              + "?account_number="
              + URLEncoder.encode(account, StandardCharsets.UTF_8)
              + "&limit=20";
      HttpRequest req =
          HttpRequest.newBuilder(URI.create(url))
              .timeout(Duration.ofSeconds(6))
              .header("Authorization", "Bearer " + token)
              .header("Accept", "application/json")
              .GET()
              .build();
      HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
      if (resp.statusCode() != 200) {
        writeJson(s, false, false, "Chờ phản hồi từ SePay.");
        return;
      }
      JsonObject root = JsonParser.parseString(resp.body()).getAsJsonObject();
      if (!root.has("transactions") || !root.get("transactions").isJsonArray()) {
        writeJson(s, false, false, "Chưa thấy giao dịch mới.");
        return;
      }
      String stage =
          ("deposit".equals(bill.getPaymentMode()) && bill.getDepositAt() == null)
              ? "deposit"
              : "final";
      Pattern codePattern =
          Pattern.compile("(^|[^A-Z0-9])LM" + bill.getId() + "([^0-9]|$)", Pattern.CASE_INSENSITIVE);
      LocalDateTime billMinTime =
          bill.getCreatedAt() != null
              ? bill.getCreatedAt().toLocalDateTime().minusMinutes(10)
              : null;
      JsonArray txs = root.getAsJsonArray("transactions");
      for (JsonElement el : txs) {
        if (!el.isJsonObject()) continue;
        JsonObject tx = el.getAsJsonObject();
        BigDecimal amountIn = parseAmount(tx, "amount_in");
        if (amountIn.compareTo(due) < 0) continue;
        String content = textField(tx, "transaction_content");
        if (!codePattern.matcher(content).find()) continue;
        if (billMinTime != null) {
          String txDateStr = textField(tx, "transaction_date");
          if (!txDateStr.isEmpty()) {
            try {
              LocalDateTime txTime = LocalDateTime.parse(txDateStr, SEPAY_TIME);
              if (txTime.isBefore(billMinTime)) continue;
            } catch (Exception ignored) {
              // Giữ linh hoạt nếu định dạng ngày SePay thay đổi.
            }
          }
        }
        String refNo = textField(tx, "reference_number");
        if (refNo.isEmpty()) refNo = textField(tx, "id");
        boolean confirmed = dao.confirmBySepay(user, id, stage, due, refNo);
        if (confirmed) {
          writeJson(s, true, true, "SePay đã tự động xác nhận nhận tiền thành công!");
          return;
        }
      }
      writeJson(s, false, false, "Đang kiểm tra thanh toán...");
    } catch (Exception e) {
      writeJson(s, false, false, "Đang kiểm tra thanh toán...");
    }
  }

  private Properties loadSepayConfig() {
    Properties p = new Properties();
    try (InputStream in = PaymentServlet.class.getResourceAsStream("/sepay.properties")) {
      if (in != null) p.load(in);
    } catch (IOException ignored) {
    }
    String envToken = System.getenv("SEPAY_API_TOKEN");
    if (envToken != null && !envToken.isBlank()) p.setProperty("sepay.apiToken", envToken.trim());
    String envAcc = System.getenv("SEPAY_ACCOUNT_NUMBER");
    if (envAcc != null && !envAcc.isBlank()) p.setProperty("sepay.accountNumber", envAcc.trim());
    return p;
  }

  private BigDecimal parseAmount(JsonObject tx, String key) {
    if (!tx.has(key) || tx.get(key).isJsonNull()) return BigDecimal.ZERO;
    try {
      return new BigDecimal(tx.get(key).getAsString().trim());
    } catch (Exception e) {
      return BigDecimal.ZERO;
    }
  }

  private String textField(JsonObject tx, String key) {
    if (!tx.has(key) || tx.get(key).isJsonNull()) return "";
    return tx.get(key).getAsString().trim();
  }

  private void writeJson(HttpServletResponse s, boolean paid, boolean autoApproved, String message)
      throws IOException {
    JsonObject out = new JsonObject();
    out.addProperty("paid", paid);
    out.addProperty("autoApproved", autoApproved);
    out.addProperty("message", message);
    s.getWriter().write(out.toString());
  }
}
