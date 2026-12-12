// Phụ trách: Nguyễn Lâm Phú Khang.
package vn.luxe.servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import vn.luxe.dao.BillDAO;
import vn.luxe.model.Bill;
import vn.luxe.util.*;

@WebServlet({"/customer/invoice", "/employee/invoice", "/manager/invoice"})
public class InvoiceServlet extends WebServletBase {
  @Override
  protected void doGet(HttpServletRequest r, HttpServletResponse s)
      throws ServletException, IOException {
    try {
      Bill bill = new BillDAO().find(AuthUtil.user(r), ParamUtil.id(r, "id"));
      String format = ParamUtil.text(r, "format");
      if (!format.equals("pdf") && !format.equals("docx"))
        throw new IllegalArgumentException("Chọn PDF hoặc Word.");
      s.setContentType(
          format.equals("pdf")
              ? "application/pdf"
              : "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
      s.setHeader(
          "Content-Disposition", "attachment; filename=HoaDon_LM-" + bill.getId() + "." + format);
      if (format.equals("pdf")) InvoiceUtil.pdf(bill, getServletContext(), s.getOutputStream());
      else InvoiceUtil.word(bill, getServletContext(), s.getOutputStream());
    } catch (SQLException | IllegalArgumentException e) {
      problem(r, s, e);
    }
  }
}
