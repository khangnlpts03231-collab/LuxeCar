// Phụ trách: Hoàng Gia Khiêm.
package vn.luxe.servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.*;
import java.util.*;
import vn.luxe.dao.*;
import vn.luxe.model.*;
import vn.luxe.service.ShowroomService;
import vn.luxe.util.*;

@WebServlet({
  "/home",
  "/catalog",
  "/vehicle",
  "/customer/home",
  "/employee/home",
  "/manager/home",
  "/manager/customers"
})
public class PageServlet extends WebServletBase {
  private final VehicleDAO cars = new VehicleDAO();

  @Override
  protected void doGet(HttpServletRequest r, HttpServletResponse s)
      throws ServletException, IOException {
    s.setHeader("Cache-Control", "no-store");
    try {
      switch (r.getServletPath()) {
        case "/home":
          {
            List<Vehicle> all = cars.catalog("", 0, 0);
            List<Category> categories = new CategoryDAO().findAll();
            List<Showcase> showcases = new ArrayList<>();
            for (Category category : categories) {
              List<Vehicle> picks = new ArrayList<>();
              for (Vehicle car : all) {
                if (car.getCategoryId() == category.getId() && picks.size() < 3) picks.add(car);
              }
              if (category.getActive() && !picks.isEmpty())
                showcases.add(new Showcase(category, picks));
            }
            List<Vehicle> heroes = new ArrayList<>();
            String[] heroNames = {"Roma", "Temerario", "Spectre", "750S", "F-TYPE R", "Hayabusa"};
            for (String name : heroNames) {
              for (Vehicle car : all) if (name.equals(car.getName())) heroes.add(car);
            }
            if (heroes.isEmpty()) heroes.addAll(all.subList(0, Math.min(3, all.size())));
            if (heroes.size() > 1) {
              HttpSession session = r.getSession();
              Integer lastOffset = (Integer) session.getAttribute("homeHeroOffset");
              int nextOffset = (lastOffset == null) ? 0 : (lastOffset + 1) % heroes.size();
              session.setAttribute("homeHeroOffset", nextOffset);
              Collections.rotate(heroes, -nextOffset);
            }
            r.setAttribute("heroes", heroes);
            r.setAttribute("categories", categories);
            r.setAttribute("showcases", showcases);
            for (Vehicle car : all) {
              if ("F-TYPE R".equals(car.getName())) {
                r.setAttribute("feature", car);
                r.setAttribute("paints", cars.variants(car.getId(), true));
                break;
              }
            }
            view(r, s, "home");
            break;
          }
        case "/catalog":
          {
            int category = filterId(r, "category");
            int brand = filterId(r, "brand");
            List<Vehicle> matches = cars.catalog(ParamUtil.text(r, "q"), category, brand);
            Pager pager = new Pager(r.getParameter("page"), matches.size());
            r.setAttribute(
                "catalog",
                matches.subList(
                    pager.getOffset(),
                    Math.min(matches.size(), pager.getOffset() + pager.getSize())));
            r.setAttribute("catalogTotal", matches.size());
            r.setAttribute("pager", pager);
            r.setAttribute("listPath", "/catalog");
            r.setAttribute("categories", new CategoryDAO().findAll());
            r.setAttribute("brands", cars.brands());
            r.setAttribute("category", category);
            r.setAttribute("brandId", brand);
            view(r, s, "catalog");
            break;
          }
        case "/vehicle":
          {
            int id = ParamUtil.id(r, "id");
            VehicleDetail detail = new ShowroomService().detail(id);
            if (detail == null) {
              s.sendError(404);
              return;
            }
            r.setAttribute("car", detail.getCar());
            r.setAttribute("colors", detail.getColors());
            r.setAttribute("catalog", detail.getCatalog());
            r.setAttribute("technical", detail.getTechnical());
            r.setAttribute("equipment", detail.getEquipment());
            r.setAttribute("motorcycle", detail.isMotorcycle());
            view(r, s, "vehicle");
            break;
          }
        case "/manager/customers":
          {
            String q = SearchUtil.term(r);
            UserDAO users = new UserDAO();
            Pager pager = new Pager(r.getParameter("page"), users.countCustomers(q));
            r.setAttribute("pager", pager);
            r.setAttribute("listPath", "/manager/customers");
            r.setAttribute(
                "customers", users.searchCustomers(q, pager.getOffset(), pager.getSize()));
            view(r, s, "customers");
            break;
          }
        default:
          {
            BillDAO dao = new BillDAO();
            User u = AuthUtil.user(r);
            BillFilter filter = BillFilter.all();
            BillTotals totals = dao.searchTotals(u, filter);
            List<Bill> recent = dao.search(u, filter, 0, 4);
            for (Bill bill : recent) InvoiceUtil.prepare(bill);
            r.setAttribute("recent", recent);
            r.setAttribute("billCount", totals.getTotal());
            BillFilter pendingFilter = new BillFilter("", "delivering", "all", "", null, null, 0);
            r.setAttribute("pending", dao.searchTotals(u, pendingFilter).getTotal());
            view(r, s, "account");
            break;
          }
      }
    } catch (SQLException | IllegalArgumentException e) {
      problem(r, s, e);
    }
  }

  private int filterId(HttpServletRequest request, String name) {
    return ParamUtil.text(request, name).isEmpty()
        ? 0
        : ParamUtil.integer(request, name, 0, Integer.MAX_VALUE);
  }
}
