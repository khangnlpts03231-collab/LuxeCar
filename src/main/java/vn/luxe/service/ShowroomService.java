// Phụ trách: Hoàng Gia Khiêm.
package vn.luxe.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import vn.luxe.dao.VehicleDAO;
import vn.luxe.model.*;

public class ShowroomService {
  private final VehicleDAO dao = new VehicleDAO();

  public VehicleDetail detail(int id) throws SQLException {
    Vehicle car = dao.model(id, true);
    List<VehicleVariant> colors = dao.variants(id, true);
    if (car == null || colors.isEmpty()) return null;
    List<Vehicle> all = dao.catalog("", 0, 0);
    List<Vehicle> related = new ArrayList<>();
    // Ưu tiên mẫu cùng danh mục, sau đó mới lấy các mẫu khác.
    for (Vehicle other : all) {
      if (other.getId() != id && other.getCategoryId() == car.getCategoryId() && related.size() < 3)
        related.add(other);
    }
    for (Vehicle other : all) {
      if (other.getId() != id && other.getCategoryId() != car.getCategoryId() && related.size() < 3)
        related.add(other);
    }
    VehicleDetail result = new VehicleDetail();
    result.setCar(car);
    result.setColors(colors);
    result.setCatalog(related);
    result.setTechnical(lines(car.getTechnicalSpecs()));
    result.setEquipment(lines(car.getEquipment()));
    result.setMotorcycle(car.getCategory().toLowerCase(Locale.ROOT).contains("mô tô"));
    return result;
  }

  public static List<SpecRow> lines(String value) {
    List<SpecRow> result = new ArrayList<>();
    if (value == null) return result;
    for (String line : value.split("\\R")) {
      String[] parts = line.split("\\|", 2);
      if (parts.length == 2 && !parts[0].isBlank() && !parts[1].isBlank())
        result.add(new SpecRow(parts[0].strip(), parts[1].strip()));
    }
    return result;
  }
}
