// Phụ trách: Nguyễn Lâm Phú Khang.
package vn.luxe.dao;

import java.math.*;
import java.sql.*;
import java.util.*;
import vn.luxe.model.*;
import vn.luxe.model.BillFilter;
import vn.luxe.util.JdbcUtil;
import vn.luxe.util.SearchUtil;

public class BillDAO {
  public static final String TERMS_VERSION = "ASM1-2026-11";
  // JOIN nối hóa đơn với người mua, người bán, thanh toán và xe.
  // WHERE ở từng hàm bên dưới giới hạn mã hóa đơn và quyền tài khoản.
  private static final String DETAILS =
      """
      SELECT b.*,c.full_name AS profile_customer_name,c.phone AS profile_phone,
        e.full_name AS profile_employee_name,v.name AS vehicle,br.name AS brand,
        cat.name AS current_category,x.color AS current_color,x.stock_quantity AS variant_stock,
        p.deposit_amount,p.deposit_at,p.deposit_channel,p.final_amount,p.final_at,p.final_channel,
        p.deposit_confirmer,p.final_confirmer
      FROM bills b JOIN customers c ON c.id=b.customer_id JOIN employees e ON e.id=b.employee_id
      JOIN payments p ON p.bill_id=b.id JOIN vehicle_variants x ON x.id=b.variant_id
      JOIN vehicles v ON v.id=x.vehicle_id JOIN brands br ON br.id=v.brand_id
      JOIN categories cat ON cat.id=v.category_id
      """;

  /** Đọc từng cột SQL và gán vào đối tượng Bill, giống cách map Drink trong PolyCoffee. */
  private Bill mapBill(ResultSet rs) throws SQLException {
    Bill bill = new Bill();
    bill.setId(rs.getInt("id"));
    bill.setCustomerId(rs.getInt("customer_id"));
    bill.setEmployeeId(rs.getInt("employee_id"));
    bill.setVariantId(rs.getInt("variant_id"));
    bill.setVariantStock(rs.getInt("variant_stock"));
    bill.setChatEmployeeId(rs.getInt("chat_employee_id"));
    bill.setSalePrice(rs.getBigDecimal("sale_price"));
    bill.setRequestedDeposit(rs.getBigDecimal("requested_deposit"));
    bill.setDeliveryStatus(rs.getString("delivery_status"));
    bill.setPaymentMode(rs.getString("payment_mode"));
    bill.setRequestedChannel(rs.getString("requested_channel"));
    bill.setBookingKey(rs.getString("booking_key"));
    bill.setBuyerCccd(rs.getString("buyer_cccd"));
    bill.setBuyerName(rs.getString("buyer_name"));
    bill.setBuyerPhone(rs.getString("buyer_phone"));
    bill.setBuyerAddress(rs.getString("buyer_address"));
    bill.setSellerName(rs.getString("seller_name"));
    bill.setVehicleLabel(rs.getString("vehicle_label"));
    bill.setColorLabel(rs.getString("color_label"));
    bill.setCategoryLabel(rs.getString("category_label"));
    bill.setCancelReason(rs.getString("cancel_reason"));
    bill.setConversation(rs.getString("conversation"));
    bill.setHistory(rs.getString("history"));
    bill.setTermsVersion(rs.getString("terms_version"));
    bill.setInvoiceConfirmedBy(rs.getString("invoice_confirmed_by"));
    bill.setVehicle(rs.getString("vehicle"));
    bill.setBrand(rs.getString("brand"));
    if (bill.getVehicleLabel() == null)
      bill.setVehicleLabel(bill.getBrand() + " " + bill.getVehicle());
    bill.setDepositChannel(rs.getString("deposit_channel"));
    bill.setFinalChannel(rs.getString("final_channel"));
    bill.setDepositConfirmer(rs.getString("deposit_confirmer"));
    bill.setFinalConfirmer(rs.getString("final_confirmer"));
    bill.setCreatedAt(rs.getTimestamp("created_at"));
    bill.setTermsAcceptedAt(rs.getTimestamp("terms_accepted_at"));
    bill.setInvoiceConfirmedAt(rs.getTimestamp("invoice_confirmed_at"));
    bill.setTransferNotifiedAt(rs.getTimestamp("transfer_notified_at"));
    bill.setDepositAt(rs.getTimestamp("deposit_at"));
    bill.setFinalAt(rs.getTimestamp("final_at"));
    bill.setDepositAmount(rs.getBigDecimal("deposit_amount"));
    bill.setFinalAmount(rs.getBigDecimal("final_amount"));
    bill.setCustomerName(bill.getBuyerName());
    if (bill.getCustomerName() == null) bill.setCustomerName(rs.getString("profile_customer_name"));
    bill.setPhone(bill.getBuyerPhone());
    if (bill.getPhone() == null) bill.setPhone(rs.getString("profile_phone"));
    bill.setCccd(bill.getBuyerCccd());
    bill.setEmployeeName(bill.getSellerName());
    if (bill.getEmployeeName() == null) bill.setEmployeeName(rs.getString("profile_employee_name"));
    bill.setCategory(bill.getCategoryLabel());
    if (bill.getCategory() == null) bill.setCategory(rs.getString("current_category"));
    bill.setColor(bill.getColorLabel());
    if (bill.getColor() == null) bill.setColor(rs.getString("current_color"));
    bill.setBalance(
        bill.getSalePrice().subtract(bill.getDepositAmount()).subtract(bill.getFinalAmount()));
    BigDecimal expected = bill.getRequestedDeposit();
    if ("full".equals(bill.getPaymentMode())) expected = BigDecimal.ZERO;
    else if (expected == null)
      expected =
          bill.getSalePrice().multiply(new BigDecimal("0.5")).setScale(0, RoundingMode.HALF_UP);
    bill.setExpectedDeposit(expected);
    return bill;
  }

  private List<Bill> findBySql(Connection connection, String sql, Object... values)
      throws SQLException {
    List<Bill> result = new ArrayList<>();
    try (PreparedStatement statement = JdbcUtil.prepare(connection, sql, values);
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) result.add(mapBill(rs));
    }
    return result;
  }

  public List<Bill> findBySql(String sql, Object... values) throws SQLException {
    try (Connection connection = JdbcUtil.open()) {
      return findBySql(connection, sql, values);
    }
  }

  private String scope(User u) {
    if ("customer".equals(u.getRole())) return "b.customer_id=?";
    if ("employee".equals(u.getRole())) return "b.employee_id=?";
    if ("manager".equals(u.getRole())) return "1=?";
    throw new IllegalArgumentException("Vai trò không hợp lệ.");
  }

  private int owner(User u) {
    return u.getRole().equals("manager") ? 1 : u.getId();
  }

  private void staff(User u) {
    if (!Set.of("employee", "manager").contains(u.getRole()))
      throw new IllegalArgumentException("Chỉ nhân viên phụ trách hoặc quản lý được xử lý.");
  }

  private Bill bill(Connection connection, User user, int id) throws SQLException {
    String sql = DETAILS + " WHERE b.id=? AND " + scope(user);
    List<Bill> result = findBySql(connection, sql, id, owner(user));
    if (result.isEmpty())
      throw new IllegalArgumentException("Không tìm thấy hóa đơn trong phạm vi tài khoản.");
    return result.get(0);
  }

  public Bill find(User user, int id) throws SQLException {
    try (Connection connection = JdbcUtil.open()) {
      return bill(connection, user, id);
    }
  }

  public List<Bill> list(User user, String tab) throws SQLException {
    String sql = DETAILS + " WHERE " + scope(user);
    if ("deposit".equals(tab))
      sql +=
          " AND p.deposit_at IS NOT NULL AND p.final_at IS NULL AND b.delivery_status<>'cancelled'";
    if ("paid".equals(tab)) sql += " AND p.final_at IS NOT NULL AND b.delivery_status<>'cancelled'";
    return findBySql(sql + " ORDER BY b.id DESC", owner(user));
  }

  private static class FilterSql {
    private String where;
    private List<Object> values;

    FilterSql(String where, List<Object> values) {
      this.where = where;
      this.values = values;
    }

    String getWhere() {
      return where;
    }

    List<Object> getValues() {
      return values;
    }
  }

  private FilterSql searchFilter(User u, BillFilter f) {
    StringBuilder where = new StringBuilder(" WHERE " + scope(u));
    List<Object> values = new ArrayList<>();
    values.add(owner(u));
    if (!f.getQuery().isEmpty()) {
      where.append(
          " AND (CONVERT(varchar(20),b.id)=? OR (b.buyer_name LIKE ? OR c.full_name LIKE ?) OR"
              + " c.email LIKE ? OR (b.buyer_phone LIKE ? OR c.phone LIKE ?) OR b.buyer_cccd LIKE ?"
              + " OR b.vehicle_label LIKE ? OR v.name LIKE ? OR e.full_name LIKE ?)");
      values.add(f.getQuery().toUpperCase(Locale.ROOT).replaceFirst("^LM[- ]?", ""));
      for (int i = 0; i < 9; i++) values.add(SearchUtil.like(f.getQuery()));
    }
    if (!f.getStatus().isEmpty()) {
      where.append(" AND b.delivery_status=?");
      values.add(f.getStatus());
    }
    switch (f.getPayment()) {
      case "pending":
        where.append(
            " AND p.deposit_at IS NULL AND p.final_at IS NULL AND b.delivery_status<>'cancelled'");
        break;
      case "deposit":
        where.append(
            " AND p.deposit_at IS NOT NULL AND p.final_at IS NULL AND"
                + " b.delivery_status<>'cancelled'");
        break;
      case "paid":
        where.append(" AND p.final_at IS NOT NULL AND b.delivery_status<>'cancelled'");
        break;
      case "notified":
        where.append(
            " AND b.transfer_notified_at IS NOT NULL AND p.final_at IS NULL AND"
                + " b.delivery_status<>'cancelled'");
        break;
    }
    if (!f.getChannel().isEmpty()) {
      where.append(" AND b.requested_channel=?");
      values.add(f.getChannel());
    }
    if (f.getFrom() != null) {
      where.append(" AND b.created_at>=?");
      values.add(java.sql.Date.valueOf(f.getFrom()));
    }
    if (f.getTo() != null) {
      where.append(" AND b.created_at<?");
      values.add(java.sql.Date.valueOf(f.getTo().plusDays(1)));
    }
    if (f.getEmployee() > 0 && u.getRole().equals("manager")) {
      where.append(" AND b.employee_id=?");
      values.add(f.getEmployee());
    }
    return new FilterSql(where.toString(), values);
  }

  public BillTotals searchTotals(User user, BillFilter criteria) throws SQLException {
    FilterSql filter = searchFilter(user, criteria);
    String from =
        " FROM bills b JOIN customers c ON c.id=b.customer_id "
            + "JOIN employees e ON e.id=b.employee_id JOIN payments p ON p.bill_id=b.id "
            + "JOIN vehicle_variants x ON x.id=b.variant_id JOIN vehicles v ON v.id=x.vehicle_id ";
    String sql =
        "SELECT COUNT(*) AS total,SUM(p.deposit_amount+p.final_amount) AS collected"
            + from
            + filter.getWhere();
    BillTotals totals = new BillTotals();
    try (Connection connection = JdbcUtil.open()) {
      // Tính tổng bằng SQL; không tải toàn bộ nội dung hóa đơn để đếm phân trang.
      try (PreparedStatement statement =
              JdbcUtil.prepare(connection, sql, filter.getValues().toArray());
          ResultSet rs = statement.executeQuery()) {
        if (rs.next()) {
          totals.setTotal(rs.getInt("total"));
          BigDecimal amount = rs.getBigDecimal("collected");
          if (amount != null) totals.setCollected(amount);
        }
      }
      sql =
          "SELECT SUM(b.sale_price-p.deposit_amount-p.final_amount) AS balance"
              + from
              + filter.getWhere()
              + " AND b.delivery_status<>'cancelled'";
      try (PreparedStatement statement =
              JdbcUtil.prepare(connection, sql, filter.getValues().toArray());
          ResultSet rs = statement.executeQuery()) {
        if (rs.next()) {
          BigDecimal balance = rs.getBigDecimal("balance");
          if (balance != null) totals.setBalance(balance);
        }
      }
      sql =
          "SELECT COUNT(*) AS notified"
              + from
              + filter.getWhere()
              + " AND b.transfer_notified_at IS NOT NULL AND p.final_at IS NULL AND"
              + " b.delivery_status<>'cancelled'";
      try (PreparedStatement statement =
              JdbcUtil.prepare(connection, sql, filter.getValues().toArray());
          ResultSet rs = statement.executeQuery()) {
        if (rs.next()) totals.setNotified(rs.getInt("notified"));
      }
    }
    return totals;
  }

  public List<Bill> search(User user, BillFilter criteria, int offset, int size)
      throws SQLException {
    FilterSql filter = searchFilter(user, criteria);
    filter.getValues().add(offset);
    filter.getValues().add(size);
    String sql =
        DETAILS + filter.getWhere() + " ORDER BY b.id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
    return findBySql(sql, filter.getValues().toArray());
  }

  public List<Staff> invoiceStaff() throws SQLException {
    return new UserDAO().searchStaff("", "", -1, 0, Integer.MAX_VALUE);
  }

  public List<Staff> activeEmployees() throws SQLException {
    return new UserDAO().searchStaff("", "", 1, 0, Integer.MAX_VALUE);
  }

  // Nhật ký là một mảng JSON trong cột history; đọc / thêm bằng Java rồi UPDATE lại.
  public void record(Connection connection, User user, int id, String text) throws SQLException {
    List<HistoryEntry> entries = history(connection, id);
    HistoryEntry entry = new HistoryEntry();
    entry.setActor(user.getFullName());
    entry.setBody(text);
    entry.setAt(
        java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))
            .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    entries.add(entry);
    JdbcUtil.write(
        connection,
        "UPDATE bills SET history=? WHERE id=?",
        new com.google.gson.Gson().toJson(entries),
        id);
  }

  private List<HistoryEntry> history(Connection connection, int id) throws SQLException {
    List<HistoryEntry> result = new ArrayList<>();
    String sql = "SELECT history FROM bills WHERE id=?";
    try (PreparedStatement statement = JdbcUtil.prepare(connection, sql, id);
        ResultSet rs = statement.executeQuery()) {
      if (rs.next()) {
        HistoryEntry[] entries =
            new com.google.gson.Gson().fromJson(rs.getString("history"), HistoryEntry[].class);
        if (entries != null) Collections.addAll(result, entries);
      }
    }
    return result;
  }

  public List<HistoryEntry> history(int id) throws SQLException {
    try (Connection connection = JdbcUtil.open()) {
      List<HistoryEntry> result = history(connection, id);
      Collections.reverse(result);
      return result;
    }
  }

  public int book(
      User u,
      int variant,
      String mode,
      String channel,
      String key,
      String name,
      String phone,
      String address,
      String cccd,
      int percent)
      throws SQLException {
    if (!u.getRole().equals("customer"))
      throw new IllegalArgumentException("Chỉ khách được lập hóa đơn.");
    if (percent < 40 || percent > 65) throw new IllegalArgumentException("Mức cọc từ 40% đến 65%.");
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        // Khóa quản lý để hai yêu cầu đặt xe không phân công / trừ tồn trùng nhau.
        JdbcUtil.exists(c, "SELECT id FROM employees WITH (UPDLOCK,HOLDLOCK) WHERE role='manager'");
        String sql = "SELECT id FROM bills WHERE booking_key=? AND customer_id=?";
        try (PreparedStatement statement = JdbcUtil.prepare(c, sql, key, u.getId());
            ResultSet rs = statement.executeQuery()) {
          if (rs.next()) {
            int existingId = rs.getInt("id");
            c.commit();
            return existingId;
          }
        }
        sql =
            "SELECT x.sale_price,x.color,br.name+N' '+v.name AS label,cat.name AS category FROM"
                + " vehicle_variants x JOIN vehicles v ON v.id=x.vehicle_id JOIN categories cat ON"
                + " cat.id=v.category_id JOIN brands br ON br.id=v.brand_id WHERE x.id=? AND"
                + " v.active=1 AND x.active=1 AND x.stock_quantity>0 AND cat.active=1 AND"
                + " br.active=1";
        BigDecimal price;
        String label, color, category;
        try (PreparedStatement statement = JdbcUtil.prepare(c, sql, variant);
            ResultSet rs = statement.executeQuery()) {
          if (!rs.next())
            throw new IllegalArgumentException("Phiên bản vừa hết xe hoặc đã ngừng bán.");
          price = rs.getBigDecimal("sale_price");
          label = rs.getString("label");
          color = rs.getString("color");
          category = rs.getString("category");
        }
        sql =
            "SELECT TOP 1 e.id,e.full_name FROM employees e LEFT JOIN bills b ON b.employee_id=e.id"
                + " WHERE e.active=1 AND e.role='employee' GROUP BY e.id,e.full_name ORDER BY"
                + " COUNT(b.id),e.id";
        int employeeId;
        String employeeName;
        try (PreparedStatement statement = c.prepareStatement(sql);
            ResultSet rs = statement.executeQuery()) {
          if (!rs.next()) throw new IllegalArgumentException("Chưa có nhân viên đang làm việc.");
          employeeId = rs.getInt("id");
          employeeName = rs.getString("full_name");
        }
        BigDecimal deposit =
            mode.equals("deposit")
                ? price
                    .multiply(BigDecimal.valueOf(percent))
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        // Chưa trừ tồn kho khi khách mới đặt; kho sẽ được kiểm tra và trừ khi nhân viên/quản lý duyệt hóa đơn.
        JdbcUtil.write(
            c,
            """
INSERT INTO bills(customer_id,employee_id,variant_id,sale_price,payment_mode,requested_channel,
  booking_key,buyer_cccd,buyer_name,buyer_phone,buyer_address,seller_name,vehicle_label,color_label,
  category_label,requested_deposit,terms_version,terms_accepted_at,created_at,delivery_status)
VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,
  ?,?,'processing')
""",
            u.getId(),
            employeeId,
            variant,
            price,
            mode,
            channel,
            key,
            cccd,
            name,
            phone,
            address,
            employeeName,
            label,
            color,
            category,
            deposit,
            TERMS_VERSION,
            Timestamp.valueOf(java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))),
            Timestamp.valueOf(
                java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))));
        int id;
        try (PreparedStatement statement =
                JdbcUtil.prepare(c, "SELECT id FROM bills WHERE booking_key=?", key);
            ResultSet rs = statement.executeQuery()) {
          if (!rs.next()) throw new SQLException("Chưa tạo được hóa đơn.");
          id = rs.getInt("id");
        }
        record(c, u, id, "Lập hóa đơn; đã đọc chính sách cọc và trả xe " + TERMS_VERSION + ".");
        int transactionResult = id;
        c.commit();
        return transactionResult;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  private boolean openRefund(Connection c, int id) throws SQLException {
    return JdbcUtil.exists(
        c,
        "SELECT id FROM refunds WHERE payment_bill_id=? AND status NOT IN ('settled','rejected')",
        id);
  }

  public void acceptInvoice(User user, int id) throws SQLException {
    staff(user);
    try (Connection conn = JdbcUtil.open()) {
      conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      conn.setAutoCommit(false);
      try {
        Bill currentBill = bill(conn, user, id);
        if (!"processing".equals(currentBill.getDeliveryStatus()) || openRefund(conn, id)) {
          throw new IllegalArgumentException("Đơn đã đổi trạng thái hoặc đang xử lý hủy.");
        }
        int updatedStock =
            JdbcUtil.write(
                conn,
                "UPDATE vehicle_variants SET stock_quantity = stock_quantity - 1 WHERE id=? AND"
                    + " stock_quantity > 0",
                currentBill.getVariantId());
        if (updatedStock != 1) {
          throw new IllegalArgumentException(
              "Phiên bản xe này hiện đã hết trong kho. Hãy dùng chức năng Báo hết xe cho khách.");
        }
        JdbcUtil.write(
            conn,
            "UPDATE bills SET"
                + " delivery_status='delivering',invoice_confirmed_at=CURRENT_TIMESTAMP,invoice_confirmed_by=?"
                + " WHERE id=?",
            user.getFullName(),
            id);
        record(
            conn,
            user,
            id,
            "Kiểm tra tồn kho còn xe, duyệt hóa đơn (đã giữ 1 xe từ kho) và chuyển Đang bàn giao.");
        conn.commit();
      } catch (SQLException | RuntimeException e) {
        conn.rollback();
        throw e;
      }
    }
  }

  /** Báo hết xe cho khách hàng, tự động nhắn vào hội thoại hóa đơn và hủy đơn chưa duyệt. */
  public void cancelOutOfStock(User user, int id, String customerMessage) throws SQLException {
    staff(user);
    try (Connection conn = JdbcUtil.open()) {
      conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      conn.setAutoCommit(false);
      try {
        Bill currentBill = bill(conn, user, id);
        if (!"processing".equals(currentBill.getDeliveryStatus()) || openRefund(conn, id)) {
          throw new IllegalArgumentException(
              "Chỉ báo hết xe với hóa đơn đang chờ duyệt và chưa phát sinh hoàn tiền.");
        }
        if (currentBill.getDepositAt() != null || currentBill.getFinalAt() != null) {
          throw new IllegalArgumentException(
              "Hóa đơn đã thu tiền. Hãy dùng quy trình hủy và hoàn tiền.");
        }
        String fullReason = "Hết xe trong kho: " + customerMessage;
        if (fullReason.length() > 255) {
          fullReason = fullReason.substring(0, 255);
        }
        JdbcUtil.write(
            conn,
            "UPDATE bills SET delivery_status='cancelled',cancel_reason=? WHERE id=?",
            fullReason,
            id);
        appendConversationMessage(conn, id, user, customerMessage);
        record(conn, user, id, "Báo hết xe và hủy hóa đơn: " + customerMessage);
        conn.commit();
      } catch (SQLException | RuntimeException e) {
        conn.rollback();
        throw e;
      }
    }
  }

  /** Quản lý phân chia hoặc chuyển nhân viên phụ trách hóa đơn. */
  public void assignEmployee(User manager, int billId, int targetEmployeeId) throws SQLException {
    if (!"manager".equals(manager.getRole())) {
      throw new IllegalArgumentException("Chỉ quản lý mới được phân chia hóa đơn cho nhân viên.");
    }
    try (Connection conn = JdbcUtil.open()) {
      conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      conn.setAutoCommit(false);
      try {
        Bill currentBill = bill(conn, manager, billId);
        if ("cancelled".equals(currentBill.getDeliveryStatus())
            || "delivered".equals(currentBill.getDeliveryStatus())) {
          throw new IllegalArgumentException(
              "Không thể đổi nhân viên cho hóa đơn đã hủy hoặc đã bàn giao.");
        }
        if (currentBill.getEmployeeId() == targetEmployeeId) {
          throw new IllegalArgumentException("Nhân viên này đang phụ trách hóa đơn.");
        }
        String newEmployeeName;
        String findStaffSql =
            "SELECT full_name FROM employees WHERE id=? AND role='employee' AND active=1";
        try (PreparedStatement ps = JdbcUtil.prepare(conn, findStaffSql, targetEmployeeId);
            ResultSet rs = ps.executeQuery()) {
          if (!rs.next()) {
            throw new IllegalArgumentException(
                "Nhân viên được phân công không tồn tại hoặc đã bị khóa.");
          }
          newEmployeeName = rs.getString("full_name");
        }
        String oldEmployeeName = currentBill.getEmployeeName();
        JdbcUtil.write(
            conn,
            "UPDATE bills SET employee_id=?,seller_name=? WHERE id=?",
            targetEmployeeId,
            newEmployeeName,
            billId);
        record(
            conn,
            manager,
            billId,
            "Quản lý phân công hóa đơn từ " + oldEmployeeName + " sang " + newEmployeeName + ".");
        conn.commit();
      } catch (SQLException | RuntimeException e) {
        conn.rollback();
        throw e;
      }
    }
  }

  private void appendConversationMessage(Connection conn, int billId, User sender, String body)
      throws SQLException {
    com.google.gson.Gson gson = new com.google.gson.Gson();
    List<Message> messages = new ArrayList<>();
    try (PreparedStatement ps =
            JdbcUtil.prepare(
                conn, "SELECT conversation FROM bills WITH(UPDLOCK,HOLDLOCK) WHERE id=?", billId);
        ResultSet rs = ps.executeQuery()) {
      if (rs.next()) {
        String json = rs.getString("conversation");
        if (json != null && !json.isBlank()) {
          Message[] existing = gson.fromJson(json, Message[].class);
          if (existing != null) {
            Collections.addAll(messages, existing);
          }
        }
      }
    }
    Message message = new Message();
    message.setSender(sender.getRole());
    message.setSenderId(sender.getId());
    message.setSenderName(sender.getFullName());
    message.setBody(body);
    message.setSentAt(
        java.time.LocalDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"))
            .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    messages.add(message);
    JdbcUtil.write(
        conn, "UPDATE bills SET conversation=? WHERE id=?", gson.toJson(messages), billId);
  }

  public void confirm(User u, int id, String stage, String channel, BigDecimal expected)
      throws SQLException {
    staff(u);
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        Bill b = bill(c, u, id);
        if (!Set.of("delivering", "delivered").contains(b.getDeliveryStatus()) || openRefund(c, id))
          throw new IllegalArgumentException(
              "Cần xác nhận hóa đơn và xử lý xong yêu cầu hủy trước khi thu.");
        BigDecimal balance = b.getBalance();
        if (stage.equals("deposit")) {
          BigDecimal amount = b.getExpectedDeposit();
          if (!b.getPaymentMode().equals("deposit")
              || b.getDepositAt() != null
              || amount.compareTo(expected) != 0
              || amount.compareTo(balance) >= 0)
            throw new IllegalArgumentException(
                "Khoản cọc đã được thu hoặc thông tin đã đổi. Tải lại hóa đơn.");
          JdbcUtil.write(
              c,
              "UPDATE payments SET"
                  + " deposit_amount=?,deposit_at=CURRENT_TIMESTAMP,deposit_channel=?,deposit_confirmer=?"
                  + " WHERE bill_id=?",
              amount,
              channel,
              u.getFullName(),
              id);
        } else {
          if (b.getFinalAt() != null
              || balance.compareTo(expected) != 0
              || (b.getPaymentMode().equals("deposit") && b.getDepositAt() == null))
            throw new IllegalArgumentException(
                "Khoản tất toán đã đổi hoặc chưa nhận cọc. Tải lại hóa đơn.");
          JdbcUtil.write(
              c,
              "UPDATE payments SET"
                  + " final_amount=?,final_at=CURRENT_TIMESTAMP,final_channel=?,final_confirmer=?"
                  + " WHERE bill_id=?",
              balance,
              channel,
              u.getFullName(),
              id);
        }
        JdbcUtil.write(c, "UPDATE bills SET transfer_notified_at=NULL WHERE id=?", id);
        record(
            c,
            u,
            id,
            "Xác nhận đã thực thu " + expected.toPlainString() + " đồng (" + channel + ").");
        c.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  /** Tự động duyệt đơn (nếu đang chờ duyệt và còn kho) + chốt thu tiền khi SePay báo giao dịch khớp. */
  public boolean confirmBySepay(
      User customer, int id, String stage, BigDecimal expected, String refNo) throws SQLException {
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        Bill b = bill(c, customer, id);
        if ("cancelled".equals(b.getDeliveryStatus()) || openRefund(c, id)) {
          c.rollback();
          return false;
        }
        if ("processing".equals(b.getDeliveryStatus())) {
          int updatedStock =
              JdbcUtil.write(
                  c,
                  "UPDATE vehicle_variants SET stock_quantity = stock_quantity - 1 WHERE id=? AND"
                      + " stock_quantity > 0",
                  b.getVariantId());
          if (updatedStock != 1) {
            c.rollback();
            return false;
          }
          JdbcUtil.write(
              c,
              "UPDATE bills SET"
                  + " delivery_status='delivering',invoice_confirmed_at=CURRENT_TIMESTAMP,invoice_confirmed_by='SePay"
                  + " Auto' WHERE id=?",
              id);
          record(
              c,
              customer,
              id,
              "SePay tự động duyệt hóa đơn (giữ 1 xe từ kho) khi nhận chuyển khoản QR.");
        }
        BigDecimal balance = b.getBalance();
        if ("deposit".equals(stage)) {
          BigDecimal amount = b.getExpectedDeposit();
          if (!"deposit".equals(b.getPaymentMode())
              || b.getDepositAt() != null
              || amount.compareTo(expected) != 0
              || amount.compareTo(balance) >= 0) {
            c.rollback();
            return false;
          }
          JdbcUtil.write(
              c,
              "UPDATE payments SET"
                  + " deposit_amount=?,deposit_at=CURRENT_TIMESTAMP,deposit_channel='qr',deposit_confirmer='SePay"
                  + " Auto' WHERE bill_id=?",
              amount,
              id);
        } else {
          if (b.getFinalAt() != null
              || balance.compareTo(expected) != 0
              || ("deposit".equals(b.getPaymentMode()) && b.getDepositAt() == null)) {
            c.rollback();
            return false;
          }
          JdbcUtil.write(
              c,
              "UPDATE payments SET"
                  + " final_amount=?,final_at=CURRENT_TIMESTAMP,final_channel='qr',final_confirmer='SePay"
                  + " Auto' WHERE bill_id=?",
              balance,
              id);
        }
        JdbcUtil.write(c, "UPDATE bills SET transfer_notified_at=NULL WHERE id=?", id);
        String refLabel = (refNo == null || refNo.isBlank()) ? "SePay" : refNo;
        record(
            c,
            customer,
            id,
            "SePay tự động xác nhận đã thu "
                + expected.toPlainString()
                + " đồng qua QR (mã GD: "
                + refLabel
                + ").");
        c.commit();
        return true;
      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public void notifyTransfer(User u, int id) throws SQLException {
    if (!u.getRole().equals("customer"))
      throw new IllegalArgumentException("Chỉ khách gửi thông báo chuyển tiền.");
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        Bill b = bill(c, u, id);
        if (b.getFinalAt() != null
            || b.getDeliveryStatus().equals("cancelled")
            || openRefund(c, id))
          throw new IllegalArgumentException("Đơn không còn chờ thanh toán.");
        if (b.getTransferNotifiedAt() == null) {
          JdbcUtil.write(
              c, "UPDATE bills SET transfer_notified_at=CURRENT_TIMESTAMP WHERE id=?", id);
          record(c, u, id, "Khách thông báo đã chuyển khoản; chưa xác nhận thực thu.");
        }
        c.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public void handover(User u, int id) throws SQLException {
    staff(u);
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        Bill b = bill(c, u, id);
        if (!b.getDeliveryStatus().equals("delivering")
            || (b.getDepositAt() == null && b.getFinalAt() == null)
            || openRefund(c, id))
          throw new IllegalArgumentException("Cần nhận tiền và đơn ở trạng thái Đang bàn giao.");
        JdbcUtil.write(c, "UPDATE bills SET delivery_status='delivered' WHERE id=?", id);
        record(c, u, id, "Xác nhận đã giao xe thực tế cho khách.");
        c.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public void clearTransferNotice(User u, int id, String reason) throws SQLException {
    staff(u);
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        Bill b = bill(c, u, id);
        if (b.getTransferNotifiedAt() == null || b.getFinalAt() != null || openRefund(c, id))
          throw new IllegalArgumentException("Không có thông báo chuyển khoản đang chờ đối chiếu.");
        JdbcUtil.write(c, "UPDATE bills SET transfer_notified_at=NULL WHERE id=?", id);
        record(
            c,
            u,
            id,
            "Nhân viên đã đối chiếu nhưng chưa nhận được khoản tiền khách báo: " + reason);
        c.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  private Refund mapRefund(ResultSet rs) throws SQLException {
    Refund refund = new Refund();
    refund.setId(rs.getInt("id"));
    refund.setPaymentBillId(rs.getInt("payment_bill_id"));
    refund.setManagerId(rs.getInt("manager_id"));
    refund.setCompensation(rs.getBigDecimal("compensation"));
    refund.setRefundAmount(rs.getBigDecimal("refund_amount"));
    refund.setReason(rs.getString("reason"));
    refund.setStatus(rs.getString("status"));
    refund.setConditionNote(rs.getString("condition_note"));
    refund.setProofFile(rs.getString("proof_file"));
    refund.setDisputeNote(rs.getString("dispute_note"));
    refund.setReturned(rs.getBoolean("returned"));
    refund.setReturnToStock(rs.getBoolean("return_to_stock"));
    refund.setReceivedAt(rs.getTimestamp("received_at"));
    refund.setApprovedAt(rs.getTimestamp("approved_at"));
    refund.setCustomerAcceptedAt(rs.getTimestamp("customer_accepted_at"));
    refund.setSettledAt(rs.getTimestamp("settled_at"));
    return refund;
  }

  private List<Refund> findRefunds(Connection connection, String sql, Object... values)
      throws SQLException {
    List<Refund> result = new ArrayList<>();
    try (PreparedStatement statement = JdbcUtil.prepare(connection, sql, values);
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) result.add(mapRefund(rs));
    }
    return result;
  }

  public List<Refund> refunds(int id) throws SQLException {
    try (Connection connection = JdbcUtil.open()) {
      return findRefunds(
          connection, "SELECT * FROM refunds WHERE payment_bill_id=? ORDER BY id DESC", id);
    }
  }

  public void requestCancel(User u, int id, String reason) throws SQLException {
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        Bill b = bill(c, u, id);
        if (b.getDeliveryStatus().equals("cancelled") || openRefund(c, id))
          throw new IllegalArgumentException("Đơn đã hủy hoặc đang có yêu cầu hủy.");
        if (b.getFinalAt() != null && !"manager".equals(u.getRole()))
          throw new IllegalArgumentException("Chỉ quản lý được khởi tạo hủy hóa đơn đã tất toán.");
        if (b.getDepositAt() == null && b.getFinalAt() == null && b.getTransferNotifiedAt() != null)
          throw new IllegalArgumentException(
              "Khách đã báo chuyển khoản. Nhân viên cần đối chiếu khoản tiền trước khi xử lý hủy.");
        if (b.getDepositAt() == null && b.getFinalAt() == null) {
          JdbcUtil.write(
              c,
              "UPDATE bills SET delivery_status='cancelled',cancel_reason=? WHERE id=?",
              reason,
              id);
          // Chỉ cộng trả kho nếu hóa đơn đã được duyệt (đã trừ tồn kho trước đó).
          if (!"processing".equals(b.getDeliveryStatus())) {
            JdbcUtil.write(
                c,
                "UPDATE vehicle_variants SET stock_quantity=stock_quantity+1 WHERE id=?",
                b.getVariantId());
          }
          record(c, u, id, "Hủy đơn chưa thu tiền: " + reason);
        } else {
          JdbcUtil.write(
              c,
              "INSERT INTO refunds(payment_bill_id,manager_id,reason,status) SELECT"
                  + " ?,id,?,'requested' FROM employees WHERE role='manager' AND active=1",
              id,
              reason);
          record(c, u, id, "Gửi yêu cầu hủy/hoàn tiền: " + reason);
        }
        c.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public void receiveRequest(User u, int id, int refund) throws SQLException {
    staff(u);
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        Bill b = bill(c, u, id);
        boolean delivered = b.getDeliveryStatus().equals("delivered");
        int n =
            JdbcUtil.write(
                c,
                "UPDATE refunds SET status=?,return_to_stock=?,condition_note=? WHERE id=? AND"
                    + " payment_bill_id=? AND status='requested'",
                delivered ? "waiting_return" : "review",
                !delivered,
                delivered ? null : "Xe chưa bàn giao; không có hư hỏng phát sinh từ sử dụng.",
                refund,
                id);
        if (n != 1) throw new IllegalArgumentException("Hồ sơ đã đổi trạng thái.");
        record(
            c,
            u,
            id,
            delivered
                ? "Tiếp nhận yêu cầu; chờ khách trả xe."
                : "Tiếp nhận yêu cầu; xe chưa giao, gửi quản lý xem xét hoàn tiền.");
        c.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public void reviewReturn(
      User u,
      int id,
      int refund,
      String note,
      BigDecimal amount,
      boolean received,
      boolean saleable,
      String proof)
      throws SQLException {
    staff(u);
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        Bill b = bill(c, u, id);
        if (b.getDeliveryStatus().equals("delivered") && !received)
          throw new IllegalArgumentException(
              "Chưa nhận lại xe thì chưa được gửi kết quả kiểm tra.");
        int n =
            JdbcUtil.write(
                c,
                """
UPDATE refunds SET condition_note=?,returned=?,return_to_stock=?,compensation=?,proof_file=?,
  received_at=CURRENT_TIMESTAMP,status='review' WHERE id=? AND payment_bill_id=? AND status='waiting_return'
""",
                note,
                received,
                saleable,
                amount,
                proof,
                refund,
                id);
        if (n != 1) throw new IllegalArgumentException("Hồ sơ chưa ở bước kiểm tra xe.");
        record(
            c,
            u,
            id,
            "Nhận lại và kiểm tra xe; bồi thường đề xuất "
                + amount.toPlainString()
                + " đồng; "
                + (saleable ? "đủ điều kiện bán lại." : "chưa đủ điều kiện bán lại."));
        c.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public void decide(User u, int id, int refund, BigDecimal amount, boolean approve)
      throws SQLException {
    if (!u.getRole().equals("manager"))
      throw new IllegalArgumentException("Chỉ quản lý được duyệt.");
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        Bill b = bill(c, u, id);
        BigDecimal received = b.getDepositAmount().add(b.getFinalAmount());
        if (approve && amount.compareTo(received) > 0)
          throw new IllegalArgumentException(
              "Bồi thường vượt tổng đã thu: cần thống nhất lại với khách; hệ thống chưa tự tạo khoản nợ.");
        int n =
            JdbcUtil.write(
                c,
                """
UPDATE refunds SET status=?,compensation=?,refund_amount=?,approved_at=CURRENT_TIMESTAMP,
  customer_accepted_at=NULL WHERE id=? AND payment_bill_id=? AND manager_id=? AND status='review'
""",
                approve ? "customer" : "rejected",
                amount,
                approve ? received.subtract(amount) : BigDecimal.ZERO,
                refund,
                id,
                u.getId());
        if (n != 1) throw new IllegalArgumentException("Hồ sơ chưa sẵn sàng để duyệt.");
        record(
            c,
            u,
            id,
            approve
                ? "Quản lý duyệt mức bồi thường "
                    + amount.toPlainString()
                    + " đồng; chờ khách xác nhận."
                : "Quản lý từ chối yêu cầu hủy.");
        c.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public void customerDecision(
      User u, int id, int refund, boolean accept, String reason, String proposal)
      throws SQLException {
    if (!u.getRole().equals("customer"))
      throw new IllegalArgumentException("Chỉ chủ hóa đơn được xác nhận.");
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        bill(c, u, id);
        List<Refund> versions =
            findRefunds(
                c,
                "SELECT * FROM refunds WHERE id=? AND payment_bill_id=? AND status='customer'",
                refund,
                id);
        if (versions.isEmpty()
            || !Objects.toString(versions.get(0).getApprovedAt(), "").equals(proposal))
          throw new IllegalArgumentException(
              "Khoản đề xuất đã thay đổi. Tải lại để kiểm tra số tiền mới.");
        int n =
            JdbcUtil.write(
                c,
                """
UPDATE refunds SET status=?,customer_accepted_at=CASE WHEN ?=1 THEN CURRENT_TIMESTAMP ELSE NULL END,
  dispute_note=? WHERE id=? AND payment_bill_id=? AND status='customer'
""",
                accept ? "approved" : "review",
                accept,
                accept ? null : reason,
                refund,
                id);
        if (n != 1)
          throw new IllegalArgumentException("Khoản bồi thường đã thay đổi; hãy tải lại.");
        record(
            c,
            u,
            id,
            accept
                ? "Khách đồng ý mức bồi thường và số tiền hoàn."
                : "Khách yêu cầu xem xét lại: " + reason);
        c.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public void settle(User u, int id, int refund) throws SQLException {
    staff(u);
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        Bill b = bill(c, u, id);
        List<Refund> rows =
            findRefunds(
                c,
                "SELECT * FROM refunds WHERE id=? AND payment_bill_id=? AND status='approved'",
                refund,
                id);
        if (rows.isEmpty() || b.getDeliveryStatus().equals("cancelled"))
          throw new IllegalArgumentException("Chưa có đồng ý của khách hoặc hồ sơ đã chốt.");
        Refund f = rows.get(0);
        JdbcUtil.write(
            c,
            "UPDATE refunds SET status='settled',settled_at=CURRENT_TIMESTAMP WHERE id=?",
            refund);
        JdbcUtil.write(
            c,
            "UPDATE bills SET delivery_status='cancelled',cancel_reason=? WHERE id=?",
            f.getReason(),
            id);
        if (!b.getDeliveryStatus().equals("delivered") || Boolean.TRUE.equals(f.isReturnToStock()))
          JdbcUtil.write(
              c,
              "UPDATE vehicle_variants SET stock_quantity=stock_quantity+1 WHERE id=?",
              b.getVariantId());
        record(
            c,
            u,
            id,
            "Chốt hủy; khoản hoàn "
                + f.getRefundAmount()
                + " đồng. "
                + (Boolean.TRUE.equals(f.isReturnToStock())
                    ? "Đã đưa xe trở lại tồn bán."
                    : "Xe chưa đủ điều kiện bán lại, không cộng tồn bán."));
        c.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public List<Refund> allRefunds() throws SQLException {
    String sql =
        "SELECT r.*,b.buyer_name,c.full_name AS profile_customer_name,b.vehicle_label AS"
            + " vehicle,p.deposit_amount,p.final_amount FROM refunds r JOIN bills b ON b.id=r.payment_bill_id JOIN"
            + " customers c ON c.id=b.customer_id JOIN payments p ON p.bill_id=b.id ORDER BY r.id"
            + " DESC";
    List<Refund> result = new ArrayList<>();
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) {
        Refund refund = mapRefund(rs);
        String name = rs.getString("buyer_name");
        if (name == null) name = rs.getString("profile_customer_name");
        refund.setCustomerName(name);
        refund.setVehicle(rs.getString("vehicle"));
        refund.setDepositAmount(rs.getBigDecimal("deposit_amount"));
        refund.setReceivedAmount(rs.getBigDecimal("deposit_amount").add(rs.getBigDecimal("final_amount")));
        result.add(refund);
      }
    }
    return result;
  }
}
