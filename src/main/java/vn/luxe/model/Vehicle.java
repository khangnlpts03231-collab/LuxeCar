// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.model;

import java.math.BigDecimal;
import vn.luxe.util.InvoiceUtil;

/** Đối tượng dữ liệu cho form quản lý, cùng cách tổ chức entity của PolyCoffee. */
public class Vehicle {
  private int id;
  private int brandId;
  private int categoryId;
  private String name = "";
  private String specification = "";
  private String headline = "";
  private String story = "";
  private String technicalSpecs = "";
  private String equipment = "";
  private String cabinPhoto = "";
  private String detailPhoto = "";
  private String sourceUrl = "";
  private boolean active = true;
  private String brandName = "";
  private String categoryName = "";
  private String imageKey = "";
  private int stockQuantity;

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public int getBrandId() {
    return brandId;
  }

  public void setBrandId(int brandId) {
    this.brandId = brandId;
  }

  public int getCategoryId() {
    return categoryId;
  }

  public void setCategoryId(int categoryId) {
    this.categoryId = categoryId;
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

  public String getHeadline() {
    return headline;
  }

  public void setHeadline(String headline) {
    this.headline = headline;
  }

  public String getStory() {
    return story;
  }

  public void setStory(String story) {
    this.story = story;
  }

  public String getTechnicalSpecs() {
    return technicalSpecs;
  }

  public void setTechnicalSpecs(String technicalSpecs) {
    this.technicalSpecs = technicalSpecs;
  }

  public String getEquipment() {
    return equipment;
  }

  public void setEquipment(String equipment) {
    this.equipment = equipment;
  }

  public String getCabinPhoto() {
    return cabinPhoto;
  }

  public void setCabinPhoto(String cabinPhoto) {
    this.cabinPhoto = cabinPhoto;
  }

  public String getDetailPhoto() {
    return detailPhoto;
  }

  public void setDetailPhoto(String detailPhoto) {
    this.detailPhoto = detailPhoto;
  }

  public String getSourceUrl() {
    return sourceUrl;
  }

  public void setSourceUrl(String sourceUrl) {
    this.sourceUrl = sourceUrl;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }

  public String getBrandName() {
    return brandName;
  }

  public void setBrandName(String brandName) {
    this.brandName = brandName;
  }

  public String getCategoryName() {
    return categoryName;
  }

  public void setCategoryName(String categoryName) {
    this.categoryName = categoryName;
  }

  public String getImageKey() {
    return imageKey;
  }

  public void setImageKey(String imageKey) {
    this.imageKey = imageKey;
  }

  public int getStockQuantity() {
    return stockQuantity;
  }

  public void setStockQuantity(int stockQuantity) {
    this.stockQuantity = stockQuantity;
  }

  private String brand;

  public String getBrand() {
    return brand;
  }

  public void setBrand(String brand) {
    this.brand = brand;
  }

  private String category;

  public String getCategory() {
    return category;
  }

  public void setCategory(String category) {
    this.category = category;
  }

  private String color;

  public String getColor() {
    return color;
  }

  public void setColor(String color) {
    this.color = color;
  }

  private int variantId;

  public int getVariantId() {
    return variantId;
  }

  public void setVariantId(int variantId) {
    this.variantId = variantId;
  }

  private BigDecimal salePrice;

  public BigDecimal getSalePrice() {
    return salePrice;
  }

  public void setSalePrice(BigDecimal salePrice) {
    this.salePrice = salePrice;
  }

  public String getCompactSalePrice() {
    return InvoiceUtil.compactMoney(salePrice);
  }
}
