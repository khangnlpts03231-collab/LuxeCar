// Phụ trách: Hoàng Gia Khiêm.
package vn.luxe.model;

/** Dữ liệu có tên thuộc tính rõ ràng để DAO gán và JSP hiển thị. */
public class GoogleProfile {
  private String sub;
  private String email;
  private String name;
  private boolean authoritative;

  public String getSub() {
    return sub;
  }

  public void setSub(String sub) {
    this.sub = sub;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public boolean isAuthoritative() {
    return authoritative;
  }

  public void setAuthoritative(boolean authoritative) {
    this.authoritative = authoritative;
  }
}
