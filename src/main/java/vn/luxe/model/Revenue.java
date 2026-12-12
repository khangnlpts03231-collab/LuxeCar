// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.model;

import java.math.BigDecimal;
import java.sql.Date;

/** Một dòng doanh thu theo ngày, giống Revenue Entity trong slide 6. */
public class Revenue {
  private Date revenueDate;
  private int totalBills;
  private BigDecimal totalRevenue;

  public Date getRevenueDate() { return revenueDate; }
  public void setRevenueDate(Date revenueDate) { this.revenueDate = revenueDate; }
  public int getTotalBills() { return totalBills; }
  public void setTotalBills(int totalBills) { this.totalBills = totalBills; }
  public BigDecimal getTotalRevenue() { return totalRevenue; }
  public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
}
