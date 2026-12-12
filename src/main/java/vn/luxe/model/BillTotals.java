// Phụ trách: Nguyễn Lâm Phú Khang.
package vn.luxe.model;

import java.math.BigDecimal;

/** Dữ liệu có tên thuộc tính rõ ràng để DAO gán và JSP hiển thị. */
public class BillTotals {
  private int total;
  private int notified;
  private BigDecimal collected = BigDecimal.ZERO;
  private BigDecimal balance = BigDecimal.ZERO;

  public int getTotal() {
    return total;
  }

  public void setTotal(int total) {
    this.total = total;
  }

  public int getNotified() {
    return notified;
  }

  public void setNotified(int notified) {
    this.notified = notified;
  }

  public BigDecimal getCollected() {
    return collected;
  }

  public void setCollected(BigDecimal collected) {
    this.collected = collected;
  }

  public BigDecimal getBalance() {
    return balance;
  }

  public void setBalance(BigDecimal balance) {
    this.balance = balance;
  }
}
