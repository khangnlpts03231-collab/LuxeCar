// Phụ trách: Hoàng Gia Khiêm.
package vn.luxe.servlet;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import vn.luxe.dao.UserDAO;
import vn.luxe.model.*;
import vn.luxe.util.*;

@WebServlet("/google")
public class GoogleServlet extends WebServletBase {
  private final UserDAO users = new UserDAO();

  public static String clientId(ServletContext context) {
    return System.getenv()
        .getOrDefault(
            "LUXE_GOOGLE_CLIENT_ID",
            Objects.toString(context.getInitParameter("googleClientId"), ""))
        .strip();
  }

  @SuppressWarnings("unchecked")
  private GoogleProfile pending(HttpServletRequest r) {
    Long at = (Long) r.getSession().getAttribute("googlePendingAt");
    if (at == null || System.currentTimeMillis() - at > 600000)
      throw new IllegalArgumentException("Phiên Google đã hết hạn. Hãy đăng nhập lại.");
    return (GoogleProfile) r.getSession().getAttribute("googlePending");
  }

  private void finish(HttpServletRequest r, HttpServletResponse s, vn.luxe.model.User user)
      throws IOException {
    AuthUtil.signIn(r, user);
    r.getSession().setAttribute("googleAuthAt", System.currentTimeMillis());
    r.getSession().setAttribute("googleAuthUser", user.getId());
    r.getSession().removeAttribute("googlePending");
    r.getSession().removeAttribute("googlePendingAt");
    String target = (String) r.getSession().getAttribute("buyAfterGoogle");
    r.getSession().removeAttribute("buyAfterGoogle");
    go(r, s, target != null ? target : "/customer/home");
  }

  @Override
  protected void doGet(HttpServletRequest r, HttpServletResponse s)
      throws ServletException, IOException {
    try {
      r.setAttribute("google", pending(r));
      view(r, s, "google-profile");
    } catch (IllegalArgumentException e) {
      go(r, s, "/login");
    }
  }

  @Override
  protected void doPost(HttpServletRequest r, HttpServletResponse s)
      throws ServletException, IOException {
    try {
      if ("complete".equals(ParamUtil.text(r, "action"))) {
        GoogleProfile profile = pending(r);
        User user =
            users.googleComplete(
                profile.getSub(),
                profile.getEmail(),
                ParamUtil.field(r, "full_name", "họ tên", 100),
                ParamUtil.phone(r),
                ParamUtil.field(r, "address", "địa chỉ", 255),
                profile.isAuthoritative());
        finish(r, s, user);
        return;
      }
      String client = clientId(getServletContext());
      if (client.isBlank()) throw new IllegalArgumentException("Chưa cấu hình Google Client ID.");
      GoogleIdTokenVerifier verifier =
          new GoogleIdTokenVerifier.Builder(
                  new NetHttpTransport(), GsonFactory.getDefaultInstance())
              .setAudience(List.of(client))
              .build();
      GoogleIdToken token =
          verifier.verify(ParamUtil.field(r, "credential", "thông tin đăng nhập Google", 12000));
      String nonce = (String) r.getSession().getAttribute("googleNonce");
      if (token == null
          || nonce == null
          || !nonce.equals(token.getPayload().get("nonce"))
          || !Boolean.TRUE.equals(token.getPayload().getEmailVerified()))
        throw new IllegalArgumentException("Thông tin Google không hợp lệ. Hãy thử đăng nhập lại.");
      r.getSession().removeAttribute("googleNonce");
      GoogleIdToken.Payload p = token.getPayload();
      User user = users.googleFind(p.getSubject());
      if (user != null) {
        finish(r, s, user);
        return;
      }
      boolean authoritative =
          p.getEmail().toLowerCase(Locale.ROOT).endsWith("@gmail.com") || p.get("hd") != null;
      GoogleProfile profile = new GoogleProfile();
      profile.setSub(p.getSubject());
      profile.setEmail(p.getEmail());
      profile.setName(Objects.toString(p.get("name"), ""));
      profile.setAuthoritative(authoritative);
      r.getSession().setAttribute("googlePending", profile);
      r.getSession().setAttribute("googlePendingAt", System.currentTimeMillis());
      go(r, s, "/google");
    } catch (Exception e) {
      s.setStatus(400);
      r.setAttribute(
          "error",
          e instanceof IllegalArgumentException
              ? e.getMessage()
              : "Chưa xác minh được Google. Hãy kiểm tra cấu hình hoặc dùng email/mật khẩu.");
      if ("complete".equals(ParamUtil.text(r, "action"))
          && r.getSession().getAttribute("googlePending") != null) {
        r.setAttribute("google", r.getSession().getAttribute("googlePending"));
        view(r, s, "google-profile");
      } else {
        r.setAttribute("googleClientId", clientId(getServletContext()));
        view(r, s, "auth");
      }
    }
  }
}
