// Phụ trách: Nguyễn Quang Khải.
package vn.luxe.servlet;

import com.google.gson.Gson;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import vn.luxe.dao.*;
import vn.luxe.model.*;
import vn.luxe.util.*;

@WebServlet({"/customer/messages", "/employee/messages", "/manager/messages"})
public class ChatServlet extends WebServletBase {
  private final ChatDAO chat = new ChatDAO();

  private boolean ajax(HttpServletRequest r) {
    return "json".equals(r.getParameter("format"));
  }

  private void json(HttpServletResponse s, Object data) throws IOException {
    s.setContentType("application/json;charset=UTF-8");
    s.getWriter().write(new Gson().toJson(data));
  }

  @Override
  protected void doGet(HttpServletRequest r, HttpServletResponse s)
      throws ServletException, IOException {
    s.setHeader("Cache-Control", "no-store");
    User u = AuthUtil.user(r);
    try {
      String q = SearchUtil.term(r);
      String page = r.getParameter("page");
      if (q.isEmpty() && (page == null || page.isBlank()) && r.getParameter("id") != null)
        page = Integer.toString(chat.pageFor(u, ParamUtil.id(r, "id")));
      Pager pager = new Pager(page, chat.count(u, q));
      List<Bill> inbox = chat.inbox(u, q, pager.getOffset(), pager.getSize());
      int id =
          r.getParameter("id") == null
              ? (inbox.isEmpty() ? 0 : inbox.get(0).getId())
              : ParamUtil.id(r, "id");
      ChatState state = new ChatState();
      List<Message> messages = List.of();
      if (id > 0) {
        Bill b = chat.find(u, id);
        int after =
            ajax(r) && !ParamUtil.text(r, "after").isEmpty()
                ? ParamUtil.integer(r, "after", 0, Integer.MAX_VALUE)
                : 0;
        messages = chat.messages(u, id, after);
        if (!messages.isEmpty()) chat.read(u, id, messages.get(messages.size() - 1).getId(), b);
        boolean canReply = chat.canReply(u, b);
        boolean invoiceAccess =
            u.getRole().equals("manager")
                || u.getRole().equals("customer")
                || b.getEmployeeId() == u.getId();
        boolean blocked = false;
        for (Refund f : new BillDAO().refunds(id))
          if (!Set.of("settled", "rejected").contains(f.getStatus())) blocked = true;
        boolean confirm =
            invoiceAccess
                && canReply
                && !u.getRole().equals("customer")
                && b.getDeliveryStatus().equals("processing")
                && !blocked;
        state.setId(id);
        state.setStatus(InvoiceUtil.status(b.getDeliveryStatus()));
        state.setCanConfirm(confirm);
        state.setCanReply(canReply);
        state.setChatOwner(b.getChatOwner());
        state.setChatName(b.getChatName());
        state.setCustomerName(b.getCustomerName());
        state.setInvoiceEmployee(b.getInvoiceEmployee());
        b.setStatusLabel(InvoiceUtil.status(b.getDeliveryStatus()));
        r.setAttribute("bill", b);
        r.setAttribute("canConfirm", confirm);
        r.setAttribute("canReply", canReply);
        r.setAttribute("invoiceAccess", invoiceAccess);
      }
      inbox = chat.inbox(u, q, pager.getOffset(), pager.getSize());
      if (ajax(r)) {
        ChatResponse data = new ChatResponse();
        data.setMessages(messages);
        data.setInbox(inbox);
        data.setBill(state);
        data.setPage(pager.getPage());
        data.setPages(pager.getPages());
        data.setTotal(pager.getTotal());
        json(s, data);
        return;
      }
      r.setAttribute("pager", pager);
      r.setAttribute("inbox", inbox);
      r.setAttribute("messages", messages);
      if (u.getRole().equals("manager")) r.setAttribute("responders", chat.responders());
      view(r, s, "chat");
    } catch (SQLException | IllegalArgumentException e) {
      if (ajax(r)) {
        s.setStatus(e instanceof SQLException ? 503 : 403);
        json(s, new ChatResponse("Không đọc được cuộc trò chuyện trong phạm vi tài khoản."));
      } else problem(r, s, e);
    }
  }

  @Override
  protected void doPost(HttpServletRequest r, HttpServletResponse s)
      throws ServletException, IOException {
    User u = AuthUtil.user(r);
    try {
      int id = ParamUtil.id(r, "id");
      if ("assign".equals(ParamUtil.text(r, "action"))) {
        if (!"yes".equals(r.getParameter("confirm_assignment")))
          throw new IllegalArgumentException("Cần xác nhận đổi người trả lời.");
        chat.assign(u, id, ParamUtil.id(r, "current_owner"), ParamUtil.id(r, "responder"));
      } else chat.send(u, id, ParamUtil.field(r, "body", "nội dung tin nhắn", 1000));
      if (ajax(r)) {
        json(s, new ChatResponse(true));
        return;
      }
      go(r, s, r.getServletPath() + "?id=" + id);
    } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
      if (ajax(r)) {
        s.setStatus(
            e instanceof IllegalStateException ? 403 : e instanceof SQLException ? 503 : 400);
        json(
            s,
            new ChatResponse(
                e instanceof SQLException
                    ? "Chưa lưu được tin nhắn. Hãy thử lại."
                    : e.getMessage()));
      } else if (e instanceof IllegalStateException) {
        s.setStatus(403);
        r.setAttribute("message", e.getMessage());
        view(r, s, "message");
      } else problem(r, s, e);
    }
  }
}
