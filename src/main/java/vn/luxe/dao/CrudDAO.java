// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.dao;

import java.sql.SQLException;
import java.util.List;

/** Các thao tác cơ bản của một danh mục có thể thêm, xem, sửa và xóa. */
public interface CrudDAO<T, ID> {
  List<T> findAll() throws SQLException;

  T findById(ID id) throws SQLException;

  int create(T entity) throws SQLException;

  int update(T entity) throws SQLException;

  int delete(ID id) throws SQLException;
}
