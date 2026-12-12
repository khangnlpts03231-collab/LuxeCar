// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.util;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Locale;

public final class ParamUtil {
  public static String text(HttpServletRequest r, String key) {
    String value = r.getParameter(key);
    return value == null ? "" : value.strip();
  }

  public static String field(HttpServletRequest r, String key, String label, int max) {
    String value = text(r, key);
    if (value.isBlank() || value.length() > max)
      throw new IllegalArgumentException("Kiểm tra " + label + " (1–" + max + " ký tự).");
    return value;
  }

  public static String email(HttpServletRequest r) {
    String value = field(r, "email", "email", 120).toLowerCase(Locale.ROOT);
    if (!value.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
      throw new IllegalArgumentException("Email chưa đúng định dạng.");
    return value;
  }

  public static String password(HttpServletRequest r) {
    String value = r.getParameter("password");
    if (value == null || value.length() < 6 || value.length() > 72)
      throw new IllegalArgumentException("Mật khẩu cần từ 6 đến 72 ký tự.");
    return value;
  }

  public static String phone(HttpServletRequest r) {
    String p = text(r, "phone");
    if (!p.matches("[+]?[0-9]{9,14}"))
      throw new IllegalArgumentException("Kiểm tra số điện thoại.");
    return p;
  }

  public static int integer(HttpServletRequest r, String key, int min, int max) {
    try {
      int n = Integer.parseInt(text(r, key));
      if (n >= min && n <= max) return n;
    } catch (NumberFormatException ignored) {
    }
    throw new IllegalArgumentException("Giá trị không hợp lệ ở ô " + key + ".");
  }

  public static int id(HttpServletRequest r, String key) {
    return integer(r, key, 1, Integer.MAX_VALUE);
  }

  public static BigDecimal money(HttpServletRequest r, String key) {
    String amount = text(r, key);
    if (!amount.matches("[0-9]{1,15}"))
      throw new IllegalArgumentException("Nhập số tiền bằng đồng, tối đa 15 chữ số.");
    return new BigDecimal(amount);
  }
}
