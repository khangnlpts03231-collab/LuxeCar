// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import vn.luxe.model.ReportRow;
import vn.luxe.model.ReportTotals;
import vn.luxe.util.InvoiceUtil;
import vn.luxe.util.JdbcUtil;

/** SQL lấy dữ liệu theo WHERE; Java cộng tiền và xử lý trường hợp không có dữ liệu. */
public class ReportDAO {
  public ReportTotals totals(LocalDate from, LocalDate to) throws SQLException {
    ReportTotals totals = new ReportTotals();
    java.sql.Date start = java.sql.Date.valueOf(from);
    java.sql.Date end = java.sql.Date.valueOf(to.plusDays(1));
    String sql =
        "SELECT b.sale_price,b.delivery_status,p.deposit_amount,p.final_amount "
            + "FROM bills b JOIN payments p ON p.bill_id=b.id "
            + "WHERE b.created_at>=? AND b.created_at<?";
    int activeOrders = 0;
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement = JdbcUtil.prepare(connection, sql, start, end);
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) {
        totals.setOrders(totals.getOrders() + 1);
        String status = rs.getString("delivery_status");
        if ("delivered".equals(status)) totals.setDelivered(totals.getDelivered() + 1);
        if ("cancelled".equals(status)) {
          totals.setCancelled(totals.getCancelled() + 1);
        } else {
          activeOrders++;
          BigDecimal price = rs.getBigDecimal("sale_price");
          BigDecimal balance =
              price
                  .subtract(rs.getBigDecimal("deposit_amount"))
                  .subtract(rs.getBigDecimal("final_amount"));
          totals.setOrderValue(totals.getOrderValue().add(price));
          totals.setOutstanding(totals.getOutstanding().add(balance));
        }
      }
    }
    if (activeOrders > 0)
      totals.setAverageOrder(
          totals.getOrderValue().divide(BigDecimal.valueOf(activeOrders), 2, RoundingMode.HALF_UP));

    // Thực thu = cọc thu trong kỳ + tất toán thu trong kỳ. Không lọc theo ngày lập đơn.
    BigDecimal deposit = sumDeposits(from, to);
    BigDecimal finalPayment = sumFinalPayments(from, to);
    totals.setCollected(deposit.add(finalPayment));

    sql =
        "SELECT refund_amount FROM refunds WHERE status='settled' AND settled_at>=? AND"
            + " settled_at<?";
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement = JdbcUtil.prepare(connection, sql, start, end);
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) {
        totals.setRefundCount(totals.getRefundCount() + 1);
        totals.setRefunded(totals.getRefunded().add(rs.getBigDecimal("refund_amount")));
      }
    }
    totals.setNet(totals.getCollected().subtract(totals.getRefunded()));
    sql =
        "SELECT x.stock_quantity FROM vehicle_variants x JOIN vehicles v ON v.id=x.vehicle_id "
            + "WHERE x.active=1 AND v.active=1";
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) totals.setStock(totals.getStock() + rs.getInt("stock_quantity"));
    }
    return totals;
  }

  /** Đây là câu truy vấn lấy tổng TIỀN CỌC đã nhận trong khoảng ngày chọn. */
  public BigDecimal sumDeposits(LocalDate from, LocalDate to) throws SQLException {
    String sql =
        "SELECT SUM(deposit_amount) AS total FROM payments WHERE deposit_at>=? AND deposit_at<?";
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setDate(1, java.sql.Date.valueOf(from));
      statement.setDate(2, java.sql.Date.valueOf(to.plusDays(1)));
      try (ResultSet rs = statement.executeQuery()) {
        if (rs.next()) {
          BigDecimal total = rs.getBigDecimal("total");
          if (total != null) return total;
        }
      }
    }
    return BigDecimal.ZERO;
  }

  /** Câu truy vấn lấy tổng TIỀN TẤT TOÁN; không có khoản thu thì Java trả về 0. */
  public BigDecimal sumFinalPayments(LocalDate from, LocalDate to) throws SQLException {
    String sql = "SELECT SUM(final_amount) AS total FROM payments WHERE final_at>=? AND final_at<?";
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setDate(1, java.sql.Date.valueOf(from));
      statement.setDate(2, java.sql.Date.valueOf(to.plusDays(1)));
      try (ResultSet rs = statement.executeQuery()) {
        if (rs.next()) {
          BigDecimal total = rs.getBigDecimal("total");
          if (total != null) return total;
        }
      }
    }
    return BigDecimal.ZERO;
  }

  public List<ReportRow> monthly(LocalDate from, LocalDate to) throws SQLException {
    List<ReportRow> result = new ArrayList<>();
    YearMonth last = YearMonth.from(to);
    for (YearMonth month = YearMonth.from(from);
        !month.isAfter(last);
        month = month.plusMonths(1)) {
      LocalDate start = month.atDay(1);
      LocalDate end = month.atEndOfMonth();
      if (start.isBefore(from)) start = from;
      if (end.isAfter(to)) end = to;
      ReportRow row = new ReportRow();
      row.setLabel(String.format("%02d/%d", month.getMonthValue(), month.getYear()));
      row.setCollected(sumDeposits(start, end).add(sumFinalPayments(start, end)));
      String sql =
          "SELECT SUM(refund_amount) AS total FROM refunds "
              + "WHERE status='settled' AND settled_at>=? AND settled_at<?";
      try (Connection connection = JdbcUtil.open();
          PreparedStatement statement =
              JdbcUtil.prepare(
                  connection,
                  sql,
                  java.sql.Date.valueOf(start),
                  java.sql.Date.valueOf(end.plusDays(1)));
          ResultSet rs = statement.executeQuery()) {
        if (rs.next() && rs.getBigDecimal("total") != null)
          row.setRefunded(rs.getBigDecimal("total"));
      }
      result.add(row);
    }
    return result;
  }

  public List<ReportRow> statuses(LocalDate from, LocalDate to) throws SQLException {
    List<ReportRow> result = new ArrayList<>();
    String[] statuses = {"processing", "delivering", "delivered", "cancelled"};
    String sql =
        "SELECT COUNT(*) FROM bills WHERE delivery_status=? AND created_at>=? AND created_at<?";
    for (String status : statuses) {
      ReportRow row = new ReportRow();
      row.setLabel(InvoiceUtil.status(status));
      row.setValue(
          JdbcUtil.count(
              sql, status, java.sql.Date.valueOf(from), java.sql.Date.valueOf(to.plusDays(1))));
      result.add(row);
    }
    return result;
  }

  public List<ReportRow> channels(LocalDate from, LocalDate to) throws SQLException {
    List<ReportRow> result = new ArrayList<>();
    String[] channels = {"cash", "qr"};
    for (String channel : channels) {
      ReportRow row = new ReportRow();
      row.setChannel(channel);
      // Đọc kênh của từng khoản để không cộng nhầm khi một đơn dùng hai hình thức khác nhau.
      String sql =
          "SELECT deposit_amount,deposit_at,deposit_channel,final_amount,final_at,final_channel"
              + " FROM payments WHERE (deposit_channel=? AND deposit_at>=? AND deposit_at<?) OR"
              + " (final_channel=? AND final_at>=? AND final_at<?)";
      java.sql.Date start = java.sql.Date.valueOf(from),
          end = java.sql.Date.valueOf(to.plusDays(1));
      try (Connection connection = JdbcUtil.open();
          PreparedStatement statement =
              JdbcUtil.prepare(connection, sql, channel, start, end, channel, start, end);
          ResultSet rs = statement.executeQuery()) {
        while (rs.next()) {
          if (channel.equals(rs.getString("deposit_channel"))
              && inRange(rs.getTimestamp("deposit_at"), from, to))
            row.setAmount(row.getAmount().add(rs.getBigDecimal("deposit_amount")));
          if (channel.equals(rs.getString("final_channel"))
              && inRange(rs.getTimestamp("final_at"), from, to))
            row.setAmount(row.getAmount().add(rs.getBigDecimal("final_amount")));
        }
      }
      if (row.getAmount().signum() > 0) result.add(row);
    }
    return result;
  }

  private boolean inRange(Timestamp time, LocalDate from, LocalDate to) {
    if (time == null) return false;
    LocalDate date = time.toLocalDateTime().toLocalDate();
    return !date.isBefore(from) && !date.isAfter(to);
  }

  public List<ReportRow> staff(LocalDate from, LocalDate to) throws SQLException {
    List<ReportRow> result = new ArrayList<>();
    String sql =
        "SELECT e.id,e.full_name,b.id AS bill_id,b.sale_price,b.delivery_status FROM employees e"
            + " LEFT JOIN bills b ON b.employee_id=e.id AND b.created_at>=? AND b.created_at<?"
            + " WHERE e.role='employee' ORDER BY e.id";
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement =
            JdbcUtil.prepare(
                connection,
                sql,
                java.sql.Date.valueOf(from),
                java.sql.Date.valueOf(to.plusDays(1)));
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) {
        ReportRow row = null;
        for (ReportRow existing : result) if (existing.getId() == rs.getInt("id")) row = existing;
        if (row == null) {
          row = new ReportRow();
          row.setId(rs.getInt("id"));
          row.setFullName(rs.getString("full_name"));
          result.add(row);
        }
        if (rs.getObject("bill_id") == null) continue;
        row.setOrders(row.getOrders() + 1);
        String status = rs.getString("delivery_status");
        if ("delivered".equals(status)) row.setDelivered(row.getDelivered() + 1);
        if (!"cancelled".equals(status))
          row.setOrderValue(row.getOrderValue().add(rs.getBigDecimal("sale_price")));
      }
    }
    return top(result, 10);
  }

  private List<ReportRow> top(List<ReportRow> rows, int size) {
    // Sắp số đơn giảm dần; bằng số đơn thì sắp giá trị giảm dần, sau đó mã tăng dần.
    for (int i = 0; i < rows.size(); i++) {
      for (int j = i + 1; j < rows.size(); j++) {
        ReportRow first = rows.get(i), next = rows.get(j);
        if (next.getOrders() > first.getOrders()
            || (next.getOrders() == first.getOrders()
                && next.getOrderValue().compareTo(first.getOrderValue()) > 0)) {
          rows.set(i, next);
          rows.set(j, first);
        }
      }
    }
    if (rows.size() > size) return new ArrayList<>(rows.subList(0, size));
    return rows;
  }
}
