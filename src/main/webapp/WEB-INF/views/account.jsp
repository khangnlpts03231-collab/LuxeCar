<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Nguyễn Lâm Phú Khang. -->
<jsp:include page="header.jsp"><jsp:param name="title" value="Tổng quan"/></jsp:include>
<section class="wrap work overview">
  <div class="dashboard-cover"><p class="eyebrow">${user.role=='manager'?'Điều hành showroom':user.role=='employee'?'Không gian nhân viên':'Tài khoản khách hàng'}</p>
  <h1>Xin chào, <c:out value="${user.fullName}"/></h1>
    <c:choose><c:when test="${user.role=='manager'}"><a href="${base}/manager/reports">Xem báo cáo ↗</a></c:when>
    <c:when test="${user.role=='employee'}"><a href="${base}/employee/bills">Mở hóa đơn phụ trách ↗</a></c:when>
    <c:otherwise><a href="${base}/customer/bills">Lịch sử mua hàng ↗</a></c:otherwise></c:choose></div>
  <c:set var="billPath" value="${user.role=='customer'?'customer':'employee'}/bills"/>
  <div class="metric-row">
    <div><span>${user.role=='customer'?'Hóa đơn của tôi':user.role=='manager'?'Hóa đơn toàn showroom':'Hóa đơn phụ trách'}</span><b>${billCount}</b></div>
    <div><span>Đang bàn giao</span><b>${pending}</b></div>
  </div>
  <div class="section-intro"><h2>Hóa đơn gần đây</h2><a href="${base}/${billPath}">Xem tất cả ↗</a></div>
  <c:if test="${empty recent}"><p>Bạn chưa có hóa đơn. <c:if test="${user.role=='customer'}"><a href="${base}/catalog">Khám phá bộ sưu tập xe</a></c:if></p></c:if>
  <c:forEach var="b" items="${recent}">
    <a class="recent-bill" href="${base}/${billPath}?id=${b.id}">
      <span class="bill-ref">#${b.id}</span>
      <strong><c:out value="${b.brand}"/> <c:out value="${b.vehicle}"/></strong>
      <span class="status-chip">${b.statusLabel}</span>
      <span aria-hidden="true">↗</span>
    </a>
  </c:forEach>
</section>
<jsp:include page="footer.jsp"/>
