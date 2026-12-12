// Phụ trách: Nguyễn Lâm Phú Khang.
package vn.luxe.servlet;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

public abstract class WebServletBase extends HttpServlet {
  protected void view(HttpServletRequest r, HttpServletResponse s, String page)
      throws ServletException, IOException {
    r.getRequestDispatcher("/WEB-INF/views/" + page + ".jsp").forward(r, s);
  }

  protected void go(HttpServletRequest r, HttpServletResponse s, String path) throws IOException {
    s.sendRedirect(r.getContextPath() + path);
  }

  protected void problem(HttpServletRequest r, HttpServletResponse s, Exception e)
      throws ServletException, IOException {
    if (e instanceof SQLException) {
      SQLException sql = (SQLException) e;
      log("Lỗi cơ sở dữ liệu", e);
      String message;
      switch (sql.getErrorCode()) {
        case 2601:
        case 2627:
          message = "Thông tin bị trùng. Kiểm tra tên, email hoặc CCCD đã nhập.";
          break;
        case 547:
          message =
              "Bản ghi đang được sử dụng hoặc dữ liệu chưa hợp lệ. Hãy kiểm tra liên kết và dữ"
                  + " liệu.";
          break;
        case 1205:
          message = "Có thao tác đồng thời. Vui lòng gửi lại sau khi tải lại trang.";
          break;
        default:
          message = "Chưa hoàn tất thao tác dữ liệu. Hãy kiểm tra kết nối SQL Server.";
          break;
      }
      s.setStatus(sql.getSQLState() != null && sql.getSQLState().startsWith("08") ? 503 : 409);
      r.setAttribute("message", message);
    } else {
      s.setStatus(400);
      r.setAttribute("message", e.getMessage());
    }
    view(r, s, "message");
  }
}
