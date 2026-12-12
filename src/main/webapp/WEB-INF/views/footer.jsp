<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Hoàng Gia Khiêm. -->
</main><c:if test="${not empty workspacePath}"></div></c:if>
<footer class="site-foot ${not empty workspacePath ? 'portal-foot' : ''}" id="contact"><div class="wrap">
  <c:if test="${empty workspacePath}">
  <div class="foot-top"><div><p class="eyebrow">BẮT ĐẦU MỘT HÀNH TRÌNH MỚI</p><h2>Chiếc xe tiếp theo.<br>Câu chuyện của bạn.</h2></div><a class="hero-link" href="${base}/catalog">Khám phá bộ sưu tập <span>↗</span></a></div>
  <div class="foot-grid">
    <div><a class="wordmark" href="${base}/home">LUXE<span>MOTOR</span></a><p>Siêu xe. Xe sang. Mô tô.<br>Những lựa chọn dành cho đam mê cầm lái.</p></div>
    <div><h3>Liên hệ showroom</h3><a class="foot-phone" href="tel:${fn:escapeXml(initParam.contactPhone)}"><c:out value="${initParam.contactPhone}"/></a><p><c:out value="${initParam.contactAddress}"/></p>
      <c:url var="mapUrl" value="https://www.google.com/maps/search/"><c:param name="api" value="1"/><c:param name="query" value="${initParam.contactAddress}"/></c:url><a class="foot-link" href="${fn:escapeXml(mapUrl)}" target="_blank" rel="noopener">Chỉ đường ↗</a>
    </div>
    <div><h3>Thời gian đón khách</h3><p><c:out value="${initParam.contactHours}"/></p><a class="foot-link" href="${base}/home#showroom">Không gian LuxeMotor ↗</a></div>
    <div><h3>Không gian của bạn</h3><c:choose>
      <c:when test="${empty sessionScope.user}"><a class="foot-link" href="${base}/login">Đăng nhập ↗</a><a class="foot-link" href="${base}/register">Tạo tài khoản ↗</a></c:when>
      <c:otherwise><a class="foot-link" href="${base}/${user.role}/home">Tổng quan tài khoản ↗</a><a class="foot-link" href="${base}/${user.role=='customer'?'customer':'employee'}/bills">Xem hóa đơn ↗</a></c:otherwise>
    </c:choose></div>
  </div>
  </c:if>
  <div class="foot-bottom"><span>© LuxeMotor · Assignment Java Web</span><span>Showroom và thông tin liên hệ minh họa cho đồ án.</span></div>
</div></footer></body></html>
