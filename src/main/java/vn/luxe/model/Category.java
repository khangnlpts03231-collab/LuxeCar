// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.model;

public class Category {
  private final int id;
  private final String name;
  private final String description;
  private final int displayOrder;
  private final boolean active;

  public Category(int id, String name, String description, int displayOrder, boolean active) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.displayOrder = displayOrder;
    this.active = active;
  }

  public int getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public int getDisplayOrder() {
    return displayOrder;
  }

  public boolean getActive() {
    return active;
  }
}
