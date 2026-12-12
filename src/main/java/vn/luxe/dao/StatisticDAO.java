// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import vn.luxe.model.BestSellingVehicle;
import vn.luxe.model.Revenue;
import vn.luxe.util.JdbcUtil;

/** Lab 6: gọi Stored Procedure, đọc ResultSet và gán từng cột vào Entity. */
public class StatisticDAO {
  public List<BestSellingVehicle> getTop5BestSellingVehicles(Date fromDate, Date toDate)
      throws SQLException {
    List<BestSellingVehicle> result = new ArrayList<>();
    String sql = "{CALL dbo.sp_top_5_best_selling_vehicles(?, ?)}";
    try (Connection connection = JdbcUtil.open();
        CallableStatement statement = connection.prepareCall(sql)) {
      statement.setDate(1, fromDate);
      statement.setDate(2, toDate);
      try (ResultSet rs = statement.executeQuery()) {
        while (rs.next()) {
          BestSellingVehicle vehicle = new BestSellingVehicle();
          vehicle.setVehicleId(rs.getInt("vehicle_id"));
          vehicle.setVehicleName(rs.getString("vehicle_name"));
          vehicle.setBrandName(rs.getString("brand_name"));
          vehicle.setTotalQuantitySold(rs.getInt("total_quantity_sold"));
          vehicle.setTotalRevenue(rs.getBigDecimal("total_revenue"));
          result.add(vehicle);
        }
      }
    }
    return result;
  }

  public List<Revenue> getRevenueByDay(Date fromDate, Date toDate) throws SQLException {
    List<Revenue> result = new ArrayList<>();
    String sql = "{CALL dbo.sp_revenue_by_day(?, ?)}";
    try (Connection connection = JdbcUtil.open();
        CallableStatement statement = connection.prepareCall(sql)) {
      statement.setDate(1, fromDate);
      statement.setDate(2, toDate);
      try (ResultSet rs = statement.executeQuery()) {
        while (rs.next()) {
          Revenue revenue = new Revenue();
          revenue.setRevenueDate(rs.getDate("revenue_date"));
          revenue.setTotalBills(rs.getInt("total_bills"));
          revenue.setTotalRevenue(rs.getBigDecimal("total_revenue"));
          result.add(revenue);
        }
      }
    }
    return result;
  }
}
