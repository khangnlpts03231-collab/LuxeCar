// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.dao;

import java.sql.*;
import java.util.*;
import vn.luxe.model.Category;
import vn.luxe.util.JdbcUtil;

public class CategoryDAO implements CrudDAO<Category, Integer> {
  private Category map(ResultSet rs) throws SQLException {
    return new Category(
        rs.getInt("id"),
        rs.getString("name"),
        rs.getString("description"),
        rs.getInt("display_order"),
        rs.getBoolean("active"));
  }

  @Override
  public List<Category> findAll() throws SQLException {
    List<Category> result = new ArrayList<>();
    try (Connection c = JdbcUtil.open();
        PreparedStatement s =
            c.prepareStatement("SELECT * FROM categories ORDER BY display_order,id");
        ResultSet rs = s.executeQuery()) {
      while (rs.next()) result.add(map(rs));
    }
    return result;
  }

  @Override
  public Category findById(Integer id) throws SQLException {
    try (Connection c = JdbcUtil.open();
        PreparedStatement s = c.prepareStatement("SELECT * FROM categories WHERE id=?")) {
      s.setInt(1, id);
      try (ResultSet rs = s.executeQuery()) {
        return rs.next() ? map(rs) : null;
      }
    }
  }

  @Override
  public int create(Category c) throws SQLException {
    return JdbcUtil.write(
        "INSERT INTO categories(name,description,display_order,active) VALUES(?,?,?,?)",
        c.getName(),
        c.getDescription(),
        c.getDisplayOrder(),
        c.getActive());
  }

  @Override
  public int update(Category c) throws SQLException {
    return JdbcUtil.write(
        "UPDATE categories SET name=?,description=?,display_order=?,active=? WHERE id=?",
        c.getName(),
        c.getDescription(),
        c.getDisplayOrder(),
        c.getActive(),
        c.getId());
  }

  @Override
  public int delete(Integer id) throws SQLException {
    return JdbcUtil.write("DELETE FROM categories WHERE id=?", id);
  }

  public boolean hasVehicles(int id) throws SQLException {
    return JdbcUtil.exists("SELECT id FROM vehicles WHERE category_id=?", id);
  }

  public int hide(int id) throws SQLException {
    return JdbcUtil.write("UPDATE categories SET active=0 WHERE id=?", id);
  }

  public boolean nameExists(String name, int exceptId) throws SQLException {
    return JdbcUtil.exists("SELECT id FROM categories WHERE name=? AND id<>?", name, exceptId);
  }
}
