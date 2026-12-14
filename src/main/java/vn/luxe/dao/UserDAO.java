// Phụ trách: Trần Ngọc Diễm Huyền.
package vn.luxe.dao;

import java.sql.*;
import java.util.*;
import vn.luxe.model.*;
import vn.luxe.model.Staff;
import vn.luxe.util.JdbcUtil;
import vn.luxe.util.SearchUtil;

public class UserDAO {
  public User login(String email, String password) throws SQLException {
    // Tìm tài khoản nội bộ trước, sau đó tìm khách hàng. Chỉ có hai bảng tài khoản.
    String sql =
        "SELECT id,email,full_name,password,role,avatar FROM employees WHERE email=? AND active=1";
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, email);
      try (ResultSet rs = statement.executeQuery()) {
        if (rs.next() && password.equals(rs.getString("password")))
          return new User(
              rs.getInt("id"),
              rs.getString("email"),
              rs.getString("full_name"),
              rs.getString("role"),
              rs.getString("avatar"));
      }
    }
    sql = "SELECT id,email,full_name,password,avatar FROM customers WHERE email=?";
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, email);
      try (ResultSet rs = statement.executeQuery()) {
        if (rs.next() && password.equals(rs.getString("password")))
          return new User(
              rs.getInt("id"),
              rs.getString("email"),
              rs.getString("full_name"),
              "customer",
              rs.getString("avatar"));
      }
    }
    return null;
  }

  public boolean enabled(User user) throws SQLException {
    return JdbcUtil.exists(
        "SELECT id FROM employees WHERE active=1 AND id=? AND role=?",
        user.getId(),
        user.getRole());
  }

  // Hai bảng tài khoản cố định: nội bộ nhận mật khẩu random, khách nhận PIN.
  private static final List<String> ROLE_TABLES = List.of("employees", "customers");

  private String activeOnly(String table) {
    return table.equals("customers") ? "" : " AND active=1";
  }

  /** Khóa đúng tài khoản trong transaction; không nhận tên bảng từ form. */
  public ResetAccount findResetAccount(Connection connection, String email, String table)
      throws SQLException {
    if (!ROLE_TABLES.contains(table))
      throw new IllegalArgumentException("Bảng tài khoản không hợp lệ.");
    String sql =
        "SELECT id,reset_digest,reset_until,reset_sent_at,reset_attempts FROM "
            + table
            + " WITH (UPDLOCK,HOLDLOCK) WHERE email=? AND password IS NOT NULL"
            + activeOnly(table);
    try (PreparedStatement statement = JdbcUtil.prepare(connection, sql, email);
        ResultSet rs = statement.executeQuery()) {
      if (!rs.next()) return null;
      ResetAccount account = new ResetAccount();
      account.setId(rs.getInt("id"));
      account.setResetDigest(rs.getBytes("reset_digest"));
      account.setResetUntil(rs.getTimestamp("reset_until"));
      account.setResetSentAt(rs.getTimestamp("reset_sent_at"));
      account.setResetAttempts(rs.getInt("reset_attempts"));
      account.setTable(table);
      return account;
    }
  }

  public int resetEmployeePassword(Connection c, int id, String password) throws SQLException {
    return JdbcUtil.write(
        c,
        "UPDATE employees SET password=?,reset_digest=NULL,reset_until=NULL,"
            + "reset_attempts=0,reset_sent_at=SYSUTCDATETIME() WHERE id=? AND active=1",
        password,
        id);
  }

  public void saveResetPin(Connection c, String table, int id, byte[] digest) throws SQLException {
    if (!ROLE_TABLES.contains(table))
      throw new IllegalArgumentException("Bảng tài khoản không hợp lệ.");
    JdbcUtil.write(
        c,
        "UPDATE "
            + table
            + " SET reset_digest=?,reset_attempts=0,reset_until=DATEADD(minute,10,SYSUTCDATETIME()),reset_sent_at=SYSUTCDATETIME()"
            + " WHERE id=?",
        digest,
        id);
  }

  public void failResetPin(Connection c, String table, int id) throws SQLException {
    if (!ROLE_TABLES.contains(table))
      throw new IllegalArgumentException("Bảng tài khoản không hợp lệ.");
    JdbcUtil.write(
        c,
        "UPDATE "
            + table
            + " SET reset_attempts=reset_attempts+1,"
            + "reset_digest=reset_digest WHERE id=?",
        id);
  }

  public void saveResetGrant(Connection c, String table, int id, byte[] digest)
      throws SQLException {
    if (!ROLE_TABLES.contains(table))
      throw new IllegalArgumentException("Bảng tài khoản không hợp lệ.");
    JdbcUtil.write(
        c,
        "UPDATE "
            + table
            + " SET reset_digest=?,reset_attempts=0,"
            + "reset_until=DATEADD(minute,5,SYSUTCDATETIME()) WHERE id=?",
        digest,
        id);
  }

  public int completeReset(Connection c, String table, int id, byte[] grantDigest, String password)
      throws SQLException {
    if (!ROLE_TABLES.contains(table))
      throw new IllegalArgumentException("Bảng tài khoản không hợp lệ.");
    return JdbcUtil.write(
        c,
        "UPDATE "
            + table
            + " SET password=?,reset_digest=NULL,reset_until=NULL,reset_attempts=0 WHERE id=? AND"
            + " reset_digest=? AND reset_until>SYSUTCDATETIME() AND password IS NOT NULL"
            + activeOnly(table),
        password,
        id,
        grantDigest);
  }

  static void checkEmail(Connection c, String email, int editingEmployee) throws SQLException {
    boolean employeeExists =
        JdbcUtil.exists(
            c, "SELECT id FROM employees WHERE email=? AND id<>?", email, editingEmployee);
    boolean customerExists = JdbcUtil.exists(c, "SELECT id FROM customers WHERE email=?", email);
    if (employeeExists || customerExists)
      throw new IllegalArgumentException("Email đã có tài khoản.");
  }

  public void register(String email, String password, String name, String phone, String address)
      throws SQLException {
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        checkEmail(c, email, 0);
        JdbcUtil.write(
            c,
            "INSERT INTO customers(email,password,full_name,phone,address)" + " VALUES(?,?,?,?,?)",
            email,
            password,
            name,
            phone,
            address);
        c.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  private Customer mapCustomer(ResultSet rs) throws SQLException {
    Customer customer = new Customer();
    customer.setId(rs.getInt("id"));
    customer.setFullName(rs.getString("full_name"));
    customer.setEmail(rs.getString("email"));
    customer.setPhone(rs.getString("phone"));
    customer.setCccd(rs.getString("cccd"));
    customer.setAddress(rs.getString("address"));
    customer.setGoogleSub(rs.getString("google_sub"));
    customer.setPassword(rs.getString("password"));
    customer.setHasPassword(rs.getString("password") != null);
    customer.setAvatar(rs.getString("avatar"));
    customer.setBio(rs.getString("bio"));
    return customer;
  }

  private Customer customer(Connection connection, String sql, Object... values)
      throws SQLException {
    try (PreparedStatement statement = JdbcUtil.prepare(connection, sql, values);
        ResultSet rs = statement.executeQuery()) {
      if (rs.next()) return mapCustomer(rs);
      return null;
    }
  }

  public Customer profile(int customerId) throws SQLException {
    try (Connection connection = JdbcUtil.open()) {
      Customer customer = customer(connection, "SELECT * FROM customers WHERE id=?", customerId);
      if (customer == null) throw new IllegalArgumentException("Không tìm thấy khách hàng.");
      customer.setPassword(null); // Chỉ gửi cờ hasPassword cho form, không gửi mật khẩu ra JSP.
      return customer;
    }
  }

  public void updateProfile(
      int id, String name, String phone, String address, String bio, String avatar)
      throws SQLException {
    String sql =
        "UPDATE customers SET full_name=?,phone=?,address=?,bio=?,avatar=? WHERE id=?";
    if (JdbcUtil.write(sql, name, phone, address, bio, avatar, id) != 1)
      throw new IllegalArgumentException("Không tìm thấy hồ sơ khách hàng.");
  }

  public Staff findEmployeeProfile(int employeeId) throws SQLException {
    String sql =
        "SELECT id,email,full_name,phone,role,active,avatar,bio FROM employees WHERE id=?";
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement = JdbcUtil.prepare(connection, sql, employeeId);
        ResultSet rs = statement.executeQuery()) {
      if (!rs.next()) throw new IllegalArgumentException("Không tìm thấy hồ sơ tài khoản nội bộ.");
      Staff staff = new Staff();
      staff.setId(rs.getInt("id"));
      staff.setEmail(rs.getString("email"));
      staff.setFullName(rs.getString("full_name"));
      staff.setPhone(rs.getString("phone"));
      staff.setRole(rs.getString("role"));
      staff.setActive(rs.getBoolean("active"));
      staff.setAvatar(rs.getString("avatar"));
      staff.setBio(rs.getString("bio"));
      return staff;
    }
  }

  public void updateEmployeeProfile(
      int id, String name, String phone, String bio, String avatar) throws SQLException {
    String sql = "UPDATE employees SET full_name=?,phone=?,bio=?,avatar=? WHERE id=?";
    if (JdbcUtil.write(sql, name, phone, bio, avatar, id) != 1)
      throw new IllegalArgumentException("Không tìm thấy hồ sơ tài khoản nội bộ.");
  }

  public void changeEmployeePassword(int id, String currentPassword, String newPassword)
      throws SQLException {
    try (Connection connection = JdbcUtil.open()) {
      connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      connection.setAutoCommit(false);
      try {
        String sql = "SELECT password FROM employees WHERE id=? AND active=1";
        try (PreparedStatement statement = JdbcUtil.prepare(connection, sql, id);
            ResultSet rs = statement.executeQuery()) {
          if (!rs.next()) throw new IllegalArgumentException("Không tìm thấy tài khoản.");
          String storedPassword = rs.getString("password");
          if (storedPassword == null || !storedPassword.equals(currentPassword))
            throw new IllegalArgumentException("Mật khẩu hiện tại chưa đúng.");
        }
        JdbcUtil.write(
            connection,
            "UPDATE employees SET password=?,reset_digest=NULL,reset_until=NULL WHERE id=?",
            newPassword,
            id);
        connection.commit();
      } catch (SQLException | RuntimeException e) {
        connection.rollback();
        throw e;
      }
    }
  }

  public void changePassword(int id, String current, String password, boolean recentGoogle)
      throws SQLException {
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        Customer account = customer(c, "SELECT * FROM customers WHERE id=?", id);
        if (account == null) throw new IllegalArgumentException("Không tìm thấy tài khoản.");
        String old = account.getPassword();
        if (old != null && !old.equals(current))
          throw new IllegalArgumentException("Mật khẩu hiện tại chưa đúng.");
        if (old == null && !recentGoogle)
          throw new IllegalArgumentException(
              "Đăng nhập Google lại trước khi đặt mật khẩu lần đầu.");
        JdbcUtil.write(
            c,
            "UPDATE customers SET password=?,reset_digest=NULL,reset_until=NULL WHERE id=?",
            password,
            id);
        c.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public User googleFind(String subject) throws SQLException {
    try (Connection connection = JdbcUtil.open()) {
      Customer account =
          customer(connection, "SELECT * FROM customers WHERE google_sub=?", subject);
      if (account == null) return null;
      return new User(
          account.getId(), account.getEmail(), account.getFullName(), "customer", account.getAvatar());
    }
  }

  public User googleComplete(
      String subject,
      String email,
      String name,
      String phone,
      String address,
      boolean authoritative)
      throws SQLException {
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        Customer account = customer(c, "SELECT * FROM customers WHERE email=?", email);
        if (account != null) {
          if (account.getGoogleSub() != null && !subject.equals(account.getGoogleSub()))
            throw new IllegalArgumentException("Email đã liên kết một tài khoản Google khác.");
          if (account.getGoogleSub() == null && !authoritative)
            throw new IllegalArgumentException(
                "Email ngoài Gmail/Workspace chưa thể tự liên kết. Hãy dùng cách đăng nhập hiện"
                    + " có.");
          JdbcUtil.write(
              c, "UPDATE customers SET google_sub=? WHERE id=?", subject, account.getId());
        } else {
          checkEmail(c, email, 0);
          JdbcUtil.write(
              c,
              "INSERT INTO customers(email,full_name,phone,address,google_sub) VALUES(?,?,?,?,?)",
              email,
              name,
              phone,
              address,
              subject);
        }
        account = customer(c, "SELECT * FROM customers WHERE google_sub=?", subject);
        User transactionResult =
            new User(
                account.getId(),
                account.getEmail(),
                account.getFullName(),
                "customer",
                account.getAvatar());
        c.commit();
        return transactionResult;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  private static final String CUSTOMER_FILTER =
      " WHERE (c.full_name LIKE ? OR c.email LIKE ? OR c.phone LIKE ? OR c.cccd LIKE ?)";

  public int countCustomers(String query) throws SQLException {
    String term = SearchUtil.like(query);
    return JdbcUtil.count(
        "SELECT COUNT(*) FROM customers c" + CUSTOMER_FILTER, term, term, term, term);
  }

  public List<Customer> searchCustomers(String query, int offset, int size) throws SQLException {
    List<Customer> result = new ArrayList<>();
    String term = SearchUtil.like(query);
    String sql =
        "SELECT c.*,(SELECT COUNT(*) FROM bills b WHERE b.customer_id=c.id) AS orders FROM"
            + " customers c"
            + CUSTOMER_FILTER
            + " ORDER BY c.id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement =
            JdbcUtil.prepare(connection, sql, term, term, term, term, offset, size);
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) {
        Customer customer = mapCustomer(rs);
        customer.setPassword(null);
        customer.setOrders(rs.getInt("orders"));
        result.add(customer);
      }
    }
    return result;
  }

  private Staff mapStaff(ResultSet rs) throws SQLException {
    Staff staff = new Staff();
    staff.setId(rs.getInt("id"));
    staff.setEmail(rs.getString("email"));
    staff.setFullName(rs.getString("full_name"));
    staff.setPhone(rs.getString("phone"));
    staff.setActive(rs.getBoolean("active"));
    return staff;
  }

  private List<Staff> findStaffBySql(String sql, Object... values) throws SQLException {
    List<Staff> list = new ArrayList<>();
    try (Connection c = JdbcUtil.open();
        PreparedStatement stmt = JdbcUtil.prepare(c, sql, values);
        ResultSet rs = stmt.executeQuery()) {
      while (rs.next()) list.add(mapStaff(rs));
    }
    return list;
  }

  private static final String STAFF_FIELDS =
      "SELECT id,email,full_name,phone,active FROM employees ";
  private static final String STAFF_FILTER =
      "WHERE role='employee' AND full_name LIKE ? AND email LIKE ? AND (?=-1 OR active=?) ";

  public Staff findStaffById(int id) throws SQLException {
    List<Staff> list = findStaffBySql(STAFF_FIELDS + "WHERE id=? AND role='employee'", id);
    if (list.isEmpty()) throw new IllegalArgumentException("Không tìm thấy nhân viên.");
    return list.get(0);
  }

  public int countStaff(String name, String email, int status) throws SQLException {
    return JdbcUtil.count(
        "SELECT COUNT(*) FROM employees " + STAFF_FILTER,
        "%" + name + "%",
        "%" + email + "%",
        status,
        status);
  }

  public List<Staff> searchStaff(String name, String email, int status, int offset, int size)
      throws SQLException {
    return findStaffBySql(
        STAFF_FIELDS + STAFF_FILTER + "ORDER BY id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY",
        "%" + name + "%",
        "%" + email + "%",
        status,
        status,
        offset,
        size);
  }

  public int createStaff(Staff staff) throws SQLException {
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        checkEmail(c, staff.getEmail(), 0);
        int transactionResult =
            JdbcUtil.write(
                c,
                """
                INSERT INTO employees(email,password,full_name,phone,active,role)
                VALUES(?,?,?,?,?,'employee')
                """,
                staff.getEmail(),
                staff.getPassword(),
                staff.getFullName(),
                staff.getPhone(),
                staff.isActive());
        c.commit();
        return transactionResult;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public int updateStaff(Staff staff) throws SQLException {
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        checkEmail(c, staff.getEmail(), staff.getId());
        // Để trống mật khẩu khi sửa thì giữ mật khẩu hiện tại, không đưa mật khẩu cũ ra JSP.
        int changed =
            JdbcUtil.write(
                c,
                """
UPDATE employees SET email=?,full_name=?,phone=?,active=?,reset_digest=NULL,reset_until=NULL
WHERE id=? AND role='employee'
""",
                staff.getEmail(),
                staff.getFullName(),
                staff.getPhone(),
                staff.isActive(),
                staff.getId());
        if (!staff.getPassword().isEmpty())
          JdbcUtil.write(
              c,
              "UPDATE employees SET password=? WHERE id=? AND role='employee'",
              staff.getPassword(),
              staff.getId());
        int transactionResult = changed;
        c.commit();
        return transactionResult;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public int updateStaffStatus(int id, boolean active) throws SQLException {
    // Không có câu DELETE nhân viên. Cũng không sửa được dòng quản lý bằng ID giả.
    return JdbcUtil.write(
        "UPDATE employees SET active=? WHERE id=? AND role='employee'", active, id);
  }
}
