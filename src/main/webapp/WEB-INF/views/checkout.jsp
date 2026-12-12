<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Hoàng Gia Khiêm. -->
<jsp:include page="header.jsp">
  <jsp:param name="title" value="Lập hóa đơn mua xe"/>
</jsp:include>
<section class="wrap work checkout" data-checkout data-price="${car.salePrice}">
  <a class="back" href="${base}/vehicle?id=${car.vehicleId}&amp;variant=${car.id}">← Xem lại phiên bản xe</a>
  <p class="eyebrow">CHIẾC XE CỦA BẠN · BƯỚC 02</p>
  <h1>Chốt lựa chọn.<br>Bắt đầu hành trình.</h1>
  <div class="checkout-layout">
    <div class="checkout-fields">
      <div class="checkout-car">
        <img src="${base}/${fn:escapeXml(car.imageKey)}-1.${fn:startsWith(car.imageKey,'media/')?'png':'webp'}" alt="${fn:escapeXml(car.name)}">
        <div>
          <p class="eyebrow">
            <c:out value="${car.brand}"/>
          </p>
          <h2>
            <c:out value="${car.name}"/>
          </h2>
          <p>
            <c:out value="${car.color}"/> · 1 xe</p>
          <strong>
            <fmt:formatNumber value="${car.salePrice}"/> đ</strong>
        </div>
      </div>
      <c:if test="${not empty error}">
        <p class="notice" role="alert">
          <c:out value="${error}"/>
        </p>
      </c:if>
      <form class="form booking" method="post" action="${base}/customer/checkout">
        <input type="hidden" name="token" value="${sessionScope.token}">
        <input type="hidden" name="variant" value="${car.id}">
        <input type="hidden" name="booking_key" value="${bookingKey}">
        <h2>Thông tin người mua</h2>
        <p class="form-help">Thông tin đã được điền từ hồ sơ. Kiểm tra và chỉnh sửa cho lần mua này.</p>
        <label>Họ và tên<input name="full_name" maxlength="100" required autocomplete="name" value="${fn:escapeXml(not empty param.full_name?param.full_name:profile.fullName)}">
        </label>
        <div class="field-pair">
          <label>Số điện thoại<input name="phone" type="tel" pattern="[+]?[0-9]{9,14}" required value="${fn:escapeXml(not empty param.phone?param.phone:profile.phone)}">
          </label>
          <label>CCCD · 12 chữ số<input name="cccd" inputmode="numeric" pattern="[0-9]{12}" maxlength="12" required value="${fn:escapeXml(not empty param.cccd?param.cccd:profile.cccd)}">
          </label>
        </div>
        <label>Địa chỉ hiện tại<input name="address" maxlength="255" required autocomplete="street-address" value="${fn:escapeXml(not empty param.address?param.address:profile.address)}">
        </label>
        <h2>Hình thức thanh toán</h2>
        <label>Phương án mua<select name="mode">
            <option value="deposit" ${param.mode=='deposit'?'selected':''}>Cọc một lần, trả phần còn lại</option>
            <option value="full" ${param.mode=='full'?'selected':''}>Trả thẳng</option>
          </select>
        </label>
        <div data-deposit-choice>
          <label>Tỷ lệ đặt cọc (40%–65%)<input name="percent" type="number" min="40" max="65" step="1" required value="${not empty param.percent?fn:escapeXml(param.percent):40}">
          </label>
          <p class="deposit-summary">Tiền cọc: <strong data-deposit-total>
            </strong>
          </p>
        </div>
        <label>Kênh thanh toán<select name="channel">
            <option value="qr" ${param.channel=='qr'?'selected':''}>Chuyển khoản QR</option>
            <option value="cash" ${param.channel=='cash'?'selected':''}>Tiền mặt</option>
          </select>
        </label>
        <jsp:include page="policy.jsp"/>
        <label class="check terms-check">
          <input type="checkbox" name="terms" required>Tôi đã đọc chính sách đặt cọc, trả xe và việc xác định khoản bồi thường khi có hư hỏng.</label>
        <button type="submit" data-book>Xác nhận lập hóa đơn ↗</button>
        <p class="form-help">Nhân viên phụ trách sẽ trao đổi và xác nhận hóa đơn sau khi được tạo.</p>
      </form>
    </div>
    <div class="checkout-preview">
      <p class="preview-label">BẢN XEM TRƯỚC · Kiểm tra thông tin trước khi xác nhận</p>
      <c:set var="b" value="${draftBill}" scope="request"/>
      <c:set var="draft" value="true" scope="request"/>
      <jsp:include page="invoice-paper.jsp"/>
    </div>
  </div>
</section>
<jsp:include page="footer.jsp"/>
