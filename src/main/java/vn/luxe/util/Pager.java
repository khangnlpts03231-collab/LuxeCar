// Phụ trách: Trịnh Quốc Anh.
package vn.luxe.util;

/** Phân trang 10 dòng; dùng chung cho hóa đơn, xe, nhân viên, khách và hội thoại. */
public class Pager {
  private final int size = 10;
  private final int total;
  private final int pages;
  private final int page;

  public Pager(String requestedPage, int total) {
    this.total = total;
    this.pages = Math.max(1, (int) Math.ceil(total / (double) size));
    int requested = 1;
    if (requestedPage != null && !requestedPage.isBlank()) {
      try {
        requested = Integer.parseInt(requestedPage);
      } catch (NumberFormatException e) {
        throw new IllegalArgumentException("Số trang không hợp lệ.");
      }
    }
    this.page = Math.max(1, Math.min(pages, requested));
  }

  public int getSize() {
    return size;
  }

  public int getTotal() {
    return total;
  }

  public int getPages() {
    return pages;
  }

  public int getPage() {
    return page;
  }

  public int getOffset() {
    return (page - 1) * size;
  }

  public int getStart() {
    return Math.max(1, page - 2);
  }

  public int getEnd() {
    return Math.min(pages, page + 2);
  }
}
