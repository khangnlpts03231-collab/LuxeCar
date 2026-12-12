// Phụ trách: Hoàng Gia Khiêm.
package vn.luxe.service;

import jakarta.mail.MessagingException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.*;
import java.util.Locale;
import java.util.UUID;
import vn.luxe.dao.UserDAO;
import vn.luxe.model.ResetAccount;
import vn.luxe.util.JdbcUtil;
import vn.luxe.util.MailUtil;

/** Nhân viên: gửi mật khẩu random. Khách hàng: gửi PIN, xác minh rồi tự đặt mật khẩu. */
public class PasswordService {
  private final UserDAO userDAO = new UserDAO();
  private final SecureRandom random = new SecureRandom();

  // Lưu dấu kiểm tra PIN, không lưu trực tiếp mã PIN trong database.
  private byte[] digest(String value) {
    try {
      return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("Không tạo được mã xác minh.", e);
    }
  }

  private Timestamp now(Connection connection) throws SQLException {
    try (PreparedStatement statement =
            connection.prepareStatement("SELECT SYSUTCDATETIME() AS now");
        ResultSet rs = statement.executeQuery()) {
      rs.next();
      return rs.getTimestamp("now");
    }
  }

  /** Chọn ngẫu nhiên 12 ký tự từ tập chữ và số. */
  private String randomPassword() {
    String letters = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    StringBuilder value = new StringBuilder();
    for (int i = 0; i < 12; i++) {
      int position = random.nextInt(letters.length());
      value.append(letters.charAt(position));
    }
    return value.toString();
  }

  public void sendEmployeePassword(String email) throws SQLException {
    if (!MailUtil.configured())
      throw new IllegalStateException("Chưa cấu hình email gửi đi. Vui lòng liên hệ showroom.");
    try (Connection connection = JdbcUtil.open()) {
      connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      connection.setAutoCommit(false);
      try {
        ResetAccount account = userDAO.findResetAccount(connection, email, "employees");
        if (account == null) {
          connection.commit();
          return;
        }
        Timestamp sent = account.getResetSentAt();
        if (sent != null && now(connection).getTime() - sent.getTime() < 60000) {
          connection.commit();
          return;
        }
        String password = randomPassword();
        int changed = userDAO.resetEmployeePassword(connection, account.getId(), password);
        if (changed != 1)
          throw new IllegalArgumentException("Không cập nhật được tài khoản nhân viên.");
        MailUtil.sendPassword(email, password);
        connection.commit();
      } catch (MessagingException e) {
        connection.rollback();
        throw new IllegalStateException(
            "Chưa gửi được email mật khẩu mới. Mật khẩu cũ vẫn được giữ; vui lòng thử lại sau.", e);
      } catch (SQLException | RuntimeException e) {
        connection.rollback();
        throw e;
      }
    }
  }

  public void forgot(String email) throws SQLException {
    if (!MailUtil.configured())
      throw new IllegalStateException("Chưa cấu hình email gửi đi. Vui lòng liên hệ showroom.");
    try (Connection connection = JdbcUtil.open()) {
      connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      connection.setAutoCommit(false);
      try {
        ResetAccount account = userDAO.findResetAccount(connection, email, "customers");
        if (account == null) {
          connection.commit();
          return;
        }
        Timestamp sent = account.getResetSentAt();
        if (sent != null && now(connection).getTime() - sent.getTime() < 60000) {
          connection.commit();
          return;
        }
        String pin = String.format(Locale.ROOT, "%06d", random.nextInt(1000000));
        userDAO.saveResetPin(
            connection, "customers", account.getId(), digest("pin:" + email + ":" + pin));
        MailUtil.sendPin(email, pin);
        connection.commit();
      } catch (MessagingException e) {
        connection.rollback();
        throw new IllegalStateException(
            "Chưa gửi được mã PIN. Mật khẩu cũ vẫn được giữ; vui lòng thử lại sau.", e);
      } catch (SQLException | RuntimeException e) {
        connection.rollback();
        throw e;
      }
    }
  }

  public String verifyPin(String email, String pin) throws SQLException {
    if (pin == null || !pin.matches("[0-9]{6}"))
      throw new IllegalArgumentException("Nhập mã PIN gồm đúng 6 chữ số.");
    String grant;
    try (Connection connection = JdbcUtil.open()) {
      connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      connection.setAutoCommit(false);
      try {
        grant = checkPin(connection, email, pin);
        // PIN sai cũng commit để lưu số lần nhập sai.
        connection.commit();
      } catch (SQLException | RuntimeException e) {
        connection.rollback();
        throw e;
      }
    }
    if (grant == null)
      throw new IllegalArgumentException(
          "PIN không đúng, đã hết hạn hoặc đã dùng. Nhập sai tối đa 5 lần; sau đó cần yêu cầu mã"
              + " mới.");
    return grant;
  }

  private String checkPin(Connection connection, String email, String pin) throws SQLException {
    ResetAccount account = userDAO.findResetAccount(connection, email, "customers");
    if (account == null) return null;
    byte[] stored = account.getResetDigest();
    Timestamp until = account.getResetUntil();
    if (stored == null
        || until == null
        || !until.after(now(connection))
        || account.getResetAttempts() >= 5) return null;
    if (!MessageDigest.isEqual(stored, digest("pin:" + email + ":" + pin))) {
      userDAO.failResetPin(connection, "customers", account.getId());
      return null;
    }
    String grant = UUID.randomUUID().toString();
    // PIN dùng một lần: thay bằng dấu kiểm tra quyền đặt mật khẩu mới.
    userDAO.saveResetGrant(
        connection, "customers", account.getId(), digest("grant:" + email + ":" + grant));
    return grant;
  }

  public void reset(String email, String grant, String password) throws SQLException {
    if (grant == null || grant.isBlank())
      throw new IllegalArgumentException("Bạn cần xác minh mã PIN trước.");
    int changed = 0;
    try (Connection connection = JdbcUtil.open()) {
      connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      connection.setAutoCommit(false);
      try {
        ResetAccount account = userDAO.findResetAccount(connection, email, "customers");
        if (account != null)
          changed =
              userDAO.completeReset(
                  connection,
                  "customers",
                  account.getId(),
                  digest("grant:" + email + ":" + grant),
                  password);
        connection.commit();
      } catch (SQLException | RuntimeException e) {
        connection.rollback();
        throw e;
      }
    }
    if (changed != 1)
      throw new IllegalArgumentException(
          "Quyền đặt mật khẩu đã hết hạn hoặc đã dùng. Vui lòng yêu cầu mã PIN mới.");
  }
}
