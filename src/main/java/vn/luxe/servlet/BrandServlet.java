// Phụ trách: Nguyễn Quang Khải.
package vn.luxe.servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import vn.luxe.dao.BrandDAO;
import vn.luxe.model.Brand;
import vn.luxe.util.ParamUtil;

@WebServlet({
  "/manager/brands",
  "/manager/brands/add",
  "/manager/brands/edit",
  "/manager/brands/delete"
})
public class BrandServlet extends WebServletBase {
  private final BrandDAO brandDAO = new BrandDAO();

  private void show(HttpServletRequest request, HttpServletResponse response, Brand brand)
      throws SQLException, ServletException, IOException {
    request.setAttribute("brands", brandDAO.findAll());
    request.setAttribute("editingBrand", brand);
    view(request, response, "brands");
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    try {
      Brand brand =
          request.getParameter("edit") == null
              ? new Brand()
              : brandDAO.findById(ParamUtil.id(request, "edit"));
      show(request, response, brand);
    } catch (SQLException | IllegalArgumentException e) {
      problem(request, response, e);
    }
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    Brand brand = new Brand();
    try {
      String path = request.getServletPath();
      if (path.endsWith("/delete")) {
        if (brandDAO.delete(ParamUtil.id(request, "id")) != 1)
          throw new IllegalArgumentException("Không tìm thấy hãng xe.");
      } else {
        brand.setId(path.endsWith("/add") ? 0 : ParamUtil.id(request, "id"));
        brand.setName(ParamUtil.text(request, "name"));
        brand.setCountry(ParamUtil.text(request, "country"));
        brand.setDescription(ParamUtil.text(request, "description"));
        brand.setActive(request.getParameter("active") != null);
        ParamUtil.field(request, "name", "tên hãng", 100);
        if (brand.getCountry().length() > 80 || brand.getDescription().length() > 255)
          throw new IllegalArgumentException("Quốc gia tối đa 80 ký tự, mô tả tối đa 255 ký tự.");
        int changed = path.endsWith("/add") ? brandDAO.create(brand) : brandDAO.update(brand);
        if (changed != 1) throw new IllegalArgumentException("Không tìm thấy hãng xe.");
      }
      go(request, response, "/manager/brands?saved=1");
    } catch (SQLException | IllegalArgumentException e) {
      response.setStatus(e instanceof SQLException ? 409 : 400);
      request.setAttribute(
          "error",
          e instanceof SQLException
              ? "Tên hãng đã tồn tại hoặc chưa lưu được dữ liệu."
              : e.getMessage());
      try {
        show(request, response, brand);
      } catch (SQLException ex) {
        problem(request, response, ex);
      }
    }
  }
}
