// Phụ trách: Trần Ngọc Diễm Huyền.
package vn.luxe.model;

/** Đối tượng dữ liệu cho form quản lý, cùng cách tổ chức entity của PolyCoffee. */
public class Staff {
  private String role = "employee";

  public String getRole() {
    return role;
  }

  public void setRole(String role) {
    this.role = role;
  }

  private int id;
  private String email = "";
  private String password = "";
  private String fullName = "";
  private String phone = "";
  private boolean active = true;
  private String avatar;
  private String bio = "";

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public String getFullName() {
    return fullName;
  }

  public void setFullName(String fullName) {
    this.fullName = fullName;
  }

  public String getPhone() {
    return phone;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }

  public String getAvatar() {
    return avatar;
  }

  public void setAvatar(String avatar) {
    this.avatar = avatar;
  }

  public String getBio() {
    return bio;
  }

  public void setBio(String bio) {
    this.bio = bio;
  }
}
