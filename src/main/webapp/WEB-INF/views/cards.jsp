<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Hoàng Gia Khiêm. -->
  <div class="car-grid">
    <c:forEach var="car" items="${catalog}">
      <a class="car-card" href="${base}/vehicle?id=${car.id}&amp;variant=${car.variantId}">
        <div class="card-photo">
          <img loading="lazy" src="${base}/${fn:escapeXml(car.imageKey)}-1.${fn:startsWith(car.imageKey,'media/')?'png':'webp'}" alt="${fn:escapeXml(car.brand)} ${fn:escapeXml(car.name)}">
        </div>
        <div class="card-body">
          <p class="eyebrow">
            <c:out value="${car.brand}"/>
          </p>
          <h3>
            <c:out value="${car.name}"/>
          </h3>
          <div class="price">
            <span title="<fmt:formatNumber value='${car.salePrice}'/> ₫"><c:out value="${car.compactSalePrice}"/></span> <span aria-hidden="true">↗</span>
          </div>
        </div>
      </a>
    </c:forEach>
  </div>
