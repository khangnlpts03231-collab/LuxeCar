// Phụ trách: Trần Ngọc Diễm Huyền.
package vn.luxe.servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import vn.luxe.dao.UserDAO;
import vn.luxe.model.Staff;
import vn.luxe.util.*;

@WebServlet({
  "/manager/staff",
  "/manager/staff/add",
  "/manager/staff/edit",
  "/manager/staff/update-status"
})
public class StaffServlet extends WebServletBase {
  private final UserDAO userDAO = new UserDAO();

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    try {
      String path = request.getServletPath();
      if (path.endsWith("/add")) showForm(request, response, new Staff());
      else if (path.endsWith("/edit"))
        showForm(request, response, userDAO.findStaffById(ParamUtil.id(request, "id")));
      else if (path.endsWith("/update-status")) response.sendError(405);
      else listStaff(request, response);
    } catch (SQLException | IllegalArgumentException e) {
      problem(request, response, e);
    }
  }

  private void listStaff(HttpServletRequest request, HttpServletResponse response)
      throws SQLException, ServletException, IOException {
    String name = ParamUtil.text(request, "q");
    String email = ParamUtil.text(request, "email");
    int status =
        ParamUtil.text(request, "status").isEmpty()
            ? -1
            : ParamUtil.integer(request, "status", -1, 1);
    Pager pager = new Pager(request.getParameter("page"), userDAO.countStaff(name, email, status));
    request.setAttribute(
        "staffList", userDAO.searchStaff(name, email, status, pager.getOffset(), pager.getSize()));
    request.setAttribute("pager", pager);
    request.setAttribute("listPath", "/manager/staff");
    view(request, response, "staff/staff-list");
  }

  private void showForm(HttpServletRequest request, HttpServletResponse response, Staff staff)
      throws ServletException, IOException {
    request.setAttribute("staff", staff);
    view(request, response, "staff/staff-form");
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    Staff staff = new Staff();
    try {
      String path = request.getServletPath();
      if (path.endsWith("/add")) create(request, staff);
      else if (path.endsWith("/edit")) edit(request, staff);
      else if (path.endsWith("/update-status")) updateStatus(request);
      else throw new IllegalArgumentException("Thao tác nhân viên không hợp lệ.");
      go(request, response, "/manager/staff?saved=1");
    } catch (SQLException | IllegalArgumentException e) {
      response.setStatus(e instanceof SQLException ? 409 : 400);
      request.setAttribute(
          "error",
          e instanceof SQLException
              ? "Email bị trùng hoặc chưa lưu được dữ liệu. Kiểm tra lại thông tin."
              : e.getMessage());
      if (request.getServletPath().endsWith("/update-status")) {
        try {
          listStaff(request, response);
        } catch (SQLException ex) {
          problem(request, response, ex);
        }
      } else showForm(request, response, staff);
    }
  }

  private void create(HttpServletRequest request, Staff staff) throws SQLException {
    getStaffFromRequest(request, staff, false);
    if (userDAO.createStaff(staff) != 1)
      throw new IllegalArgumentException("Chưa thêm được nhân viên.");
  }

  private void edit(HttpServletRequest request, Staff staff) throws SQLException {
    staff.setId(ParamUtil.id(request, "id"));
    getStaffFromRequest(request, staff, true);
    if (userDAO.updateStaff(staff) != 1)
      throw new IllegalArgumentException("Không tìm thấy nhân viên.");
  }

  private void updateStatus(HttpServletRequest request) throws SQLException {
    int id = ParamUtil.id(request, "id");
    boolean active = ParamUtil.integer(request, "active", 0, 1) == 1;
    if (userDAO.updateStaffStatus(id, active) != 1)
      throw new IllegalArgumentException(
          "Không tìm thấy nhân viên hoặc bạn đang chọn tài khoản quản lý.");
  }

  // Đọc form thành entity trước để khi sai dữ liệu vẫn giữ nội dung đã nhập.
  private void getStaffFromRequest(HttpServletRequest request, Staff staff, boolean editing) {
    staff.setEmail(ParamUtil.text(request, "email"));
    staff.setFullName(ParamUtil.text(request, "full_name"));
    staff.setPhone(ParamUtil.text(request, "phone"));
    staff.setActive(request.getParameter("active") != null);
    staff.setEmail(ParamUtil.email(request));
    ParamUtil.field(request, "full_name", "họ và tên", 100);
    ParamUtil.phone(request);
    String password = request.getParameter("password");
    staff.setPassword(
        editing && (password == null || password.isEmpty()) ? "" : ParamUtil.password(request));
  }
}
