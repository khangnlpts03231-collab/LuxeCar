// Phụ trách: Nguyễn Thành Đạt.
package vn.luxe.servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.sql.SQLException;
import java.util.*;
import vn.luxe.dao.*;
import vn.luxe.model.*;
import vn.luxe.service.ShowroomService;
import vn.luxe.util.*;

@WebServlet({
  "/manager/vehicles",
  "/manager/vehicles/add",
  "/manager/vehicles/edit",
  "/manager/vehicles/delete",
  "/manager/vehicles/toggle",
  "/manager/vehicles/variant",
  "/manager/vehicles/delete-variant",
  "/manager/vehicles/receive"
})
@MultipartConfig(maxFileSize = 5000000, maxRequestSize = 22000000)
public class VehicleServlet extends WebServletBase {
  private final VehicleDAO vehicleDAO = new VehicleDAO();

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    try {
      String path = request.getServletPath();
      if (path.endsWith("/add")) showForm(request, response, new Vehicle());
      else if (path.endsWith("/edit"))
        showForm(request, response, requireVehicle(ParamUtil.id(request, "id")));
      else if (!path.equals("/manager/vehicles")) response.sendError(405);
      else listVehicles(request, response);
    } catch (SQLException | IllegalArgumentException e) {
      problem(request, response, e);
    }
  }

  private Vehicle requireVehicle(int id) throws SQLException {
    Vehicle vehicle = vehicleDAO.findById(id);
    if (vehicle == null) throw new IllegalArgumentException("Không tìm thấy mẫu xe.");
    return vehicle;
  }

  private void listVehicles(HttpServletRequest request, HttpServletResponse response)
      throws SQLException, ServletException, IOException {
    String keyword = ParamUtil.text(request, "q");
    int category = filter(request, "category", 0, 0, Integer.MAX_VALUE);
    int brand = filter(request, "brand", 0, 0, Integer.MAX_VALUE);
    int status = filter(request, "status", -1, -1, 1);
    Pager pager =
        new Pager(request.getParameter("page"), vehicleDAO.count(keyword, category, brand, status));
    request.setAttribute(
        "vehicles",
        vehicleDAO.search(keyword, category, brand, status, pager.getOffset(), pager.getSize()));
    request.setAttribute("pager", pager);
    request.setAttribute("listPath", "/manager/vehicles");
    request.setAttribute("brands", new BrandDAO().findAll());
    request.setAttribute("categories", new CategoryDAO().findAll());
    view(request, response, "vehicles/vehicle-list");
  }

  private int filter(HttpServletRequest request, String name, int fallback, int min, int max) {
    return ParamUtil.text(request, name).isEmpty()
        ? fallback
        : ParamUtil.integer(request, name, min, max);
  }

  private void showForm(HttpServletRequest request, HttpServletResponse response, Vehicle vehicle)
      throws SQLException, ServletException, IOException {
    request.setAttribute("vehicle", vehicle);
    request.setAttribute(
        "currentYear", java.time.Year.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh")).getValue());
    request.setAttribute("brands", new BrandDAO().findAll());
    request.setAttribute("categories", new CategoryDAO().findAll());
    if (vehicle.getId() > 0)
      request.setAttribute("variants", vehicleDAO.variants(vehicle.getId(), false));
    if (request.getAttribute("technicalRows") == null)
      request.setAttribute("technicalRows", formRows(vehicle.getTechnicalSpecs()));
    if (request.getAttribute("equipmentRows") == null)
      request.setAttribute("equipmentRows", formRows(vehicle.getEquipment()));
    view(request, response, "vehicles/vehicle-form");
  }

  private List<SpecRow> formRows(String value) {
    List<SpecRow> rows = ShowroomService.lines(value);
    if (rows.isEmpty()) return List.of(new SpecRow("", ""));
    return rows;
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    Vehicle draft = new Vehicle();
    List<String> created = new ArrayList<>();
    List<String> obsolete = new ArrayList<>();
    boolean saved = false;
    try {
      String path = request.getServletPath();
      if (path.endsWith("/add")) create(request, draft, created);
      else if (path.endsWith("/edit")) edit(request, draft, created, obsolete);
      else if (path.endsWith("/delete")) {
        delete(request);
        go(request, response, "/manager/vehicles?saved=1");
        return;
      } else if (path.endsWith("/toggle")) {
        toggle(request);
        go(request, response, "/manager/vehicles?saved=1");
        return;
      } else {
        int id = ParamUtil.id(request, "id");
        draft = requireVehicle(id);
        if (path.endsWith("/variant")) saveVariant(request, id, created, obsolete);
        else if (path.endsWith("/delete-variant"))
          vehicleDAO.deleteVariant(id, ParamUtil.id(request, "variant"));
        else if (path.endsWith("/receive")) receive(request, id);
        else throw new IllegalArgumentException("Thao tác xe không hợp lệ.");
      }
      saved = true;
      clean(obsolete);
      boolean variantAction =
          path.endsWith("/variant")
              || path.endsWith("/receive")
              || path.endsWith("/delete-variant")
              || path.endsWith("/add");
      go(
          request,
          response,
          "/manager/vehicles/edit?id="
              + draft.getId()
              + "&saved=1"
              + (variantAction ? "#phien-ban" : ""));
    } catch (SQLException | IllegalArgumentException | IOException | ServletException e) {
      if (!saved) clean(created);
      response.setStatus(e instanceof SQLException ? 409 : e instanceof IOException ? 503 : 400);
      request.setAttribute("variantError", request.getServletPath().endsWith("/variant"));
      String rawVariant = ParamUtil.text(request, "variant");
      request.setAttribute(
          "variantDraftId", rawVariant.matches("[0-9]{1,9}") ? Integer.parseInt(rawVariant) : -1);
      request.setAttribute(
          "error", errorMessage(e) + " Nếu có tệp mới chưa lưu, hãy chọn lại tệp.");
      try {
        if (draft.getId() == 0 && !request.getServletPath().endsWith("/add")) {
          int id = filter(request, "id", 0, 0, Integer.MAX_VALUE);
          if (id > 0) draft = requireVehicle(id);
        }
        if (!saved) {
          Vehicle stored = draft.getId() > 0 ? requireVehicle(draft.getId()) : new Vehicle();
          draft.setCabinPhoto(stored.getCabinPhoto());
          draft.setDetailPhoto(stored.getDetailPhoto());
        }
        showForm(request, response, draft);
      } catch (SQLException | IllegalArgumentException ex) {
        problem(request, response, ex);
      }
    }
  }

  private void create(HttpServletRequest request, Vehicle vehicle, List<String> created)
      throws SQLException, IOException, ServletException {
    getVehicleFromRequest(request, vehicle);
    vehicle.setCabinPhoto(photo(request, "cabin_photo", null, created, new ArrayList<>()));
    vehicle.setDetailPhoto(photo(request, "detail_photo", null, created, new ArrayList<>()));
    vehicleDAO.create(vehicle);
  }

  private void edit(
      HttpServletRequest request, Vehicle vehicle, List<String> created, List<String> obsolete)
      throws SQLException, IOException, ServletException {
    vehicle.setId(ParamUtil.id(request, "id"));
    Vehicle old = requireVehicle(vehicle.getId());
    vehicle.setCabinPhoto(old.getCabinPhoto());
    vehicle.setDetailPhoto(old.getDetailPhoto());
    getVehicleFromRequest(request, vehicle);
    vehicle.setCabinPhoto(photo(request, "cabin_photo", old.getCabinPhoto(), created, obsolete));
    vehicle.setDetailPhoto(photo(request, "detail_photo", old.getDetailPhoto(), created, obsolete));
    if (request.getParameter("apply_price") != null) {
      java.math.BigDecimal sharedPrice = price(request, "shared_price");
      vehicleDAO.updateWithPrice(vehicle, sharedPrice);
      return;
    }
    if (vehicleDAO.update(vehicle) != 1)
      throw new IllegalArgumentException("Mẫu xe không còn tồn tại.");
  }

  private void toggle(HttpServletRequest request) throws SQLException {
    int id = ParamUtil.id(request, "id");
    boolean active = "1".equals(request.getParameter("active"));
    if (vehicleDAO.setActive(id, active) != 1) throw new IllegalArgumentException("Không tìm thấy xe.");
  }

  private void delete(HttpServletRequest request) throws SQLException {
    int id = ParamUtil.id(request, "id");
    Vehicle old = requireVehicle(id);
    List<String> images = new ArrayList<>();
    images.add(old.getCabinPhoto());
    images.add(old.getDetailPhoto());
    for (VehicleVariant variant : vehicleDAO.variants(id, false)) images.add(variant.getImageKey());
    if (vehicleDAO.delete(id) != 1) throw new IllegalArgumentException("Không tìm thấy xe.");
    if (vehicleDAO.findById(id) == null) clean(images);
  }

  private void getVehicleFromRequest(HttpServletRequest request, Vehicle vehicle) {
    vehicle.setName(ParamUtil.text(request, "name"));
    vehicle.setSpecification(ParamUtil.text(request, "spec"));
    vehicle.setHeadline(ParamUtil.text(request, "headline"));
    vehicle.setStory(ParamUtil.text(request, "story"));
    vehicle.setSourceUrl(ParamUtil.text(request, "source_url"));
    vehicle.setBrandId(filter(request, "brand", 0, 0, Integer.MAX_VALUE));
    vehicle.setCategoryId(filter(request, "category", 0, 0, Integer.MAX_VALUE));
    vehicle.setActive(request.getParameter("active") != null);
    request.setAttribute("technicalRows", readRows(request, "technical"));
    request.setAttribute("equipmentRows", readRows(request, "equipment"));
    ParamUtil.field(request, "name", "tên mẫu xe", 150);
    ParamUtil.field(request, "spec", "mô tả ngắn", 1500);
    ParamUtil.id(request, "brand");
    ParamUtil.id(request, "category");
    checkLength(vehicle.getHeadline(), "Tiêu đề", 160);
    checkLength(vehicle.getStory(), "Giới thiệu", 1500);
    checkLength(vehicle.getSourceUrl(), "Link nguồn", 700);
    if (!vehicle.getSourceUrl().isEmpty()) {
      try {
        URI uri = URI.create(vehicle.getSourceUrl());
        if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null)
          throw new IllegalArgumentException();
      } catch (IllegalArgumentException e) {
        throw new IllegalArgumentException("Link nguồn phải là địa chỉ HTTPS hợp lệ.");
      }
    }
    vehicle.setTechnicalSpecs(joinRows(readRows(request, "technical"), "Thông số", 4000));
    vehicle.setEquipment(joinRows(readRows(request, "equipment"), "Trang bị", 2000));
  }

  private void checkLength(String value, String name, int max) {
    if (value.length() > max)
      throw new IllegalArgumentException(name + " tối đa " + max + " ký tự.");
  }

  private List<SpecRow> readRows(HttpServletRequest request, String field) {
    String[] keys = request.getParameterValues(field + "_label");
    String[] values = request.getParameterValues(field + "_value");
    List<SpecRow> rows = new ArrayList<>();
    if (keys == null && values == null) return rows;
    if (keys == null || values == null || keys.length != values.length || keys.length > 30)
      throw new IllegalArgumentException("Mỗi nhóm tối đa 30 thông số/trang bị.");
    for (int i = 0; i < keys.length; i++) rows.add(new SpecRow(keys[i].strip(), values[i].strip()));
    return rows;
  }

  private String joinRows(List<SpecRow> rows, String name, int max) {
    StringJoiner result = new StringJoiner("\n");
    for (SpecRow row : rows) {
      String label = row.getLabel(), value = row.getValue();
      if (label.isEmpty() && value.isEmpty()) continue;
      if (label.isEmpty() || value.isEmpty() || label.contains("|") || label.matches("(?s).*\\R.*"))
        throw new IllegalArgumentException(name + ": điền đủ tên và giá trị cho mỗi dòng.");
      checkLength(label, "Tên thông số", 80);
      checkLength(value, "Giá trị", 500);
      result.add(label + "|" + value.replaceAll("\\R+", " "));
    }
    checkLength(result.toString(), name, max);
    return result.toString();
  }

  private String photo(
      HttpServletRequest request,
      String field,
      String previous,
      List<String> created,
      List<String> obsolete)
      throws IOException, ServletException {
    Part part = request.getPart(field + "_file");
    if (part != null && part.getSize() > 0) {
      String key = MediaServlet.uploadPhoto(part);
      created.add(key);
      if (previous != null) obsolete.add(previous);
      return key;
    }
    if (request.getParameter("remove_" + field) != null) {
      if (previous != null) obsolete.add(previous);
      return null;
    }
    return previous;
  }

  private BigDecimal price(HttpServletRequest request, String name) {
    BigDecimal value = ParamUtil.money(request, name);
    if (value.signum() <= 0) throw new IllegalArgumentException("Giá phải lớn hơn 0.");
    return value;
  }

  private void saveVariant(
      HttpServletRequest request, int model, List<String> created, List<String> obsolete)
      throws SQLException, IOException, ServletException {
    int id = filter(request, "variant", 0, 0, Integer.MAX_VALUE);
    String color = ParamUtil.field(request, "color", "tên màu", 50);
    String tone = ParamUtil.text(request, "tone");
    if (!tone.matches("#[0-9a-fA-F]{6}"))
      throw new IllegalArgumentException("Mã màu không hợp lệ.");
    int year = ParamUtil.integer(request, "year", 1900, 2100);
    BigDecimal salePrice = price(request, "sale_price");
    boolean active = request.getParameter("active") != null;
    String key = id == 0 ? null : vehicleDAO.findVariant(model, id).getImageKey();
    Part front = request.getPart("front"), back = request.getPart("back");
    if (id == 0 || (front != null && front.getSize() > 0) || (back != null && back.getSize() > 0)) {
      String uploaded = MediaServlet.upload(front, back);
      created.add(uploaded);
      if (key != null) obsolete.add(key);
      key = uploaded;
    }
    if (id == 0) {
      int quantity = ParamUtil.integer(request, "quantity", 0, 10000);
      BigDecimal cost = quantity > 0 ? price(request, "import_price") : null;
      vehicleDAO.addVariant(model, color, tone, year, salePrice, key, quantity, cost, active);
    } else vehicleDAO.updateVariant(model, id, color, tone, year, salePrice, key, active);
  }

  private void receive(HttpServletRequest request, int model) throws SQLException {
    vehicleDAO.receive(
        model,
        ParamUtil.id(request, "variant"),
        ParamUtil.integer(request, "quantity", 1, 10000),
        price(request, "import_price"));
  }

  private void clean(List<String> keys) {
    for (String key : keys) {
      if (key == null || key.isBlank()) continue;
      try {
        MediaServlet.discard(key);
      } catch (IOException | IllegalArgumentException e) {
        log("Chưa dọn được ảnh không còn dùng.", e);
      }
    }
  }

  private String errorMessage(Exception e) {
    if (e instanceof SQLException) {
      SQLException sql = (SQLException) e;
      log("Chưa lưu được xe.", e);
      if (sql.getErrorCode() == 2601 || sql.getErrorCode() == 2627)
        return "Tên xe hoặc màu/đời xe đã tồn tại.";
      if (sql.getErrorCode() == 547) return "Hãng, danh mục hoặc dữ liệu liên kết không hợp lệ.";
      return "Chưa lưu được dữ liệu xe. Kiểm tra kết nối SQL Server.";
    }
    if (e instanceof IOException) return "Không lưu được ảnh. Kiểm tra tệp và thư mục ảnh.";
    return e.getMessage() == null ? "Dữ liệu chưa hợp lệ." : e.getMessage();
  }
}
