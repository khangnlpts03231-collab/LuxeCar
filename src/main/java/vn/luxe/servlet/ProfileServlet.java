// Phụ trách: Trần Ngọc Diễm Huyền.
package vn.luxe.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;
import vn.luxe.dao.UserDAO;
import vn.luxe.model.Customer;
import vn.luxe.model.Staff;
import vn.luxe.model.User;
import vn.luxe.util.AuthUtil;
import vn.luxe.util.ParamUtil;

@WebServlet({"/customer/profile", "/employee/profile", "/manager/profile"})
@MultipartConfig(maxFileSize = 5_000_000, maxRequestSize = 6_000_000)
public class ProfileServlet extends WebServletBase {
  private final UserDAO userDAO = new UserDAO();

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    try {
      showProfile(request, response);
    } catch (SQLException | IllegalArgumentException e) {
      problem(request, response, e);
    }
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    User currentUser = AuthUtil.user(request);
    String action = ParamUtil.text(request, "action");
    String uploadedAvatar = null;
    try {
      if ("password".equals(action)) {
        handleChangePassword(request, response, currentUser);
      } else {
        uploadedAvatar = handleUpdateProfile(request, response, currentUser);
      }
    } catch (SQLException | IllegalArgumentException e) {
      if (uploadedAvatar != null) {
        MediaServlet.discard(uploadedAvatar);
      }
      response.setStatus(400);
      request.setAttribute(
          "error",
          e instanceof SQLException ? "Chưa lưu được hồ sơ. Vui lòng thử lại." : e.getMessage());
      doGet(request, response);
    }
  }

  private void showProfile(HttpServletRequest request, HttpServletResponse response)
      throws SQLException, ServletException, IOException {
    User currentUser = AuthUtil.user(request);
    if ("customer".equals(currentUser.getRole())) {
      Customer customer = userDAO.profile(currentUser.getId());
      request.setAttribute("profile", customer);
      request.setAttribute("hasPassword", customer.isHasPassword());
    } else {
      Staff staff = userDAO.findEmployeeProfile(currentUser.getId());
      request.setAttribute("profile", staff);
      request.setAttribute("hasPassword", true);
    }
    request.setAttribute("profilePath", "/" + currentUser.getRole() + "/profile");
    view(request, response, "profile");
  }

  private String handleUpdateProfile(
      HttpServletRequest request, HttpServletResponse response, User currentUser)
      throws SQLException, IOException, ServletException {
    String fullName = ParamUtil.field(request, "full_name", "họ tên", 100);
    String phone = ParamUtil.phone(request);
    String bio = ParamUtil.text(request, "bio");
    if (bio.length() > 500) {
      throw new IllegalArgumentException("Tiểu sử tối đa 500 ký tự.");
    }

    String currentAvatar;
    if ("customer".equals(currentUser.getRole())) {
      currentAvatar = userDAO.profile(currentUser.getId()).getAvatar();
    } else {
      currentAvatar = userDAO.findEmployeeProfile(currentUser.getId()).getAvatar();
    }

    String newAvatar = currentAvatar;
    String uploadedAvatar = null;
    boolean removeAvatar = "1".equals(ParamUtil.text(request, "remove_avatar"));
    Part avatarPart = null;
    if (request.getContentType() != null
        && request.getContentType().toLowerCase().startsWith("multipart/")) {
      avatarPart = request.getPart("avatar_file");
    }
    if (avatarPart != null && avatarPart.getSize() > 0) {
      uploadedAvatar = MediaServlet.uploadPhoto(avatarPart);
      newAvatar = uploadedAvatar;
    } else if (removeAvatar) {
      newAvatar = null;
    }

    if ("customer".equals(currentUser.getRole())) {
      String address = ParamUtil.field(request, "address", "địa chỉ", 255);
      userDAO.updateProfile(
          currentUser.getId(), fullName, phone, address, bio.isEmpty() ? null : bio, newAvatar);
    } else {
      userDAO.updateEmployeeProfile(
          currentUser.getId(), fullName, phone, bio.isEmpty() ? null : bio, newAvatar);
    }

    if (currentAvatar != null && !Objects.equals(currentAvatar, newAvatar)) {
      MediaServlet.discard(currentAvatar);
    }

    AuthUtil.signIn(
        request,
        new User(
            currentUser.getId(),
            currentUser.getEmail(),
            fullName,
            currentUser.getRole(),
            newAvatar));
    go(request, response, "/" + currentUser.getRole() + "/profile?saved=1");
    return uploadedAvatar;
  }

  private void handleChangePassword(
      HttpServletRequest request, HttpServletResponse response, User currentUser)
      throws SQLException, IOException {
    String newPassword = ParamUtil.password(request);
    if (!newPassword.equals(request.getParameter("confirm"))) {
      throw new IllegalArgumentException("Hai mật khẩu mới chưa khớp.");
    }
    String currentPassword = request.getParameter("current_password");
    if ("customer".equals(currentUser.getRole())) {
      Long googleAt = (Long) request.getSession().getAttribute("googleAuthAt");
      boolean recentGoogle =
          googleAt != null
              && Objects.equals(request.getSession().getAttribute("googleAuthUser"), currentUser.getId())
              && System.currentTimeMillis() - googleAt < 600_000;
      userDAO.changePassword(currentUser.getId(), currentPassword, newPassword, recentGoogle);
    } else {
      userDAO.changeEmployeePassword(currentUser.getId(), currentPassword, newPassword);
    }
    AuthUtil.signIn(request, currentUser);
    go(request, response, "/" + currentUser.getRole() + "/profile?passwordChanged=1");
  }
}
