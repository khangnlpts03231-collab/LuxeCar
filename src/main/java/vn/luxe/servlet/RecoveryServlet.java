// Phụ trách: Hoàng Gia Khiêm.
package vn.luxe.servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import vn.luxe.service.PasswordService;
import vn.luxe.util.ParamUtil;

@WebServlet({"/forgot", "/verify-pin", "/reset"})
public class RecoveryServlet extends WebServletBase {
  private final PasswordService service = new PasswordService();

  private String recoveryEmail(HttpServletRequest request) {
    return (String) request.getSession().getAttribute("recoveryEmail");
  }

  private boolean verified(HttpServletRequest request) {
    HttpSession session = request.getSession();
    Long until = (Long) session.getAttribute("recoveryVerifiedUntil");
    return session.getAttribute("recoveryGrant") != null
        && until != null
        && until > System.currentTimeMillis();
  }

  private void clearGrant(HttpServletRequest request) {
    request.getSession().removeAttribute("recoveryGrant");
    request.getSession().removeAttribute("recoveryVerifiedUntil");
  }

  private void show(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    String path = request.getServletPath();
    if (!path.equals("/forgot") && recoveryEmail(request) == null) {
      go(request, response, "/forgot");
      return;
    }
    if (path.equals("/reset") && !verified(request)) {
      clearGrant(request);
      go(request, response, "/verify-pin");
      return;
    }
    request.setAttribute(
        "employeeRecovery", "employee".equals(request.getParameter("account_type")));
    request.setAttribute(
        "stage",
        path.equals("/forgot") ? "email" : path.equals("/verify-pin") ? "pin" : "password");
    request.setAttribute("recoveryEmail", recoveryEmail(request));
    view(request, response, "recovery");
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    response.setHeader("Cache-Control", "no-store");
    show(request, response);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    response.setHeader("Cache-Control", "no-store");
    try {
      switch (request.getServletPath()) {
        case "/forgot":
          sendRecovery(request, response);
          break;
        case "/verify-pin":
          verifyPin(request, response);
          break;
        case "/reset":
          resetPassword(request, response);
          break;
        default:
          response.sendError(405);
          break;
      }
    } catch (IllegalArgumentException e) {
      response.setStatus(400);
      request.setAttribute("error", e.getMessage());
      show(request, response);
    } catch (IllegalStateException e) {
      log("Chưa hoàn tất gửi thư khôi phục mật khẩu.", e);
      response.setStatus(503);
      request.setAttribute("error", e.getMessage());
      show(request, response);
    } catch (SQLException e) {
      problem(request, response, e);
    }
  }

  private void sendRecovery(HttpServletRequest request, HttpServletResponse response)
      throws SQLException, IOException {
    String email = ParamUtil.email(request);
    String type = ParamUtil.text(request, "account_type");
    if (type.isEmpty()) type = "customer";
    if ("employee".equals(type)) {
      service.sendEmployeePassword(email);
      clearGrant(request);
      request.getSession().removeAttribute("recoveryEmail");
      go(request, response, "/forgot?account_type=employee&employeeSent=1");
      return;
    }
    if (!"customer".equals(type)) throw new IllegalArgumentException("Chọn đúng loại tài khoản.");
    service.forgot(email);
    request.getSession().setAttribute("recoveryEmail", email);
    clearGrant(request);
    go(request, response, "/verify-pin?sent=1");
  }

  private void verifyPin(HttpServletRequest request, HttpServletResponse response)
      throws SQLException, IOException {
    String email = recoveryEmail(request);
    if (email == null) {
      go(request, response, "/forgot");
      return;
    }
    String grant = service.verifyPin(email, ParamUtil.text(request, "pin"));
    request.changeSessionId();
    request.getSession().setAttribute("recoveryGrant", grant);
    request.getSession().setAttribute("recoveryVerifiedUntil", System.currentTimeMillis() + 300000);
    go(request, response, "/reset");
  }

  private void resetPassword(HttpServletRequest request, HttpServletResponse response)
      throws SQLException, IOException {
    String email = recoveryEmail(request);
    if (email == null || !verified(request)) {
      clearGrant(request);
      go(request, response, "/forgot");
      return;
    }
    String password = ParamUtil.password(request);
    if (!password.equals(request.getParameter("confirm_password")))
      throw new IllegalArgumentException("Hai lần nhập mật khẩu chưa khớp.");
    service.reset(email, (String) request.getSession().getAttribute("recoveryGrant"), password);
    clearGrant(request);
    request.getSession().removeAttribute("recoveryEmail");
    request.changeSessionId();
    go(request, response, "/login?reset=1");
  }
}
