// Phụ trách: Nguyễn Quang Khải.
package vn.luxe.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import vn.luxe.model.Category;
import vn.luxe.service.CategoryService;
import vn.luxe.util.ParamUtil;

@WebServlet({
  "/manager/categories",
  "/manager/categories/add",
  "/manager/categories/edit",
  "/manager/categories/delete"
})
public class CategoryServlet extends WebServletBase {
  private final CategoryService service = new CategoryService();

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    try {
      request.setAttribute("categories", service.findAll());
      if (request.getParameter("edit") != null) {
        Category category = service.findById(ParamUtil.id(request, "edit"));
        request.setAttribute("editing", category);
      }
      view(request, response, "categories");
    } catch (SQLException | IllegalArgumentException e) {
      problem(request, response, e);
    }
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    try {
      String path = request.getServletPath();
      if (path.endsWith("/delete")) {
        service.delete(ParamUtil.id(request, "id"));
      } else {
        int id = path.endsWith("/add") ? 0 : ParamUtil.id(request, "id");
        String description = ParamUtil.text(request, "description");
        Category category =
            new Category(
                id,
                ParamUtil.text(request, "name"),
                description,
                ParamUtil.integer(request, "display_order", 0, 9999),
                request.getParameter("active") != null);
        service.save(category);
      }
      go(request, response, "/manager/categories?saved=1");
    } catch (SQLException | IllegalArgumentException e) {
      problem(request, response, e);
    }
  }
}
