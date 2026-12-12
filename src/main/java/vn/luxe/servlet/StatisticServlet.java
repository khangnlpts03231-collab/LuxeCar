// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import vn.luxe.dao.ReportDAO;
import vn.luxe.dao.StatisticDAO;
import vn.luxe.model.Revenue;
import vn.luxe.util.SearchUtil;

@WebServlet("/manager/reports")
public class StatisticServlet extends WebServletBase {
  private final StatisticDAO statisticDAO = new StatisticDAO();
  private final ReportDAO reportDAO = new ReportDAO();

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    try {
      showStatistics(request, response);
    } catch (SQLException | IllegalArgumentException e) {
      problem(request, response, e);
    }
  }

  private void showStatistics(HttpServletRequest request, HttpServletResponse response)
      throws SQLException, ServletException, IOException {
    LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
    LocalDate from = SearchUtil.date(request, "from");
    LocalDate to = SearchUtil.date(request, "to");
    if (from == null) from = today.withDayOfYear(1);
    if (to == null) to = today;
    SearchUtil.range(from, to);
    if (from.getYear() < 1900 || to.getYear() > 9998)
      throw new IllegalArgumentException("Chọn ngày từ năm 1900 đến năm 9998.");
    if (ChronoUnit.MONTHS.between(from.withDayOfMonth(1), to.withDayOfMonth(1)) > 23)
      throw new IllegalArgumentException("Chọn khoảng thống kê tối đa 24 tháng.");

    Date fromDate = Date.valueOf(from);
    Date toDate = Date.valueOf(to);
    List<Revenue> revenues = statisticDAO.getRevenueByDay(fromDate, toDate);
    BigDecimal totalRevenue = BigDecimal.ZERO;
    int totalBills = 0;
    for (Revenue revenue : revenues) {
      totalRevenue = totalRevenue.add(revenue.getTotalRevenue());
      totalBills += revenue.getTotalBills();
    }
    request.setAttribute("revenues", revenues);
    request.setAttribute("totalRevenue", totalRevenue);
    request.setAttribute("totalRevenueShort", vn.luxe.util.InvoiceUtil.compactMoney(totalRevenue));
    request.setAttribute("completedBills", totalBills);
    request.setAttribute("bestSellingVehicles", statisticDAO.getTop5BestSellingVehicles(fromDate, toDate));
    request.setAttribute("reportToday", today.toString());
    request.setAttribute("reportFrom", from.toString());
    request.setAttribute("reportTo", to.toString());
    // Giữ phần dòng tiền cọc / tất toán riêng, không dùng thay doanh thu Lab 6.
    request.setAttribute("totals", reportDAO.totals(from, to));
    request.setAttribute("monthly", reportDAO.monthly(from, to));
    request.setAttribute("statuses", reportDAO.statuses(from, to));
    request.setAttribute("channels", reportDAO.channels(from, to));
    request.setAttribute("workloads", reportDAO.staff(from, to));
    view(request, response, "reports");
  }
}
