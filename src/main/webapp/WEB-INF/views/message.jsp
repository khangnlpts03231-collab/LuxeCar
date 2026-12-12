<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Nguyễn Lâm Phú Khang. -->
<jsp:include page="header.jsp">
  <jsp:param name="title" value="Thông báo"/>
</jsp:include>
<section class="wrap work">
  <h1>Thông báo</h1>
  <p class="lead" role="alert">
    <c:out value="${message}"/>
  </p>
  <button type="button" data-back>Quay lại</button>
  <a class="quiet" href="${base}/home">Trang chủ</a>
</section>
<jsp:include page="footer.jsp"/>
