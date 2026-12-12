// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.model;

/** Đối tượng dữ liệu cho form quản lý, cùng cách tổ chức entity của PolyCoffee. */
public class Brand {
  private int id;
  private String name = "";
  private String country = "";
  private String description = "";
  private boolean active = true;

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getCountry() {
    return country;
  }

  public void setCountry(String country) {
    this.country = country;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }
}
