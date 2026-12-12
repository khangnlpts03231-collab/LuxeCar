// Phụ trách: Nguyễn Thành Đạt.
package vn.luxe.model;

public class User {
  private final int id;
  private final String email;
  private final String fullName;
  private final String role;
  private final String avatar;

  public User(int id, String email, String fullName, String role) {
    this(id, email, fullName, role, null);
  }

  public User(int id, String email, String fullName, String role, String avatar) {
    this.id = id;
    this.email = email;
    this.fullName = fullName;
    this.role = role;
    this.avatar = avatar;
  }

  public int getId() {
    return id;
  }

  public String getEmail() {
    return email;
  }

  public String getFullName() {
    return fullName;
  }

  public String getRole() {
    return role;
  }

  public String getAvatar() {
    return avatar;
  }
}
