// Phụ trách: Nguyễn Lâm Phú Khang.
package vn.luxe.model;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.Set;
import vn.luxe.util.*;

public class BillFilter {
  private String query;
  private String status;
  private String payment;
  private String channel;
  private LocalDate from;
  private LocalDate to;
  private int employee;

  public BillFilter(
      String query,
      String status,
      String payment,
      String channel,
      LocalDate from,
      LocalDate to,
      int employee) {
    this.query = query;
    this.status = status;
    this.payment = payment;
    this.channel = channel;
    this.from = from;
    this.to = to;
    this.employee = employee;
  }

  public String getQuery() {
    return query;
  }

  public String getStatus() {
    return status;
  }

  public String getPayment() {
    return payment;
  }

  public String getChannel() {
    return channel;
  }

  public LocalDate getFrom() {
    return from;
  }

  public LocalDate getTo() {
    return to;
  }

  public int getEmployee() {
    return employee;
  }

  public static BillFilter all() {
    return new BillFilter("", "", "all", "", null, null, 0);
  }

  public static BillFilter read(HttpServletRequest r, User user, boolean payments) {
    String status = ParamUtil.text(r, "status");
    if (!Set.of("", "processing", "delivering", "delivered", "cancelled").contains(status))
      throw new IllegalArgumentException("Trạng thái hóa đơn không hợp lệ.");
    String payment = ParamUtil.text(r, payments ? "tab" : "pay");
    if (payment.isEmpty()) payment = "all";
    if (!Set.of("all", "pending", "deposit", "paid", "notified").contains(payment))
      throw new IllegalArgumentException("Trạng thái thanh toán không hợp lệ.");
    String channel = ParamUtil.text(r, "channel");
    if (!Set.of("", "cash", "qr").contains(channel))
      throw new IllegalArgumentException("Hình thức thanh toán không hợp lệ.");
    LocalDate from = SearchUtil.date(r, "from"), to = SearchUtil.date(r, "to");
    SearchUtil.range(from, to);
    int employee =
        user.getRole().equals("manager") && !ParamUtil.text(r, "employee").isEmpty()
            ? ParamUtil.integer(r, "employee", 0, Integer.MAX_VALUE)
            : 0;
    return new BillFilter(SearchUtil.term(r), status, payment, channel, from, to, employee);
  }
}
