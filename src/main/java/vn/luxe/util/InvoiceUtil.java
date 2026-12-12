// Phụ trách: Nguyễn Lâm Phú Khang.
package vn.luxe.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import jakarta.servlet.ServletContext;
import java.io.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.*;
import java.util.*;
import org.apache.poi.xwpf.usermodel.*;
import vn.luxe.model.Bill;

/** Cùng dữ liệu hóa đơn cho màn hình, PDF và Word; không truy vấn SQL trong lớp này. */
public final class InvoiceUtil {
  public static String text(String value) {
    return Objects.toString(value, "");
  }

  public static String money(Object value) {
    return NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(value) + " đ";
  }

  /** Rút gọn số tiền lớn (VD: 15.200.000.000 -> 15,2 tỷ ₫) cho màn hình tổng báo cáo. */
  public static String compactMoney(BigDecimal value) {
    if (value == null) return "0 ₫";
    BigDecimal abs = value.abs();
    String sign = value.signum() < 0 ? "-" : "";
    BigDecimal billion = new BigDecimal("1000000000");
    BigDecimal million = new BigDecimal("1000000");
    if (abs.compareTo(billion) >= 0) {
      BigDecimal scaled =
          abs.divide(billion, 2, java.math.RoundingMode.HALF_UP).stripTrailingZeros();
      return sign + scaled.toPlainString().replace('.', ',') + " tỷ ₫";
    }
    if (abs.compareTo(million) >= 0) {
      BigDecimal scaled =
          abs.divide(million, 1, java.math.RoundingMode.HALF_UP).stripTrailingZeros();
      return sign + scaled.toPlainString().replace('.', ',') + " triệu ₫";
    }
    return NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(value) + " ₫";
  }

  public static String status(Object value) {
    switch (Objects.toString(value, "")) {
      case "processing":
        return "Đang xử lý";
      case "delivering":
        return "Đang bàn giao";
      case "delivered":
        return "Đã bàn giao";
      case "cancelled":
        return "Đã hủy";
      default:
        return "Đang xử lý";
    }
  }

  public static String refundStatus(Object value) {
    switch (Objects.toString(value, "")) {
      case "requested":
        return "Chờ tiếp nhận";
      case "waiting_return":
        return "Chờ nhận lại xe";
      case "review":
        return "Chờ quản lý duyệt";
      case "customer":
        return "Chờ khách xác nhận";
      case "approved":
        return "Chờ hoàn tiền";
      case "settled":
        return "Hoàn tất";
      default:
        return "Đã từ chối";
    }
  }

  public static String date(Bill b) {
    LocalDate d = b.getCreatedAt().toLocalDateTime().toLocalDate();
    return String.format(
        "Ngày %02d tháng %02d năm %04d", d.getDayOfMonth(), d.getMonthValue(), d.getYear());
  }

  public static void prepare(Bill b) {
    b.setDateLine(date(b));
    b.setStatusLabel(status(b.getDeliveryStatus()));
  }

  private static String[][] details(Bill b) {
    return new String[][] {
      {"Mã hóa đơn", "LM-" + b.getId()},
      {"Họ và tên người mua", text(b.getCustomerName())},
      {"Số điện thoại", text(b.getPhone())},
      {"CCCD", text(b.getCccd())},
      {"Địa chỉ hiện tại", text(b.getBuyerAddress())},
      {"Nhân viên phụ trách", text(b.getEmployeeName())},
      {"Trạng thái hóa đơn", status(b.getDeliveryStatus())}
    };
  }

  private static String[][] amounts(Bill b) {
    BigDecimal paid = (b.getDepositAmount()).add(b.getFinalAmount());
    return new String[][] {
      {"Giá chốt bán", money(b.getSalePrice())},
      {
        "Hình thức mua",
        b.getPaymentMode().equals("deposit") ? "Cọc một lần rồi tất toán" : "Trả thẳng"
      },
      {
        "Tiền cọc đăng ký",
        money(b.getPaymentMode().equals("deposit") ? b.getExpectedDeposit() : BigDecimal.ZERO)
      },
      {"Đã thu", money(paid)},
      {
        "Còn phải trả",
        money(b.getDeliveryStatus().equals("cancelled") ? BigDecimal.ZERO : b.getBalance())
      }
    };
  }

  private static void wordLine(
      XWPFDocument doc, String value, int size, boolean bold, ParagraphAlignment align) {
    XWPFParagraph p = doc.createParagraph();
    p.setAlignment(align);
    p.setSpacingAfter(110);
    XWPFRun run = p.createRun();
    run.setFontFamily("Liberation Serif");
    run.setFontSize(size);
    run.setBold(bold);
    run.setText(value);
  }

  public static void word(Bill b, ServletContext context, OutputStream out) throws IOException {
    try (XWPFDocument doc = new XWPFDocument()) {
      org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr section =
          doc.getDocument().getBody().addNewSectPr();
      org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageSz size = section.addNewPgSz();
      size.setW(java.math.BigInteger.valueOf(11906));
      size.setH(java.math.BigInteger.valueOf(16838));
      org.openxmlformats.schemas.wordprocessingml.x2006.main.CTPageMar margin =
          section.addNewPgMar();
      margin.setTop(java.math.BigInteger.valueOf(900));
      margin.setBottom(java.math.BigInteger.valueOf(900));
      margin.setLeft(java.math.BigInteger.valueOf(1000));
      margin.setRight(java.math.BigInteger.valueOf(1000));
      wordLine(doc, "LUXEMOTOR", 16, true, ParagraphAlignment.LEFT);
      wordLine(doc, context.getInitParameter("contactAddress"), 11, false, ParagraphAlignment.LEFT);
      wordLine(doc, "HÓA ĐƠN MUA XE", 21, true, ParagraphAlignment.CENTER);
      wordLine(doc, date(b), 11, false, ParagraphAlignment.CENTER);
      for (String[] row : details(b))
        wordLine(doc, row[0] + ": " + row[1], 11, false, ParagraphAlignment.LEFT);
      XWPFTable table = doc.createTable(2, 4);
      table.setWidth("100%");
      String[] headers = {"STT", "Xe và màu", "Số lượng", "Thành tiền"};
      String[] values = {
        "1", text(b.getVehicleLabel()) + " · " + text(b.getColor()), "1 xe", money(b.getSalePrice())
      };
      for (int r = 0; r < 2; r++)
        for (int c = 0; c < 4; c++) {
          XWPFTableCell cell = table.getRow(r).getCell(c);
          XWPFParagraph p = cell.getParagraphs().get(0);
          XWPFRun run = p.createRun();
          cell.setWidth(new String[] {"650", "4500", "1100", "3656"}[c]);
          run.setFontFamily("Liberation Serif");
          run.setFontSize(11);
          run.setBold(r == 0);
          run.setText(r == 0 ? headers[c] : values[c]);
          if (r == 0) cell.setColor("EEEAE0");
        }
      doc.createParagraph();
      for (String[] row : amounts(b))
        wordLine(doc, row[0] + ": " + row[1], 11, false, ParagraphAlignment.LEFT);
      wordLine(
          doc,
          "Thông tin người mua và giá bán được ghi nhận tại thời điểm lập hóa đơn.",
          10,
          false,
          ParagraphAlignment.LEFT);
      wordLine(
          doc,
          "Người mua và người bán kiểm tra nội dung trước khi ký.",
          10,
          false,
          ParagraphAlignment.LEFT);
      XWPFTable sign = doc.createTable(1, 2);
      sign.setWidth("100%");
      sign.removeBorders();
      for (int c = 0; c < 2; c++) {
        XWPFParagraph p = sign.getRow(0).getCell(c).getParagraphs().get(0);
        p.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun run = p.createRun();
        run.setFontFamily("Liberation Serif");
        run.setBold(true);
        run.setText(c == 0 ? "NGƯỜI MUA" : "NGƯỜI BÁN");
        run.addBreak();
        run.setText("(Ký, ghi rõ họ tên)");
        run.addBreak();
        run.addBreak();
        run.addBreak();
        run.addBreak();
        run.setText(c == 0 ? text(b.getCustomerName()) : text(b.getEmployeeName()));
      }
      doc.write(out);
    }
  }

  private static Font pdfFont(boolean bold, int size) throws IOException {
    String path = bold ? "/fonts/serif-bold.ttf" : "/fonts/serif.ttf";
    try (InputStream in = InvoiceUtil.class.getResourceAsStream(path)) {
      return new Font(
          BaseFont.createFont(
              path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, in.readAllBytes(), null),
          size);
    }
  }

  public static void pdf(Bill b, ServletContext context, OutputStream out) throws IOException {
    com.lowagie.text.Document doc = new com.lowagie.text.Document(PageSize.A4, 48, 48, 42, 42);
    PdfWriter.getInstance(doc, out);
    doc.open();
    Font regular = pdfFont(false, 11), bold = pdfFont(true, 11);
    doc.add(new Paragraph("LUXEMOTOR", pdfFont(true, 16)));
    doc.add(new Paragraph(context.getInitParameter("contactAddress"), regular));
    Paragraph title = new Paragraph("HÓA ĐƠN MUA XE", pdfFont(true, 21));
    title.setAlignment(Element.ALIGN_CENTER);
    title.setSpacingBefore(20);
    doc.add(title);
    Paragraph date = new Paragraph(date(b), regular);
    date.setAlignment(Element.ALIGN_CENTER);
    date.setSpacingAfter(22);
    doc.add(date);
    for (String[] row : details(b)) {
      Paragraph p = new Paragraph(row[0] + ": " + row[1], regular);
      p.setSpacingAfter(7);
      doc.add(p);
    }
    PdfPTable table = new PdfPTable(new float[] {.5f, 3.5f, .8f, 1.8f});
    table.setWidthPercentage(100);
    table.setSpacingBefore(15);
    table.setSpacingAfter(15);
    for (String h : new String[] {"STT", "Xe và màu", "Số lượng", "Thành tiền"}) {
      PdfPCell cell = new PdfPCell(new Phrase(h, bold));
      cell.setPadding(8);
      cell.setBackgroundColor(new java.awt.Color(238, 234, 224));
      table.addCell(cell);
    }
    for (String value :
        new String[] {
          "1",
          text(b.getVehicleLabel()) + " · " + text(b.getColor()),
          "1 xe",
          money(b.getSalePrice())
        }) {
      PdfPCell cell = new PdfPCell(new Phrase(value, regular));
      cell.setPadding(9);
      table.addCell(cell);
    }
    doc.add(table);
    for (String[] row : amounts(b)) {
      Paragraph p = new Paragraph(row[0] + ": " + row[1], regular);
      p.setSpacingAfter(8);
      doc.add(p);
    }
    Paragraph note =
        new Paragraph(
            "Thông tin người mua và giá bán được ghi nhận tại thời điểm lập hóa đơn.\n"
                + "Người mua và người bán kiểm tra nội dung trước khi ký.",
            pdfFont(false, 10));
    note.setSpacingBefore(10);
    doc.add(note);
    PdfPTable signs = new PdfPTable(2);
    signs.setWidthPercentage(100);
    signs.setSpacingBefore(25);
    for (int i = 0; i < 2; i++) {
      PdfPCell cell = new PdfPCell();
      cell.setBorder(0);
      Paragraph h = new Paragraph(i == 0 ? "NGƯỜI MUA" : "NGƯỜI BÁN", bold);
      h.setAlignment(Element.ALIGN_CENTER);
      cell.addElement(h);
      Paragraph sub = new Paragraph("(Ký, ghi rõ họ tên)", regular);
      sub.setAlignment(Element.ALIGN_CENTER);
      cell.addElement(sub);
      Paragraph name =
          new Paragraph(i == 0 ? text(b.getCustomerName()) : text(b.getEmployeeName()), regular);
      name.setSpacingBefore(65);
      name.setAlignment(Element.ALIGN_CENTER);
      cell.addElement(name);
      signs.addCell(cell);
    }
    doc.add(signs);
    doc.close();
  }
}
