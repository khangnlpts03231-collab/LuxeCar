// Phụ trách: Trần Ngọc Diễm Huyền.
package vn.luxe.service;

import java.sql.SQLException;
import java.util.Locale;
import vn.luxe.dao.UserDAO;
import vn.luxe.model.User;

/** Kiểm tra dữ liệu và tài khoản; không phụ thuộc HttpServletRequest. */
public class AuthService {
  private final UserDAO dao = new UserDAO();

  private String email(String value) {
    String result = value.strip().toLowerCase(Locale.ROOT);
    if (result.length() > 120 || !result.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
      throw new IllegalArgumentException("Email chưa đúng định dạng.");
    return result;
  }

  private void password(String value) {
    if (value == null || value.length() < 6 || value.length() > 72)
      throw new IllegalArgumentException("Mật khẩu cần từ 6 đến 72 ký tự.");
  }

  public User login(String email, String password) throws SQLException {
    password(password);
    User user = dao.login(email(email), password);
    if (user == null)
      throw new IllegalArgumentException(
          "Email hoặc mật khẩu chưa đúng, hoặc tài khoản đã ngừng hoạt động.");
    return user;
  }

  public void register(String email, String password, String name, String phone, String address)
      throws SQLException {
    password(password);
    if (name.isBlank() || name.length() > 100)
      throw new IllegalArgumentException("Họ tên cần từ 1 đến 100 ký tự.");
    if (!phone.matches("[+]?[0-9]{9,14}"))
      throw new IllegalArgumentException("Kiểm tra số điện thoại.");
    if (address.isBlank() || address.length() > 255)
      throw new IllegalArgumentException("Địa chỉ cần từ 1 đến 255 ký tự.");
    dao.register(email(email), password, name, phone, address);
  }
}
