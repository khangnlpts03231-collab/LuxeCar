<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Trần Ngọc Diễm Huyền. -->
<jsp:include page="header.jsp"><jsp:param name="title" value="Khôi phục mật khẩu"/></jsp:include>
<section class="wrap auth-grid">
  <div class="auth-visual"><p class="eyebrow">Rolls-Royce</p><h2>Spectre</h2><img src="${base}/assets/cars/spectre/1-1.webp" alt="Rolls-Royce Spectre"></div>
  <div class="form-pane">
    <a class="back" href="${base}/login">← Đăng nhập</a><p class="eyebrow">KHÔI PHỤC TÀI KHOẢN</p>
    <c:choose><c:when test="${stage=='email'}"><h1>Quên mật khẩu</h1><p>Chọn loại tài khoản và nhập email đã đăng ký để nhận thư khôi phục.</p></c:when>
    <c:when test="${stage=='pin'}"><h1>Xác minh mã PIN</h1><p>Nhập 6 chữ số gửi đến <strong><c:out value="${recoveryEmail}"/></strong>. Mã có hiệu lực 10 phút và chỉ dùng một lần.</p></c:when>
    <c:otherwise><h1>Đặt mật khẩu mới</h1><p>Email đã được xác minh. Bạn có 5 phút để hoàn tất; mật khẩu mới cần từ 6 đến 72 ký tự.</p></c:otherwise></c:choose>
    <c:if test="${stage!='email'}"><ol class="recovery-steps" aria-label="Các bước khôi phục"><li class="${stage=='email'?'current':''}">01 Email</li><li class="${stage=='pin'?'current':''}">02 Mã PIN</li><li class="${stage=='password'?'current':''}">03 Mật khẩu mới</li></ol></c:if>
    <c:if test="${param.sent=='1'}"><p class="notice" role="status">Nếu email có tài khoản dùng mật khẩu và đang hoạt động, mã PIN sẽ được gửi đến hộp thư. Kiểm tra cả thư rác; chờ một phút trước khi gửi lại.</p></c:if>
    <c:if test="${param.employeeSent=='1'}"><p class="notice" role="status">Nếu email thuộc tài khoản nội bộ đang hoạt động, mật khẩu mới sẽ được gửi đến hộp thư. Kiểm tra thư rác; chờ một phút trước khi yêu cầu lại.</p></c:if>
    <c:if test="${not empty error}"><p class="notice" role="alert"><c:out value="${error}"/></p></c:if>
    <c:choose><c:when test="${stage=='email'}">
    <form class="form" method="post" action="${base}/forgot"><input type="hidden" name="token" value="${sessionScope.token}">
      <fieldset class="recovery-kind"><legend>Loại tài khoản</legend>
        <label><input type="radio" name="account_type" value="customer" ${employeeRecovery?'':'checked'}> <span><strong>Khách hàng</strong><small>Nhận PIN và tự đặt mật khẩu</small></span></label>
        <label><input type="radio" name="account_type" value="employee" ${employeeRecovery?'checked':''}> <span><strong>Nhân viên / quản lý</strong><small>Nhận mật khẩu mới qua email</small></span></label>
      </fieldset>
      <label>Email tài khoản<input name="email" type="email" maxlength="120" autocomplete="email" required value="${fn:escapeXml(param.email)}"></label><button type="submit">Gửi email khôi phục</button>
    </form><p class="form-help">Tài khoản chỉ đăng nhập bằng Google: dùng nút Google tại trang đăng nhập.</p>
    </c:when><c:when test="${stage=='pin'}">
    <form class="form" method="post" action="${base}/verify-pin"><input type="hidden" name="token" value="${sessionScope.token}">
      <label>Mã PIN 6 số<input class="pin-input" name="pin" type="text" inputmode="numeric" pattern="[0-9]{6}" minlength="6" maxlength="6" autocomplete="one-time-code" required placeholder="000000"></label><button type="submit">Xác minh mã PIN</button>
    </form>
    <div class="recovery-actions"><form method="post" action="${base}/forgot"><input type="hidden" name="token" value="${sessionScope.token}"><input type="hidden" name="account_type" value="customer"><input type="hidden" name="email" value="${fn:escapeXml(recoveryEmail)}"><button type="submit" class="text">Gửi lại mã PIN</button></form><a href="${base}/forgot">Dùng email khác</a></div>
    <p class="form-help">Nhập sai tối đa 5 lần. Mã gửi lại sẽ thay thế mã cũ. Chưa xác minh và lưu mật khẩu mới thì mật khẩu hiện tại vẫn dùng được.</p>
    </c:when><c:otherwise>
    <form class="form" method="post" action="${base}/reset"><input type="hidden" name="token" value="${sessionScope.token}">
      <label>Mật khẩu mới<input name="password" type="password" minlength="6" maxlength="72" autocomplete="new-password" required></label>
      <label>Nhập lại mật khẩu mới<input name="confirm_password" type="password" minlength="6" maxlength="72" autocomplete="new-password" required></label><button type="submit">Lưu mật khẩu mới</button>
    </form><p class="form-help"><a href="${base}/forgot">Yêu cầu mã PIN mới</a></p>
    </c:otherwise></c:choose>
  </div>
</section>
<jsp:include page="footer.jsp"/>
