// Phụ trách: Hoàng Gia Khiêm.
package vn.luxe.servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import vn.luxe.dao.*;
import vn.luxe.model.*;
import vn.luxe.util.*;

@WebServlet("/customer/checkout")
public class CheckoutServlet extends WebServletBase {
  private final VehicleDAO cars = new VehicleDAO();
  private final UserDAO users = new UserDAO();
  private final BillDAO bills = new BillDAO();

  @Override
  protected void doGet(HttpServletRequest r, HttpServletResponse s)
      throws ServletException, IOException {
    try {
      VehicleVariant car = cars.checkoutVariant(ParamUtil.id(r, "variant"));
      if (car.getStockQuantity() == 0)
        throw new IllegalArgumentException("Phiên bản này vừa hết xe.");
      Customer profile = users.profile(AuthUtil.user(r).getId());
      r.setAttribute("car", car);
      r.setAttribute("profile", profile);
      Bill draft = new Bill();
      draft.setCustomerName(
          r.getParameter("full_name") != null
              ? r.getParameter("full_name")
              : profile.getFullName());
      draft.setPhone(
          r.getParameter("phone") != null ? r.getParameter("phone") : profile.getPhone());
      draft.setCccd(r.getParameter("cccd") != null ? r.getParameter("cccd") : profile.getCccd());
      draft.setBuyerAddress(
          r.getParameter("address") != null ? r.getParameter("address") : profile.getAddress());
      draft.setEmployeeName("Phân công sau khi lập hóa đơn");
      draft.setVehicleLabel(car.getBrand() + " " + car.getName());
      draft.setColor(car.getColor());
      draft.setCategory(car.getCategory());
      draft.setSalePrice(car.getSalePrice());
      draft.setBalance(car.getSalePrice());
      draft.setDepositAmount(java.math.BigDecimal.ZERO);
      draft.setFinalAmount(java.math.BigDecimal.ZERO);
      draft.setExpectedDeposit(car.getSalePrice().multiply(new java.math.BigDecimal("0.4")));
      draft.setPaymentMode("deposit");
      LocalDate date = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
      draft.setDateLine(
          String.format(
              "Ngày %02d tháng %02d năm %04d",
              date.getDayOfMonth(), date.getMonthValue(), date.getYear()));
      r.setAttribute("draftBill", draft);
      r.setAttribute(
          "bookingKey",
          r.getAttribute("submittedKey") != null
              ? r.getAttribute("submittedKey")
              : UUID.randomUUID().toString());
      r.setAttribute("today", LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")).toString());
      view(r, s, "checkout");
    } catch (SQLException | IllegalArgumentException e) {
      problem(r, s, e);
    }
  }

  @Override
  protected void doPost(HttpServletRequest r, HttpServletResponse s)
      throws ServletException, IOException {
    try {
      String mode = ParamUtil.text(r, "mode"), channel = ParamUtil.text(r, "channel");
      if (!Set.of("deposit", "full").contains(mode) || !Set.of("cash", "qr").contains(channel))
        throw new IllegalArgumentException("Chọn đúng hình thức và kênh thanh toán.");
      if (r.getParameter("terms") == null)
        throw new IllegalArgumentException(
            "Cần đọc và chấp nhận chính sách trước khi lập hóa đơn.");
      String cccd = ParamUtil.text(r, "cccd");
      if (!cccd.matches("[0-9]{12}"))
        throw new IllegalArgumentException("CCCD cần đúng 12 chữ số.");
      int percent = mode.equals("deposit") ? ParamUtil.integer(r, "percent", 40, 65) : 40;
      int id =
          bills.book(
              AuthUtil.user(r),
              ParamUtil.id(r, "variant"),
              mode,
              channel,
              UUID.fromString(ParamUtil.text(r, "booking_key")).toString(),
              ParamUtil.field(r, "full_name", "họ tên", 100),
              ParamUtil.phone(r),
              ParamUtil.field(r, "address", "địa chỉ hiện tại", 255),
              cccd,
              percent);
      go(r, s, "/customer/bills?id=" + id);
    } catch (IllegalArgumentException e) {
      s.setStatus(400);
      r.setAttribute("error", e.getMessage());
      r.setAttribute("submittedKey", ParamUtil.text(r, "booking_key"));
      doGet(r, s);
    } catch (SQLException e) {
      problem(r, s, e);
    }
  }
}
