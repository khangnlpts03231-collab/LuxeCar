<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Hoàng Gia Khiêm. -->
<jsp:include page="header.jsp">
  <jsp:param name="title" value="Hoàn thiện tài khoản Google"/>
</jsp:include>

<section class="wrap work google-complete">
  <p class="eyebrow">GOOGLE · LUXEMOTOR</p>
  <h1>Hoàn thiện tài khoản</h1>

  <div class="panel">
    <p>
      Google đã xác minh email
      <strong><c:out value="${google.email}"/></strong>.
      Bổ sung thông tin liên hệ để hoàn tất.
    </p>

    <c:if test="${not empty error}">
      <p class="notice" role="alert">
        <c:out value="${error}"/>
      </p>
    </c:if>

    <form class="form" method="post" action="${base}/google">
      <input type="hidden" name="token"
             value="${sessionScope.token}">
      <input type="hidden" name="action" value="complete">

      <label>Họ và tên
        <input name="full_name"
               autocomplete="name"
               maxlength="100"
               required
               value="${fn:escapeXml(google.name)}">
      </label>

      <label>Số điện thoại
        <input name="phone"
               type="tel"
               autocomplete="tel"
               pattern="[+]?[0-9]{9,14}"
               required>
      </label>

      <label>Địa chỉ hiện tại
        <textarea name="address"
                  autocomplete="street-address"
                  maxlength="255"
                  rows="3"
                  required></textarea>
      </label>

      <p class="form-help">
        Bạn sử dụng Google để đăng nhập, không cần tạo mật khẩu LuxeMotor.
      </p>

      <button type="submit">Hoàn tất và đăng nhập</button>
    </form>
  </div>
</section>

<jsp:include page="footer.jsp"/>