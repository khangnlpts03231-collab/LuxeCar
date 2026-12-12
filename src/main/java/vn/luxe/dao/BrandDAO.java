// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.dao;

import java.sql.*;
import java.util.*;
import vn.luxe.model.Brand;
import vn.luxe.util.JdbcUtil;

public class BrandDAO implements CrudDAO<Brand, Integer> {
  private Brand map(ResultSet rs) throws SQLException {
    Brand brand = new Brand();
    brand.setId(rs.getInt("id"));
    brand.setName(rs.getString("name"));
    brand.setCountry(rs.getString("country"));
    brand.setDescription(rs.getString("description"));
    brand.setActive(rs.getBoolean("active"));
    return brand;
  }

  private List<Brand> findBySql(String sql, Object... values) throws SQLException {
    List<Brand> list = new ArrayList<>();
    try (Connection c = JdbcUtil.open();
        PreparedStatement stmt = JdbcUtil.prepare(c, sql, values);
        ResultSet rs = stmt.executeQuery()) {
      while (rs.next()) list.add(map(rs));
    }
    return list;
  }

  public List<Brand> findAll() throws SQLException {
    return findBySql("SELECT * FROM brands ORDER BY name");
  }

  public Brand findById(Integer id) throws SQLException {
    List<Brand> list = findBySql("SELECT * FROM brands WHERE id=?", id);
    if (list.isEmpty()) throw new IllegalArgumentException("Không tìm thấy hãng xe.");
    return list.get(0);
  }

  public int create(Brand b) throws SQLException {
    return JdbcUtil.write(
        "INSERT INTO brands(name,country,description,active) VALUES(?,?,?,?)",
        b.getName(),
        b.getCountry(),
        b.getDescription(),
        b.isActive());
  }

  public int update(Brand b) throws SQLException {
    return JdbcUtil.write(
        "UPDATE brands SET name=?,country=?,description=?,active=? WHERE id=?",
        b.getName(),
        b.getCountry(),
        b.getDescription(),
        b.isActive(),
        b.getId());
  }

  public int delete(Integer id) throws SQLException {
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        boolean used = JdbcUtil.exists(c, "SELECT id FROM vehicles WHERE brand_id=?", id);
        int transactionResult =
            JdbcUtil.write(
                c,
                used ? "UPDATE brands SET active=0 WHERE id=?" : "DELETE FROM brands WHERE id=?",
                id);
        c.commit();
        return transactionResult;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }
}
