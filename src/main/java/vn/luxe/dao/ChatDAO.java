// Phụ trách: Nguyễn Quang Khải.
package vn.luxe.dao;

import com.google.gson.Gson;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import vn.luxe.model.*;
import vn.luxe.util.*;

/**
 * Mỗi cuộc trò chuyện nằm trong conversation của hóa đơn; chỉ người được phân công mới được trả
 * lời.
 */
public class ChatDAO {
  private final Gson gson = new Gson();
  private static final String PEOPLE =
      " FROM bills b JOIN customers c ON c.id=b.customer_id JOIN employees e ON e.id=b.employee_id"
          + " LEFT JOIN employees ce ON ce.id=b.chat_employee_id ";
  private static final String FIELDS =
      "SELECT b.*,c.full_name AS profile_name,e.full_name AS employee_name,ce.full_name AS"
          + " current_chat_name";

  private String scope(User user) {
    if ("manager".equals(user.getRole())) return "1=?";
    if ("customer".equals(user.getRole())) return "b.customer_id=?";
    if ("employee".equals(user.getRole())) return "(b.employee_id=? OR b.chat_employee_id=?)";
    throw new IllegalArgumentException("Vai trò không hợp lệ.");
  }

  private List<Object> values(User user) {
    List<Object> values = new ArrayList<>();
    if ("manager".equals(user.getRole())) values.add(1);
    else values.add(user.getId());
    if ("employee".equals(user.getRole())) values.add(user.getId());
    return values;
  }

  private String where(User user, String query, List<Object> values) {
    values.addAll(values(user));
    String sql = " WHERE " + scope(user);
    if (!query.isEmpty()) {
      sql +=
          " AND (CONVERT(varchar(20),b.id)=? OR b.buyer_name LIKE ? OR c.full_name LIKE ? "
              + "OR ce.full_name LIKE ? OR e.full_name LIKE ? OR b.vehicle_label LIKE ?)";
      values.add(query.toUpperCase(Locale.ROOT).replaceFirst("^LM[- ]?", ""));
      for (int i = 0; i < 5; i++) values.add(SearchUtil.like(query));
    }
    return sql;
  }

  private Bill mapBill(ResultSet rs) throws SQLException {
    Bill bill = new Bill();
    bill.setId(rs.getInt("id"));
    bill.setCustomerId(rs.getInt("customer_id"));
    bill.setEmployeeId(rs.getInt("employee_id"));
    bill.setChatEmployeeId(rs.getInt("chat_employee_id"));
    bill.setCustomerName(rs.getString("buyer_name"));
    if (bill.getCustomerName() == null) bill.setCustomerName(rs.getString("profile_name"));
    bill.setEmployeeName(rs.getString("employee_name"));
    bill.setInvoiceEmployee(bill.getEmployeeName());
    bill.setVehicleLabel(rs.getString("vehicle_label"));
    bill.setDeliveryStatus(rs.getString("delivery_status"));
    bill.setStatusLabel(InvoiceUtil.status(bill.getDeliveryStatus()));
    bill.setConversation(rs.getString("conversation"));
    bill.setCustomerReadCount(rs.getInt("customer_read_count"));
    bill.setEmployeeReadCount(rs.getInt("employee_read_count"));
    if (bill.getChatEmployeeId() == 0) {
      bill.setChatOwner(bill.getEmployeeId());
      bill.setChatName(bill.getEmployeeName());
    } else {
      bill.setChatOwner(bill.getChatEmployeeId());
      bill.setChatName(rs.getString("current_chat_name"));
    }
    return bill;
  }

  public Bill find(User user, int id) throws SQLException {
    List<Object> values = values(user);
    values.add(id);
    String sql = FIELDS + PEOPLE + " WHERE " + scope(user) + " AND b.id=?";
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement = JdbcUtil.prepare(connection, sql, values.toArray());
        ResultSet rs = statement.executeQuery()) {
      if (!rs.next())
        throw new IllegalArgumentException("Cuộc trò chuyện ngoài phạm vi tài khoản.");
      return mapBill(rs);
    }
  }

  public boolean canReply(User user, Bill bill) {
    return "customer".equals(user.getRole()) || bill.getChatOwner() == user.getId();
  }

  public int count(User user, String query) throws SQLException {
    List<Object> values = new ArrayList<>();
    String where = where(user, query, values);
    return JdbcUtil.count("SELECT COUNT(*)" + PEOPLE + where, values.toArray());
  }

  public int pageFor(User user, int id) throws SQLException {
    find(user, id);
    List<Object> values = values(user);
    values.add(id);
    int before =
        JdbcUtil.count(
            "SELECT COUNT(*)" + PEOPLE + " WHERE " + scope(user) + " AND b.id>?", values.toArray());
    return before / 10 + 1;
  }

  private List<Message> parse(String json) {
    List<Message> result = new ArrayList<>();
    if (json == null || json.isBlank()) return result;
    Message[] messages = gson.fromJson(json, Message[].class);
    if (messages != null) Collections.addAll(result, messages);
    return result;
  }

  public List<Bill> inbox(User user, String query, int offset, int size) throws SQLException {
    List<Object> values = new ArrayList<>();
    String where = where(user, query, values);
    values.add(offset);
    values.add(size);
    String sql =
        FIELDS + PEOPLE + where + " ORDER BY b.id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
    List<Bill> result = new ArrayList<>();
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement = JdbcUtil.prepare(connection, sql, values.toArray());
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) {
        Bill bill = mapBill(rs);
        List<Message> messages = parse(bill.getConversation());
        if (!messages.isEmpty()) bill.setLastMessage(messages.get(messages.size() - 1).getBody());
        int unread = 0;
        for (int i = 0; i < messages.size(); i++) {
          Message message = messages.get(i);
          if ("customer".equals(user.getRole())) {
            if (i >= bill.getCustomerReadCount()
                && ("employee".equals(message.getSender())
                    || "manager".equals(message.getSender()))) unread++;
          } else if (i >= bill.getEmployeeReadCount() && "customer".equals(message.getSender()))
            unread++;
        }
        bill.setUnread(unread);
        result.add(bill);
      }
    }
    return result;
  }

  public List<Message> messages(User user, int id, int after) throws SQLException {
    Bill bill = find(user, id);
    List<Message> all = parse(bill.getConversation());
    List<Message> result = new ArrayList<>();
    for (int i = 0; i < all.size(); i++) {
      Message message = all.get(i);
      message.setId(i + 1);
      if (message.getSenderName() == null) {
        if ("customer".equals(message.getSender())) message.setSenderName(bill.getCustomerName());
        else if ("manager".equals(message.getSender())) message.setSenderName("Quản lý");
        else message.setSenderName(bill.getEmployeeName());
      }
      if (i >= after) result.add(message);
    }
    return result;
  }

  public void read(User user, int id, int count, Bill bill) throws SQLException {
    if (!canReply(user, bill)) return;
    String column = "employee_read_count";
    if ("customer".equals(user.getRole())) column = "customer_read_count";
    String sql = "UPDATE bills SET " + column + "=? WHERE id=? AND " + column + "<?";
    List<Object> values = new ArrayList<>(List.of(count, id, count));
    if (!"customer".equals(user.getRole())) {
      sql += " AND (chat_employee_id=? OR (chat_employee_id IS NULL AND employee_id=?))";
      values.add(user.getId());
      values.add(user.getId());
    }
    JdbcUtil.write(sql, values.toArray());
  }

  private void append(
      Connection connection, int id, String sender, int senderId, String name, String body)
      throws SQLException {
    List<Message> messages;
    String sql = "SELECT conversation FROM bills WITH(UPDLOCK,HOLDLOCK) WHERE id=?";
    try (PreparedStatement statement = JdbcUtil.prepare(connection, sql, id);
        ResultSet rs = statement.executeQuery()) {
      if (!rs.next()) throw new IllegalArgumentException("Không tìm thấy hóa đơn.");
      messages = parse(rs.getString("conversation"));
    }
    Message message = new Message();
    message.setSender(sender);
    message.setSenderId(senderId);
    message.setSenderName(name);
    message.setBody(body);
    message.setSentAt(
        LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"))
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    messages.add(message);
    JdbcUtil.write(
        connection, "UPDATE bills SET conversation=? WHERE id=?", gson.toJson(messages), id);
  }

  public void send(User user, int id, String body) throws SQLException {
    find(user, id);
    try (Connection connection = JdbcUtil.open()) {
      connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      connection.setAutoCommit(false);
      try {
        String sql =
            "SELECT customer_id,employee_id,chat_employee_id FROM bills WITH(UPDLOCK,HOLDLOCK)"
                + " WHERE id=?";
        try (PreparedStatement statement = JdbcUtil.prepare(connection, sql, id);
            ResultSet rs = statement.executeQuery()) {
          if (!rs.next()) throw new IllegalArgumentException("Không tìm thấy hóa đơn.");
          int owner = rs.getInt("chat_employee_id");
          if (rs.wasNull()) owner = rs.getInt("employee_id");
          boolean allowed;
          if ("customer".equals(user.getRole())) allowed = rs.getInt("customer_id") == user.getId();
          else allowed = owner == user.getId();
          if (!allowed)
            throw new IllegalStateException(
                "Bạn đang xem hội thoại. Cần xác nhận đổi người trả lời trước khi gửi tin.");
        }
        append(connection, id, user.getRole(), user.getId(), user.getFullName(), body);
        connection.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        connection.rollback();
        throw e;
      }
    }
  }

  public List<Staff> responders() throws SQLException {
    List<Staff> result = new ArrayList<>();
    String sql =
        "SELECT id,full_name,role FROM employees WHERE active=1 ORDER BY role DESC,full_name,id";
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) {
        Staff staff = new Staff();
        staff.setId(rs.getInt("id"));
        staff.setFullName(rs.getString("full_name"));
        staff.setRole(rs.getString("role"));
        result.add(staff);
      }
    }
    return result;
  }

  public void assign(User user, int id, int expected, int target) throws SQLException {
    if (!"manager".equals(user.getRole()))
      throw new IllegalStateException("Chỉ quản lý được đổi người trả lời.");
    try (Connection connection = JdbcUtil.open()) {
      connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      connection.setAutoCommit(false);
      try {
        String sql =
            "SELECT employee_id,chat_employee_id FROM bills WITH(UPDLOCK,HOLDLOCK) WHERE id=?";
        int owner;
        try (PreparedStatement statement = JdbcUtil.prepare(connection, sql, id);
            ResultSet rs = statement.executeQuery()) {
          if (!rs.next()) throw new IllegalArgumentException("Không tìm thấy hóa đơn.");
          owner = rs.getInt("chat_employee_id");
          if (rs.wasNull()) owner = rs.getInt("employee_id");
        }
        if (owner != expected)
          throw new IllegalStateException(
              "Người trả lời vừa thay đổi. Tải lại hội thoại để kiểm tra.");
        if (expected == target)
          throw new IllegalArgumentException("Người này đang phụ trách trả lời.");
        String oldName = employeeName(connection, owner, false),
            newName = employeeName(connection, target, true);
        JdbcUtil.write(connection, "UPDATE bills SET chat_employee_id=? WHERE id=?", target, id);
        String text =
            user.getFullName()
                + " đã chuyển người trả lời từ "
                + oldName
                + " sang "
                + newName
                + ".";
        append(connection, id, "system", user.getId(), "Hệ thống", text);
        new BillDAO().record(connection, user, id, text);
        connection.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        connection.rollback();
        throw e;
      }
    }
  }

  private String employeeName(Connection connection, int id, boolean mustBeActive)
      throws SQLException {
    try (PreparedStatement statement =
            JdbcUtil.prepare(connection, "SELECT full_name,active FROM employees WHERE id=?", id);
        ResultSet rs = statement.executeQuery()) {
      if (!rs.next() || (mustBeActive && !rs.getBoolean("active")))
        throw new IllegalArgumentException(
            "Người trả lời phải là tài khoản nội bộ đang hoạt động.");
      return rs.getString("full_name");
    }
  }
}
