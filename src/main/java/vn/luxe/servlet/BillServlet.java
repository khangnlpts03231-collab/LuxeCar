// Phụ trách: Nguyễn Quang Khải.
package vn.luxe.servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.SQLException;
import java.util.*;
import vn.luxe.dao.BillDAO;
import vn.luxe.model.*;
import vn.luxe.model.BillFilter;
import vn.luxe.util.*;

@WebServlet({"/customer/bills", "/employee/bills", "/manager/bills", "/employee/payments", "/manager/refunds"})
@MultipartConfig(maxFileSize = 5000000, maxRequestSize = 6000000)
public class BillServlet extends WebServletBase {
  private final BillDAO dao = new BillDAO();

  @Override
  protected void doGet(HttpServletRequest r, HttpServletResponse s)
      throws ServletException, IOException {
    try {
      User u = AuthUtil.user(r);
      if (r.getServletPath().endsWith("/payments")) {
        go(r, s, "/" + u.getRole() + "/bills");
        return;
      }
      boolean payments = false;
      boolean queue = r.getServletPath().equals("/manager/refunds");
      r.setAttribute("payments", payments);
      r.setAttribute("queue", queue);
      if (r.getParameter("id") != null) {
        int id = ParamUtil.id(r, "id");
        Bill bill = dao.find(u, id);
        InvoiceUtil.prepare(bill);
        List<Refund> refunds = dao.refunds(id);
        boolean blocked = false;
        for (Refund f : refunds) {
          f.setStatusLabel(InvoiceUtil.refundStatus(f.getStatus()));
          if (!Set.of("settled", "rejected").contains(f.getStatus())) blocked = true;
        }
        r.setAttribute("bill", bill);
        r.setAttribute("refunds", refunds);
        r.setAttribute("blocked", blocked);
        r.setAttribute("history", dao.history(id));
        r.setAttribute("due", PaymentUtil.due(bill));
        r.setAttribute("transferNote", PaymentUtil.note(bill));
        if ("manager".equals(u.getRole())) {
          r.setAttribute("activeStaff", dao.activeEmployees());
        }
        if (r.getParameter("proof") != null) {
          int fId = ParamUtil.id(r, "proof");
          for (Refund f : refunds)
            if (f.getId() == fId && f.getProofFile() != null) {
              java.nio.file.Path path =
                  MediaServlet.directory.resolve("returns").resolve(f.getProofFile());
              if (java.nio.file.Files.isRegularFile(path)) {
                s.setContentType("image/png");
                java.nio.file.Files.copy(path, s.getOutputStream());
                return;
              }
            }
          s.sendError(404);
          return;
        }
        if (r.getParameter("confirm") != null) {
          Receipt receipt = pending(r);
          if (!(receipt.getId() == id) || !receipt.getKey().equals(r.getParameter("confirm")))
            throw new IllegalArgumentException("Phiên xác nhận không hợp lệ.");
          r.setAttribute("receipt", receipt);
          view(r, s, "receipt-confirm");
          return;
        }
        view(r, s, "bill");
        return;
      }
      r.setAttribute("listPath", r.getServletPath());
      if (queue) {
        List<Refund> reviews = dao.allRefunds();
        for (Refund f : reviews) f.setStatusLabel(InvoiceUtil.refundStatus(f.getStatus()));
        r.setAttribute("reviews", reviews);
      } else {
        BillFilter filter = BillFilter.read(r, u, payments);
        BillTotals totals = dao.searchTotals(u, filter);
        Pager pager = new Pager(r.getParameter("page"), totals.getTotal());
        List<Bill> rows = dao.search(u, filter, pager.getOffset(), pager.getSize());
        for (Bill b : rows) InvoiceUtil.prepare(b);
        r.setAttribute("bills", rows);
        r.setAttribute("totals", totals);
        r.setAttribute("pager", pager);
        r.setAttribute("tab", filter.getPayment());
        if (u.getRole().equals("manager")) {
          r.setAttribute("invoiceStaff", dao.invoiceStaff());
          r.setAttribute("activeStaff", dao.activeEmployees());
        }
      }
      view(r, s, "bills");
    } catch (SQLException | IllegalArgumentException e) {
      problem(r, s, e);
    }
  }

  @SuppressWarnings("unchecked")
  private Receipt pending(HttpServletRequest r) {
    Receipt receipt = (Receipt) r.getSession().getAttribute("receipt");
    if (receipt == null || System.currentTimeMillis() - receipt.getAt() > 600000)
      throw new IllegalArgumentException("Phiên xác nhận đã hết hạn. Mở lại hóa đơn.");
    return receipt;
  }

  private String channel(HttpServletRequest r) {
    String channel = ParamUtil.text(r, "channel");
    if (!Set.of("cash", "qr").contains(channel))
      throw new IllegalArgumentException("Chọn tiền mặt hoặc chuyển khoản.");
    return channel;
  }

  @Override
  protected void doPost(HttpServletRequest r, HttpServletResponse s)
      throws ServletException, IOException {
    User u = AuthUtil.user(r);
    boolean customer = u.getRole().equals("customer");
    String proof = null;
    try {
      int id = ParamUtil.id(r, "id");
      String action = ParamUtil.text(r, "action");
      Bill bill = dao.find(u, id);
      if (action.equals("cancel"))
        dao.requestCancel(u, id, ParamUtil.field(r, "reason", "lý do hủy", 255));
      else if (customer) {
        switch (action) {
          case "transfer":
            dao.notifyTransfer(u, id);
            break;
          case "accept_refund":
            {
              if (r.getParameter("agree_amount") == null)
                throw new IllegalArgumentException(
                    "Cần xác nhận đã kiểm tra khoản bồi thường và tiền hoàn.");
              dao.customerDecision(
                  u, id, ParamUtil.id(r, "refund"), true, "", ParamUtil.text(r, "proposal"));
              break;
            }
          case "dispute":
            dao.customerDecision(
                u,
                id,
                ParamUtil.id(r, "refund"),
                false,
                ParamUtil.field(r, "reason", "lý do xem xét lại", 255),
                ParamUtil.text(r, "proposal"));
            break;
          default:
            throw new IllegalArgumentException("Khách không được thực hiện thao tác này.");
        }
      } else {
        switch (action) {
          case "accept_invoice":
            dao.acceptInvoice(u, id);
            break;
          case "out_of_stock":
            dao.cancelOutOfStock(
                u, id, ParamUtil.field(r, "reason", "nội dung báo hết xe cho khách", 255));
            break;
          case "assign_employee":
            dao.assignEmployee(u, id, ParamUtil.id(r, "employee_id"));
            if ("list".equals(ParamUtil.text(r, "return_to"))) {
              go(r, s, "/manager/bills?assigned=1");
              return;
            }
            break;
          case "clear_transfer":
            dao.clearTransferNotice(u, id, ParamUtil.field(r, "reason", "kết quả đối chiếu", 255));
            break;
          case "prepare_receipt":
            {
              String stage = ParamUtil.text(r, "stage");
              if (!Set.of("deposit", "final").contains(stage))
                throw new IllegalArgumentException("Khoản thu không hợp lệ.");
              Receipt receipt = new Receipt();
              receipt.setId(id);
              receipt.setKey(UUID.randomUUID().toString());
              receipt.setStage(stage);
              receipt.setChannel(channel(r));
              receipt.setAmount(
                  stage.equals("deposit") ? bill.getExpectedDeposit() : bill.getBalance());
              receipt.setPhase(1);
              receipt.setAt(System.currentTimeMillis());
              r.getSession().setAttribute("receipt", receipt);
              go(r, s, "/employee/bills?id=" + id + "&confirm=" + receipt.getKey());
              return;
            }
          case "review_receipt":
          case "commit_receipt":
            {
              Receipt receipt = pending(r);
              if (!(receipt.getId() == id)
                  || !receipt.getKey().equals(ParamUtil.text(r, "confirmation")))
                throw new IllegalArgumentException("Phiên xác nhận không hợp lệ.");
              if (action.equals("review_receipt")) {
                if (!(receipt.getPhase() == 1))
                  throw new IllegalArgumentException("Bước xác nhận đã thay đổi.");
                receipt.setPhase(2);
                go(r, s, "/employee/bills?id=" + id + "&confirm=" + receipt.getKey());
                return;
              }
              if (!(receipt.getPhase() == 2))
                throw new IllegalArgumentException("Cần hoàn thành hai bước xác nhận.");
              dao.confirm(u, id, receipt.getStage(), receipt.getChannel(), receipt.getAmount());
              r.getSession().removeAttribute("receipt");
              break;
            }
          case "handover":
            dao.handover(u, id);
            break;
          case "receive_request":
            dao.receiveRequest(u, id, ParamUtil.id(r, "refund"));
            break;
          case "inspect":
            {
              Part part =
                  r.getContentType() != null && r.getContentType().startsWith("multipart/")
                      ? r.getPart("proof_photo")
                      : null;
              if (part != null && part.getSize() > 0) proof = MediaServlet.storeProof(part);
              dao.reviewReturn(
                  u,
                  id,
                  ParamUtil.id(r, "refund"),
                  ParamUtil.field(r, "condition", "tình trạng xe", 255),
                  ParamUtil.money(r, "amount"),
                  r.getParameter("received") != null,
                  r.getParameter("saleable") != null,
                  proof);
              break;
            }
          case "approve":
          case "reject":
            dao.decide(
                u,
                id,
                ParamUtil.id(r, "refund"),
                ParamUtil.money(r, "amount"),
                action.equals("approve"));
            break;
          case "settle":
            dao.settle(u, id, ParamUtil.id(r, "refund"));
            break;
          default:
            throw new IllegalArgumentException("Thao tác không hợp lệ.");
        }
      }
      String path = "/" + u.getRole() + "/bills";
      if ("chat".equals(ParamUtil.text(r, "return_to")))
        path = customer ? "/customer/messages" : "/employee/messages";
      go(r, s, path + "?id=" + id);
    } catch (SQLException | IllegalArgumentException e) {
      if (proof != null)
        java.nio.file.Files.deleteIfExists(
            MediaServlet.directory.resolve("returns").resolve(proof));
      problem(r, s, e);
    }
  }
}
