// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.model;

import java.math.BigDecimal;

/** Một dòng kết quả thống kê top 5 xe, tương ứng BestSellingDrink trong slide 6. */
public class BestSellingVehicle {
  private int vehicleId;
  private String vehicleName;
  private String brandName;
  private int totalQuantitySold;
  private BigDecimal totalRevenue;

  public int getVehicleId() { return vehicleId; }
  public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
  public String getVehicleName() { return vehicleName; }
  public void setVehicleName(String vehicleName) { this.vehicleName = vehicleName; }
  public String getBrandName() { return brandName; }
  public void setBrandName(String brandName) { this.brandName = brandName; }
  public int getTotalQuantitySold() { return totalQuantitySold; }
  public void setTotalQuantitySold(int totalQuantitySold) { this.totalQuantitySold = totalQuantitySold; }
  public BigDecimal getTotalRevenue() { return totalRevenue; }
  public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
}
