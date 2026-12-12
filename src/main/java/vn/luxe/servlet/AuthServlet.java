// Phụ trách: Hoàng Gia Khiêm.
package vn.luxe.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;
import vn.luxe.model.User;
import vn.luxe.service.AuthService;
import vn.luxe.util.AuthUtil;
import vn.luxe.util.ParamUtil;

@WebServlet({"/login", "/register", "/logout"})
public class AuthServlet extends WebServletBase {
  private final AuthService authService = new AuthService();

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    String path = request.getServletPath();
    if ("/logout".equals(path)) {
      response.sendError(405);
      return;
    }
    request.setAttribute("signUp", "/register".equals(path));
    request.setAttribute("googleClientId", GoogleServlet.clientId(getServletContext()));
    if (request.getSession().getAttribute("googleNonce") == null) {
      request.getSession().setAttribute("googleNonce", UUID.randomUUID().toString());
    }
    String variant = ParamUtil.text(request, "variant");
    if (variant.matches("[0-9]{1,9}")) {
      request.getSession().setAttribute("buyAfterGoogle", "/customer/checkout?variant=" + variant);
    }
    view(request, response, "auth");
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    String path = request.getServletPath();
    if ("/logout".equals(path)) {
      request.getSession().invalidate();
      go(request, response, "/home");
      return;
    }
    try {
      if ("/register".equals(path)) {
        handleRegister(request, response);
      } else {
        handleLogin(request, response);
      }
    } catch (IllegalArgumentException e) {
      response.setStatus(400);
      request.setAttribute("error", e.getMessage());
      doGet(request, response);
    } catch (SQLException e) {
      problem(request, response, e);
    }
  }

  private void handleRegister(HttpServletRequest request, HttpServletResponse response)
      throws SQLException, IOException {
    String email = ParamUtil.text(request, "email");
    String password = request.getParameter("password");
    String fullName = ParamUtil.text(request, "full_name");
    String phone = ParamUtil.text(request, "phone");
    String address = ParamUtil.text(request, "address");
    String vehicle = ParamUtil.text(request, "vehicle");
    String variant = ParamUtil.text(request, "variant");
    boolean fromCar = vehicle.matches("[0-9]{1,9}") && variant.matches("[0-9]{1,9}");

    authService.register(email, password, fullName, phone, address);
    String redirectUrl = "/login?registered=1";
    if (fromCar) {
      redirectUrl += "&vehicle=" + vehicle + "&variant=" + variant;
    }
    go(request, response, redirectUrl);
  }

  private void handleLogin(HttpServletRequest request, HttpServletResponse response)
      throws SQLException, IOException {
    String email = ParamUtil.text(request, "email");
    String password = request.getParameter("password");
    String vehicle = ParamUtil.text(request, "vehicle");
    String variant = ParamUtil.text(request, "variant");
    boolean fromCar = vehicle.matches("[0-9]{1,9}") && variant.matches("[0-9]{1,9}");

    User user = authService.login(email, password);
    AuthUtil.signIn(request, user);
    if (fromCar && "customer".equals(user.getRole())) {
      go(request, response, "/customer/checkout?variant=" + variant);
    } else {
      go(request, response, AuthUtil.home(user));
    }
  }
}
