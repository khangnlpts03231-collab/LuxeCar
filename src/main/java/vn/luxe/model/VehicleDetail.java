// Phụ trách: Hoàng Gia Khiêm.
package vn.luxe.model;

import java.util.List;

/** Dữ liệu có tên thuộc tính rõ ràng để DAO gán và JSP hiển thị. */
public class VehicleDetail {
  private Vehicle car;
  private List<VehicleVariant> colors;
  private List<Vehicle> catalog;
  private List<SpecRow> technical;
  private List<SpecRow> equipment;
  private boolean motorcycle;

  public Vehicle getCar() {
    return car;
  }

  public void setCar(Vehicle car) {
    this.car = car;
  }

  public List<VehicleVariant> getColors() {
    return colors;
  }

  public void setColors(List<VehicleVariant> colors) {
    this.colors = colors;
  }

  public List<Vehicle> getCatalog() {
    return catalog;
  }

  public void setCatalog(List<Vehicle> catalog) {
    this.catalog = catalog;
  }

  public List<SpecRow> getTechnical() {
    return technical;
  }

  public void setTechnical(List<SpecRow> technical) {
    this.technical = technical;
  }

  public List<SpecRow> getEquipment() {
    return equipment;
  }

  public void setEquipment(List<SpecRow> equipment) {
    this.equipment = equipment;
  }

  public boolean isMotorcycle() {
    return motorcycle;
  }

  public void setMotorcycle(boolean motorcycle) {
    this.motorcycle = motorcycle;
  }
}
