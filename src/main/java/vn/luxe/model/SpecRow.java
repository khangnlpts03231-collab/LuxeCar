// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.model;

/** Dữ liệu có tên thuộc tính rõ ràng để DAO gán và JSP hiển thị. */
public class SpecRow {
  private String label;
  private String value;

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public String getValue() {
    return value;
  }

  public void setValue(String value) {
    this.value = value;
  }

  public SpecRow() {}

  public SpecRow(String label, String value) {
    this.label = label;
    this.value = value;
  }
}
