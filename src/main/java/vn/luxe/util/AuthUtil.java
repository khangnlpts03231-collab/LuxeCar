// Phụ trách: Nguyễn Lâm Phú Khang.
package vn.luxe.util;

import jakarta.servlet.http.*;
import java.util.UUID;
import vn.luxe.model.User;

public final class AuthUtil {
  public static User user(HttpServletRequest r) {
    jakarta.servlet.http.HttpSession s = r.getSession(false);
    return s == null ? null : (User) s.getAttribute("user");
  }

  public static String token(HttpServletRequest r) {
    jakarta.servlet.http.HttpSession s = r.getSession();
    if (s.getAttribute("token") == null) s.setAttribute("token", UUID.randomUUID().toString());
    return (String) s.getAttribute("token");
  }

  public static void signIn(HttpServletRequest r, User user) {
    r.changeSessionId();
    r.getSession().setAttribute("user", user);
    r.getSession().setAttribute("token", UUID.randomUUID().toString());
  }

  public static String home(User u) {
    return "/" + u.getRole() + "/home";
  }
}
