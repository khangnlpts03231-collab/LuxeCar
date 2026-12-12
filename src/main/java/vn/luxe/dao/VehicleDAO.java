// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import vn.luxe.model.*;
import vn.luxe.util.JdbcUtil;

public class VehicleDAO implements CrudDAO<Vehicle, Integer> {
  private static final String MODELS =
      """
SELECT v.*,b.name AS brand,c.name AS category
FROM vehicles v JOIN brands b ON b.id=v.brand_id JOIN categories c ON c.id=v.category_id
""";

  /** Giá từ = giá thấp nhất trong các màu đang bán; ảnh và link dùng đúng màu đó. */
  public List<Vehicle> catalog(String search, int category, int brand) throws SQLException {
    String sql =
        "SELECT v.*,b.name AS brand,c.name AS category,x.id AS variant_id,"
            + "x.color,x.image_key,x.sale_price FROM vehicles v "
            + "JOIN brands b ON b.id=v.brand_id JOIN categories c ON c.id=v.category_id "
            + "JOIN vehicle_variants x ON x.vehicle_id=v.id "
            + "WHERE v.active=1 AND b.active=1 AND c.active=1 AND x.active=1 "
            + "AND (v.name LIKE ? OR b.name LIKE ?) AND (?=0 OR c.id=?) AND (?=0 OR b.id=?) "
            + "ORDER BY c.display_order,v.id,x.sale_price,x.id";
    String term = "%" + search + "%";
    List<Vehicle> result = new ArrayList<>();
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement =
            JdbcUtil.prepare(connection, sql, term, term, category, category, brand, brand);
        ResultSet rs = statement.executeQuery()) {
      int previousId = -1;
      while (rs.next()) {
        int id = rs.getInt("id");
        // Các màu của cùng mẫu đã xếp theo giá tăng dần. Lấy dòng đầu tiên của mỗi mẫu.
        if (id == previousId) continue;
        previousId = id;
        Vehicle vehicle = map(rs);
        vehicle.setVariantId(rs.getInt("variant_id"));
        vehicle.setImageKey(rs.getString("image_key"));
        vehicle.setSalePrice(rs.getBigDecimal("sale_price"));
        vehicle.setColor(rs.getString("color"));
        result.add(vehicle);
      }
    }
    return result;
  }

  private VehicleVariant mapVariant(ResultSet rs) throws SQLException {
    VehicleVariant variant = new VehicleVariant();
    variant.setId(rs.getInt("id"));
    variant.setVehicleId(rs.getInt("vehicle_id"));
    variant.setColor(rs.getString("color"));
    variant.setColorHex(rs.getString("color_hex"));
    variant.setModelYear(rs.getInt("model_year"));
    variant.setSalePrice(rs.getBigDecimal("sale_price"));
    variant.setStockQuantity(rs.getInt("stock_quantity"));
    variant.setImageKey(rs.getString("image_key"));
    variant.setLastImportPrice(rs.getBigDecimal("last_import_price"));
    variant.setActive(rs.getBoolean("active"));
    return variant;
  }

  public VehicleVariant checkoutVariant(int id) throws SQLException {
    String sql =
        "SELECT x.*,v.name,v.specification,br.name AS brand,cat.name AS category "
            + "FROM vehicle_variants x JOIN vehicles v ON v.id=x.vehicle_id "
            + "JOIN brands br ON br.id=v.brand_id JOIN categories cat ON cat.id=v.category_id "
            + "WHERE x.id=? AND v.active=1 AND x.active=1 AND br.active=1 AND cat.active=1";
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement = JdbcUtil.prepare(connection, sql, id);
        ResultSet rs = statement.executeQuery()) {
      if (!rs.next()) throw new IllegalArgumentException("Phiên bản không còn trưng bày.");
      VehicleVariant variant = mapVariant(rs);
      variant.setName(rs.getString("name"));
      variant.setSpecification(rs.getString("specification"));
      variant.setBrand(rs.getString("brand"));
      variant.setCategory(rs.getString("category"));
      return variant;
    }
  }

  public List<Brand> brands() throws SQLException {
    List<Brand> result = new ArrayList<>();
    for (Brand brand : new BrandDAO().findAll()) {
      if (brand.isActive()) result.add(brand);
    }
    return result;
  }

  public Vehicle model(int id, boolean publicOnly) throws SQLException {
    String sql = MODELS + " WHERE v.id=?";
    if (publicOnly) sql += " AND v.active=1 AND b.active=1 AND c.active=1";
    List<Vehicle> result = findBySql(sql, id);
    if (result.isEmpty()) return null;
    return result.get(0);
  }

  public List<VehicleVariant> variants(int id, boolean publicOnly) throws SQLException {
    String sql = "SELECT * FROM vehicle_variants WHERE vehicle_id=?";
    if (publicOnly) sql += " AND active=1";
    sql += " ORDER BY sale_price,id";
    List<VehicleVariant> result = new ArrayList<>();
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement = JdbcUtil.prepare(connection, sql, id);
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) result.add(mapVariant(rs));
    }
    return result;
  }

  // Cùng mẫu CrudDAO trong PolyCoffee: entity -> SQL -> ResultSet -> entity.
  private Vehicle map(ResultSet rs) throws SQLException {
    Vehicle v = new Vehicle();
    v.setId(rs.getInt("id"));
    v.setBrandId(rs.getInt("brand_id"));
    v.setCategoryId(rs.getInt("category_id"));
    v.setName(rs.getString("name"));
    v.setSpecification(rs.getString("specification"));
    v.setHeadline(rs.getString("headline"));
    v.setStory(rs.getString("story"));
    v.setTechnicalSpecs(rs.getString("technical_specs"));
    v.setEquipment(rs.getString("equipment"));
    v.setCabinPhoto(rs.getString("cabin_photo"));
    v.setDetailPhoto(rs.getString("detail_photo"));
    v.setSourceUrl(rs.getString("source_url"));
    v.setActive(rs.getBoolean("active"));
    v.setBrandName(rs.getString("brand"));
    v.setCategoryName(rs.getString("category"));
    v.setBrand(rs.getString("brand"));
    v.setCategory(rs.getString("category"));
    return v;
  }

  public List<Vehicle> findBySql(String sql, Object... values) throws SQLException {
    List<Vehicle> list = new ArrayList<>();
    try (Connection c = JdbcUtil.open();
        PreparedStatement stmt = JdbcUtil.prepare(c, sql, values);
        ResultSet rs = stmt.executeQuery()) {
      while (rs.next()) list.add(map(rs));
    }
    return list;
  }

  @Override
  public List<Vehicle> findAll() throws SQLException {
    return findBySql(MODELS + " ORDER BY v.id DESC");
  }

  @Override
  public Vehicle findById(Integer id) throws SQLException {
    List<Vehicle> list = findBySql(MODELS + " WHERE v.id=?", id);
    return list.isEmpty() ? null : list.get(0);
  }

  private static final String FILTER =
      """
      WHERE (v.name LIKE ? OR b.name LIKE ?)
        AND (?=0 OR v.category_id=?) AND (?=0 OR v.brand_id=?)
        AND (?=-1 OR v.active=?)
      """;

  public int count(String keyword, int category, int brand, int status) throws SQLException {
    String term = "%" + keyword + "%";
    String sql =
        "SELECT COUNT(*) FROM vehicles v JOIN brands b ON b.id=v.brand_id "
            + "JOIN categories c ON c.id=v.category_id "
            + FILTER;
    return JdbcUtil.count(sql, term, term, category, category, brand, brand, status, status);
  }

  public List<Vehicle> search(
      String keyword, int category, int brand, int status, int offset, int size)
      throws SQLException {
    String term = "%" + keyword + "%";
    String sql =
        """
SELECT v.*,b.name AS brand,c.name AS category,
  (SELECT TOP 1 image_key FROM vehicle_variants x WHERE x.vehicle_id=v.id ORDER BY active DESC,id) AS image_key,
  (SELECT SUM(stock_quantity) FROM vehicle_variants x WHERE x.vehicle_id=v.id) AS stock_total
FROM vehicles v JOIN brands b ON b.id=v.brand_id JOIN categories c ON c.id=v.category_id
"""
            + FILTER
            + " ORDER BY v.id DESC OFFSET ? ROWS FETCH NEXT ? ROWS ONLY";
    List<Vehicle> list = new ArrayList<>();
    try (Connection conn = JdbcUtil.open();
        PreparedStatement stmt =
            JdbcUtil.prepare(
                conn, sql, term, term, category, category, brand, brand, status, status, offset,
                size);
        ResultSet rs = stmt.executeQuery()) {
      while (rs.next()) {
        Vehicle vehicle = map(rs);
        vehicle.setImageKey(rs.getString("image_key"));
        vehicle.setStockQuantity(rs.getInt("stock_total"));
        list.add(vehicle);
      }
    }
    return list;
  }

  @Override
  public int create(Vehicle v) throws SQLException {
    String sql =
        """
        INSERT INTO vehicles(brand_id,category_id,name,specification,headline,story,
            technical_specs,equipment,cabin_photo,detail_photo,source_url,active)
        OUTPUT inserted.id VALUES(?,?,?,?,?,?,?,?,?,?,?,?)
        """;
    try (Connection connection = JdbcUtil.open();
        PreparedStatement statement =
            JdbcUtil.prepare(
                connection,
                sql,
                v.getBrandId(),
                v.getCategoryId(),
                v.getName(),
                v.getSpecification(),
                v.getHeadline(),
                v.getStory(),
                v.getTechnicalSpecs(),
                v.getEquipment(),
                v.getCabinPhoto(),
                v.getDetailPhoto(),
                v.getSourceUrl(),
                v.isActive());
        ResultSet rs = statement.executeQuery()) {
      if (!rs.next()) throw new SQLException("Chưa tạo được mẫu xe.");
      v.setId(rs.getInt("id"));
      return 1;
    }
  }

  @Override
  public int update(Vehicle v) throws SQLException {
    String sql =
        """
UPDATE vehicles SET brand_id=?,category_id=?,name=?,specification=?,headline=?,story=?,
    technical_specs=?,equipment=?,cabin_photo=?,detail_photo=?,source_url=?,active=? WHERE id=?
""";
    return JdbcUtil.write(
        sql,
        v.getBrandId(),
        v.getCategoryId(),
        v.getName(),
        v.getSpecification(),
        v.getHeadline(),
        v.getStory(),
        v.getTechnicalSpecs(),
        v.getEquipment(),
        v.getCabinPhoto(),
        v.getDetailPhoto(),
        v.getSourceUrl(),
        v.isActive(),
        v.getId());
  }

  public int setActive(int id, boolean active) throws SQLException {
    return JdbcUtil.write("UPDATE vehicles SET active=? WHERE id=?", active, id);
  }

  /** Đã có hóa đơn: ngừng bán. Chưa có giao dịch: xóa cùng các phiên bản. */
  @Override
  public int delete(Integer id) throws SQLException {
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        boolean used =
            JdbcUtil.exists(
                c,
                "SELECT b.id FROM bills b JOIN vehicle_variants x ON x.id=b.variant_id WHERE"
                    + " x.vehicle_id=?",
                id);
        if (used) {
          int changed = JdbcUtil.write(c, "UPDATE vehicles SET active=0 WHERE id=?", id);
          c.commit();
          return changed;
        }
        JdbcUtil.write(c, "DELETE FROM vehicle_variants WHERE vehicle_id=?", id);
        int transactionResult = JdbcUtil.write(c, "DELETE FROM vehicles WHERE id=?", id);
        c.commit();
        return transactionResult;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public void deleteVariant(int model, int variant) throws SQLException {
    try (Connection c = JdbcUtil.open()) {
      c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
      c.setAutoCommit(false);
      try {
        boolean used = JdbcUtil.exists(c, "SELECT id FROM bills WHERE variant_id=?", variant);
        String sql =
            !used
                ? "DELETE FROM vehicle_variants WHERE id=? AND vehicle_id=?"
                : "UPDATE vehicle_variants SET active=0 WHERE id=? AND vehicle_id=?";
        if (JdbcUtil.write(c, sql, variant, model) != 1)
          throw new IllegalArgumentException("Không tìm thấy phiên bản xe.");
        c.commit();
        return;

      } catch (SQLException | RuntimeException e) {
        c.rollback();
        throw e;
      }
    }
  }

  public void addVariant(
      int model,
      String color,
      String tone,
      int year,
      BigDecimal price,
      String key,
      int quantity,
      BigDecimal importPrice,
      boolean active)
      throws SQLException {
    JdbcUtil.write(
        """
        INSERT INTO vehicle_variants(vehicle_id,color,color_hex,model_year,sale_price,
            active,stock_quantity,image_key,last_import_price) VALUES(?,?,?,?,?,?,?,?,?)
        """,
        model,
        color,
        tone,
        year,
        price,
        active,
        quantity,
        key,
        importPrice);
  }

  public VehicleVariant findVariant(int model, int id) throws SQLException {
    for (VehicleVariant variant : variants(model, false)) {
      if (variant.getId() == id) return variant;
    }
    throw new IllegalArgumentException("Phiên bản không thuộc mẫu xe này.");
  }

  public void updateVariant(
      int model,
      int id,
      String color,
      String tone,
      int year,
      BigDecimal price,
      String key,
      boolean active)
      throws SQLException {
    int changed =
        JdbcUtil.write(
            """
UPDATE vehicle_variants SET color=?,color_hex=?,model_year=?,sale_price=?,image_key=?,active=?
WHERE id=? AND vehicle_id=?
""",
            color,
            tone,
            year,
            price,
            key,
            active,
            id,
            model);
    if (changed != 1) throw new IllegalArgumentException("Phiên bản không thuộc mẫu xe này.");
  }

  /** Lưu hồ sơ và giá chung trên cùng kết nối, lỗi thì rollback cả hai. */
  public void updateWithPrice(Vehicle vehicle, BigDecimal price) throws SQLException {
    String sql =
        "UPDATE vehicles SET"
            + " brand_id=?,category_id=?,name=?,specification=?,headline=?,story=?,technical_specs=?,equipment=?,cabin_photo=?,detail_photo=?,source_url=?,active=?"
            + " WHERE id=?";
    try (Connection connection = JdbcUtil.open()) {
      connection.setAutoCommit(false);
      try {
        int changed =
            JdbcUtil.write(
                connection,
                sql,
                vehicle.getBrandId(),
                vehicle.getCategoryId(),
                vehicle.getName(),
                vehicle.getSpecification(),
                vehicle.getHeadline(),
                vehicle.getStory(),
                vehicle.getTechnicalSpecs(),
                vehicle.getEquipment(),
                vehicle.getCabinPhoto(),
                vehicle.getDetailPhoto(),
                vehicle.getSourceUrl(),
                vehicle.isActive(),
                vehicle.getId());
        if (changed != 1) throw new IllegalArgumentException("Mẫu xe không còn tồn tại.");
        JdbcUtil.write(
            connection,
            "UPDATE vehicle_variants SET sale_price=? WHERE vehicle_id=?",
            price,
            vehicle.getId());
        connection.commit();
      } catch (SQLException | RuntimeException e) {
        connection.rollback();
        throw e;
      }
    }
  }

  public void updateAllPrices(int model, BigDecimal price) throws SQLException {
    JdbcUtil.write("UPDATE vehicle_variants SET sale_price=? WHERE vehicle_id=?", price, model);
  }

  public void receive(int model, int variant, int quantity, BigDecimal unitCost)
      throws SQLException {
    if (JdbcUtil.write(
            "UPDATE vehicle_variants SET"
                + " stock_quantity=stock_quantity+?,last_import_price=? WHERE id=? AND"
                + " vehicle_id=?",
            quantity,
            unitCost,
            variant,
            model)
        == 0) throw new IllegalArgumentException("Phiên bản không thuộc mẫu đã chọn.");
  }
}
