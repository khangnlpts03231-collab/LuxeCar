// Phụ trách: Nguyễn Thành Đạt.
package vn.luxe.util;

import java.io.IOException;
import java.sql.*;
import java.util.*;

public final class JdbcUtil {
  private static final Properties config = new Properties();

  static {
    try (java.io.InputStream file = JdbcUtil.class.getResourceAsStream("/db.properties")) {
      config.load(file);
      String driver =
          url().startsWith("jdbc:sqlserver:")
              ? "com.microsoft.sqlserver.jdbc.SQLServerDriver"
              : System.getProperty("luxe.driver");
      if (driver != null) Class.forName(driver);
    } catch (IOException | ClassNotFoundException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private static String setting(String key, String env) {
    return System.getProperty(
        "luxe." + key, System.getenv().getOrDefault(env, config.getProperty("jdbc." + key)));
  }

  private static String url() {
    return setting("url", "LUXE_DB_URL");
  }

  public static Connection open() throws SQLException {
    return DriverManager.getConnection(
        url(), setting("user", "LUXE_DB_USER"), setting("password", "LUXE_DB_PASSWORD"));
  }

  public static PreparedStatement prepare(Connection c, String sql, Object... params)
      throws SQLException {
    PreparedStatement stmt = c.prepareStatement(sql);
    try {
      for (int i = 0; i < params.length; i++) stmt.setObject(i + 1, params[i]);
      return stmt;
    } catch (SQLException e) {
      stmt.close();
      throw e;
    }
  }

  public static int write(Connection c, String sql, Object... params) throws SQLException {
    try (PreparedStatement stmt = prepare(c, sql, params)) {
      return stmt.executeUpdate();
    }
  }

  public static int write(String sql, Object... params) throws SQLException {
    try (Connection c = open()) {
      return write(c, sql, params);
    }
  }

  /** Kiểm tra có ít nhất một dòng khớp WHERE, dùng cho email trùng / bản ghi liên quan. */
  public static boolean exists(Connection connection, String sql, Object... values)
      throws SQLException {
    try (PreparedStatement statement = prepare(connection, sql, values);
        ResultSet rs = statement.executeQuery()) {
      return rs.next();
    }
  }

  public static boolean exists(String sql, Object... values) throws SQLException {
    try (Connection connection = open()) {
      return exists(connection, sql, values);
    }
  }

  public static int count(String sql, Object... values) throws SQLException {
    try (Connection connection = open();
        PreparedStatement statement = prepare(connection, sql, values);
        ResultSet rs = statement.executeQuery()) {
      if (rs.next()) return rs.getInt(1);
      return 0;
    }
  }
}
