<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Hoàng Gia Khiêm. -->
<jsp:include page="header.jsp"><jsp:param name="title" value="Bộ sưu tập xe"/></jsp:include>
<section class="wrap work catalog">
  <a class="back" href="${base}/home">← Trang chủ</a>
  <div class="section-intro"><h1>Bộ sưu tập xe</h1><span>${catalogTotal} mẫu xe</span></div>
  <form class="filters" action="${base}/catalog" method="get">
    <label>Tìm mẫu hoặc hãng<input type="search" name="q" value="${fn:escapeXml(param.q)}" placeholder="Ví dụ: Lexus, Hayabusa">
    </label>
    <label>Danh mục<select name="category">
        <option value="0">Tất cả danh mục</option>
        <c:forEach var="c" items="${categories}">
          <c:if test="${c.active}">
            <option value="${c.id}" ${category == c.id ? 'selected' : ''}>
              <c:out value="${c.name}"/>
            </option>
          </c:if>
        </c:forEach>
      </select>
    </label>
    <label>Hãng xe<select name="brand">
      <option value="0">Tất cả hãng</option>
      <c:forEach var="b" items="${brands}">
        <option value="${b.id}" ${brandId == b.id ? 'selected' : ''}><c:out value="${b.name}"/></option>
      </c:forEach>
    </select></label>
    <button>Tìm xe</button>
    <c:if test="${not empty param.q or category gt 0 or brandId gt 0}">
      <a class="quiet" href="${base}/catalog">Xóa bộ lọc</a>
    </c:if>
  </form>
  <jsp:include page="cards.jsp"/>
  <jsp:include page="pagination.jsp"/>
  <c:if test="${empty catalog}"><p>Chưa tìm thấy xe phù hợp. <a href="${base}/catalog">Xem tất cả xe</a></p></c:if>
</section>
<jsp:include page="footer.jsp"/>
