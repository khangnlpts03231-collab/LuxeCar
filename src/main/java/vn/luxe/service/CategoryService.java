// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.service;

import java.sql.SQLException;
import java.util.List;
import vn.luxe.dao.CategoryDAO;
import vn.luxe.model.Category;

/** Quy tắc danh mục nằm ở Service; DAO chỉ đọc/ghi SQL. */
public class CategoryService {
  private final CategoryDAO dao = new CategoryDAO();

  public List<Category> findAll() throws SQLException {
    return dao.findAll();
  }

  public Category findById(int id) throws SQLException {
    Category item = dao.findById(id);
    if (item == null) throw new IllegalArgumentException("Danh mục không tồn tại.");
    return item;
  }

  public void save(Category item) throws SQLException {
    String name = item.getName().strip();
    String description = item.getDescription().strip();
    if (name.isBlank() || name.length() > 100)
      throw new IllegalArgumentException("Tên danh mục cần từ 1 đến 100 ký tự.");
    if (description.length() > 255) throw new IllegalArgumentException("Mô tả tối đa 255 ký tự.");
    if (item.getDisplayOrder() < 0 || item.getDisplayOrder() > 9999)
      throw new IllegalArgumentException("Thứ tự hiển thị từ 0 đến 9999.");
    if (dao.nameExists(name, item.getId()))
      throw new IllegalArgumentException("Tên danh mục đã được sử dụng.");
    Category clean =
        new Category(item.getId(), name, description, item.getDisplayOrder(), item.getActive());
    int changed = clean.getId() == 0 ? dao.create(clean) : dao.update(clean);
    if (changed != 1) throw new IllegalArgumentException("Danh mục không tồn tại.");
  }

  public void delete(int id) throws SQLException {
    findById(id);
    // Có xe thì ẩn để giữ liên kết dữ liệu và hóa đơn cũ.
    int changed = dao.hasVehicles(id) ? dao.hide(id) : dao.delete(id);
    if (changed != 1) throw new IllegalArgumentException("Danh mục không tồn tại.");
  }
}
