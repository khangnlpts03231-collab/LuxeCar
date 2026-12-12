// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.model;

import java.math.BigDecimal;

/** Dữ liệu có tên thuộc tính rõ ràng để DAO gán và JSP hiển thị. */
public class ReportRow {
  private int id;
  private int orders;
  private int delivered;
  private int value;
  private BigDecimal collected = BigDecimal.ZERO;
  private BigDecimal refunded = BigDecimal.ZERO;
  private BigDecimal orderValue = BigDecimal.ZERO;
  private BigDecimal amount = BigDecimal.ZERO;
  private String label;
  private String name;
  private String brand;
  private String fullName;
  private String channel;

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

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

  public int getValue() {
    return value;
  }

  public void setValue(int value) {
    this.value = value;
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

  public BigDecimal getOrderValue() {
    return orderValue;
  }

  public void setOrderValue(BigDecimal orderValue) {
    this.orderValue = orderValue;
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public void setAmount(BigDecimal amount) {
    this.amount = amount;
  }

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getBrand() {
    return brand;
  }

  public void setBrand(String brand) {
    this.brand = brand;
  }

  public String getFullName() {
    return fullName;
  }

  public void setFullName(String fullName) {
    this.fullName = fullName;
  }

  public String getChannel() {
    return channel;
  }

  public void setChannel(String channel) {
    this.channel = channel;
  }
}
