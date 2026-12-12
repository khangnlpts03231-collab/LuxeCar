// Phụ trách: Nguyễn Thành Đạt.
package vn.luxe.model;

import java.math.BigDecimal;
import vn.luxe.util.InvoiceUtil;

/** Dữ liệu có tên thuộc tính rõ ràng để DAO gán và JSP hiển thị. */
public class VehicleVariant {
  private int id;
  private int vehicleId;
  private int modelYear;
  private int stockQuantity;
  private boolean active;
  private BigDecimal salePrice = BigDecimal.ZERO;
  private BigDecimal lastImportPrice = BigDecimal.ZERO;
  private String color;
  private String colorHex;
  private String imageKey;
  private String name;
  private String specification;
  private String brand;
  private String category;

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public int getVehicleId() {
    return vehicleId;
  }

  public void setVehicleId(int vehicleId) {
    this.vehicleId = vehicleId;
  }

  public int getModelYear() {
    return modelYear;
  }

  public void setModelYear(int modelYear) {
    this.modelYear = modelYear;
  }

  public int getStockQuantity() {
    return stockQuantity;
  }

  public void setStockQuantity(int stockQuantity) {
    this.stockQuantity = stockQuantity;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }

  public BigDecimal getSalePrice() {
    return salePrice;
  }

  public void setSalePrice(BigDecimal salePrice) {
    this.salePrice = salePrice;
  }

  public String getCompactSalePrice() {
    return InvoiceUtil.compactMoney(salePrice);
  }

  public BigDecimal getLastImportPrice() {
    return lastImportPrice;
  }

  public void setLastImportPrice(BigDecimal lastImportPrice) {
    this.lastImportPrice = lastImportPrice;
  }

  public String getColor() {
    return color;
  }

  public void setColor(String color) {
    this.color = color;
  }

  public String getColorHex() {
    return colorHex;
  }

  public void setColorHex(String colorHex) {
    this.colorHex = colorHex;
  }

  public String getImageKey() {
    return imageKey;
  }

  public void setImageKey(String imageKey) {
    this.imageKey = imageKey;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getSpecification() {
    return specification;
  }

  public void setSpecification(String specification) {
    this.specification = specification;
  }

  public String getBrand() {
    return brand;
  }

  public void setBrand(String brand) {
    this.brand = brand;
  }

  public String getCategory() {
    return category;
  }

  public void setCategory(String category) {
    this.category = category;
  }
}
