// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.model;

import java.math.BigDecimal;

/** Dữ liệu có tên thuộc tính rõ ràng để DAO gán và JSP hiển thị. */
public class ReportTotals {
  private int orders;
  private int delivered;
  private int cancelled;
  private int refundCount;
  private int stock;
  private BigDecimal orderValue = BigDecimal.ZERO;
  private BigDecimal averageOrder = BigDecimal.ZERO;
  private BigDecimal outstanding = BigDecimal.ZERO;
  private BigDecimal collected = BigDecimal.ZERO;
  private BigDecimal refunded = BigDecimal.ZERO;
  private BigDecimal net = BigDecimal.ZERO;

  public int getOrders() {
    return orders;
  }

  public void setOrders(int orders) {
    this.orders = orders;
  }

  public int getDelivered() {
    return delivered;
  }

  public void setDelivered(int delivered) {
    this.delivered = delivered;
  }

  public int getCancelled() {
    return cancelled;
  }

  public void setCancelled(int cancelled) {
    this.cancelled = cancelled;
  }

  public int getRefundCount() {
    return refundCount;
  }

  public void setRefundCount(int refundCount) {
    this.refundCount = refundCount;
  }

  public int getStock() {
    return stock;
  }

  public void setStock(int stock) {
    this.stock = stock;
  }

  public BigDecimal getOrderValue() {
    return orderValue;
  }

  public void setOrderValue(BigDecimal orderValue) {
    this.orderValue = orderValue;
  }

  public BigDecimal getAverageOrder() {
    return averageOrder;
  }

  public void setAverageOrder(BigDecimal averageOrder) {
    this.averageOrder = averageOrder;
  }

  public BigDecimal getOutstanding() {
    return outstanding;
  }

  public void setOutstanding(BigDecimal outstanding) {
    this.outstanding = outstanding;
  }

  public BigDecimal getCollected() {
    return collected;
  }

  public void setCollected(BigDecimal collected) {
    this.collected = collected;
  }

  public BigDecimal getRefunded() {
    return refunded;
  }

  public void setRefunded(BigDecimal refunded) {
    this.refunded = refunded;
  }

  public BigDecimal getNet() {
    return net;
  }

  public void setNet(BigDecimal net) {
    this.net = net;
  }

  public String getOrderValueShort() {
    return vn.luxe.util.InvoiceUtil.compactMoney(orderValue);
  }

  public String getAverageOrderShort() {
    return vn.luxe.util.InvoiceUtil.compactMoney(averageOrder);
  }

  public String getOutstandingShort() {
    return vn.luxe.util.InvoiceUtil.compactMoney(outstanding);
  }

  public String getCollectedShort() {
    return vn.luxe.util.InvoiceUtil.compactMoney(collected);
  }

  public String getRefundedShort() {
    return vn.luxe.util.InvoiceUtil.compactMoney(refunded);
  }

  public String getNetShort() {
    return vn.luxe.util.InvoiceUtil.compactMoney(net);
  }
}
