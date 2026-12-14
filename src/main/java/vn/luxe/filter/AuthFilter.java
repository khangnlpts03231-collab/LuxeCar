// Phụ trách: Trần Ngọc Diễm Huyền.
package vn.luxe.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import vn.luxe.dao.UserDAO;
import vn.luxe.util.AuthUtil;

public class AuthFilter extends HttpFilter {
  private final UserDAO accounts = new UserDAO();

  @Override
  protected void doFilter(HttpServletRequest r, HttpServletResponse s, FilterChain chain)
      throws IOException, ServletException {
    r.setCharacterEncoding("UTF-8");
    s.setCharacterEncoding("UTF-8");
    String path = r.getServletPath();
    r.setAttribute("pagePath", path);
    if (path.startsWith("/assets/")) {
      chain.doFilter(r, s);
      return;
    }
    vn.luxe.model.User user = AuthUtil.user(r);
    if (user != null && !"customer".equals(user.getRole())) {
      try {
        if (!accounts.enabled(user)) {
          r.getSession().invalidate();
          user = null;
        }
      } catch (java.sql.SQLException e) {
        throw new ServletException("Không đọc được tài khoản.", e);
      }
    }
    String token = AuthUtil.token(r);
    if ("POST".equals(r.getMethod()) && !token.equals(r.getParameter("token"))) {
      s.sendError(403, "Phiên làm việc đã thay đổi. Tải lại trang.");
      return;
    }
    boolean staff = path.startsWith("/employee/");
    boolean manager = path.startsWith("/manager/");
    boolean customer = path.startsWith("/customer/");
    if (staff || manager || customer) {
      s.setHeader("Cache-Control", "no-store");
      if (user == null) {
        if ("/customer/checkout".equals(path)) {
          String variant = r.getParameter("variant");
          String suffix =
              variant != null && variant.matches("[0-9]{1,9}") ? "?variant=" + variant : "";
          s.sendRedirect(r.getContextPath() + "/register" + suffix);
        } else {
          s.sendRedirect(r.getContextPath() + "/login");
        }
        return;
      }
      String role = user.getRole();
      if ((manager && !role.equals("manager"))
          || (customer && !role.equals("customer"))
          || (staff && role.equals("customer"))) {
        s.setStatus(403);
        r.setAttribute("message", "Tài khoản này không có quyền mở trang.");
        r.getRequestDispatcher("/WEB-INF/views/message.jsp").forward(r, s);
        return;
      }
      if (!path.equals("/customer/checkout")) r.setAttribute("workspacePath", path);
    }
    chain.doFilter(r, s);
  }
}
