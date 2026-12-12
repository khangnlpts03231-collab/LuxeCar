<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Trịnh Quốc Anh. -->
<c:if test="${pager.pages>1}">
<nav class="pagination" aria-label="Phân trang">
  <c:forEach var="n" begin="${pager.start}" end="${pager.end}">
    <c:url var="pageUrl" value="${listPath}"><c:param name="q" value="${param.q}"/><c:param name="email" value="${param.email}"/><c:param name="category" value="${param.category}"/><c:param name="brand" value="${param.brand}"/><c:param name="status" value="${param.status}"/><c:param name="pay" value="${param.pay}"/><c:param name="tab" value="${param.tab}"/><c:param name="channel" value="${param.channel}"/><c:param name="from" value="${param.from}"/><c:param name="to" value="${param.to}"/><c:param name="employee" value="${param.employee}"/><c:param name="page" value="${n}"/></c:url>
    <a href="${fn:escapeXml(pageUrl)}" aria-current="${n==pager.page?'page':'false'}">${n}</a>
  </c:forEach>
  <span>Trang ${pager.page}/${pager.pages}</span>
</nav>
</c:if>
