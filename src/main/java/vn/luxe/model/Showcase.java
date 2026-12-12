// Phụ trách: Hoàng Gia Khiêm.
package vn.luxe.model;

import java.util.List;

/** Dữ liệu có tên thuộc tính rõ ràng để DAO gán và JSP hiển thị. */
public class Showcase {
  private Category category;
  private List<Vehicle> vehicles;

  public Category getCategory() {
    return category;
  }

  public void setCategory(Category category) {
    this.category = category;
  }

  public List<Vehicle> getVehicles() {
    return vehicles;
  }

  public void setVehicles(List<Vehicle> vehicles) {
    this.vehicles = vehicles;
  }

  public Showcase(Category category, List<Vehicle> vehicles) {
    this.category = category;
    this.vehicles = vehicles;
  }
}
