// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.util;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Kiểm tra đầu vào tra cứu; SQL vẫn truyền giá trị bằng PreparedStatement. */
public final class SearchUtil {
  public static String term(HttpServletRequest r) {
    String q = ParamUtil.text(r, "q");
    if (q.length() > 100) throw new IllegalArgumentException("Từ khóa tối đa 100 ký tự.");
    return q;
  }

  public static String like(String q) {
    return "%" + q.replace("[", "[[]").replace("%", "[%]").replace("_", "[_]") + "%";
  }

  public static LocalDate date(HttpServletRequest r, String name) {
    String value = ParamUtil.text(r, name);
    if (value.isEmpty()) return null;
    try {
      return LocalDate.parse(value);
    } catch (DateTimeParseException e) {
      throw new IllegalArgumentException("Ngày không hợp lệ. Chọn lại ngày trên biểu mẫu.");
    }
  }

  public static void range(LocalDate from, LocalDate to) {
    if (from != null && to != null && from.isAfter(to))
      throw new IllegalArgumentException("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
  }
}
