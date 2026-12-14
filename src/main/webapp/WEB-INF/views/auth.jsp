<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Trần Ngọc Diễm Huyền. -->
<jsp:include page="header.jsp">
  <jsp:param name="title" value="${signUp ? 'Đăng ký' : 'Đăng nhập'}"/>
</jsp:include>
<section class="auth-page ${signUp ? 'auth-page-register' : ''}">
  <div class="auth-box ${signUp ? 'auth-box-wide' : ''}">
    <nav class="auth-tabs" aria-label="Đăng nhập hoặc đăng ký">
      <a href="${base}/login?vehicle=${fn:escapeXml(param.vehicle)}&amp;variant=${fn:escapeXml(param.variant)}" aria-current="${signUp?'false':'page'}">Đăng nhập</a>
      <a href="${base}/register?vehicle=${fn:escapeXml(param.vehicle)}&amp;variant=${fn:escapeXml(param.variant)}" aria-current="${signUp?'page':'false'}">Đăng ký</a>
    </nav>
    <div class="auth-card">
      <p class="eyebrow">${signUp ? 'THÀNH VIÊN MỚI' : 'TÀI KHOẢN LUXEMOTOR'}</p>
      <h1>${signUp ? 'Tạo tài khoản' : 'Chào mừng trở lại'}</h1>
      <p class="auth-intro">
        <c:choose>
          <c:when test="${signUp}">Đăng ký để đặt mua xe và theo dõi hóa đơn tại LuxeMotor.</c:when>
          <c:otherwise>Đăng nhập để quản lý hóa đơn và trao đổi cùng showroom.</c:otherwise>
        </c:choose>
      </p>
      <c:if test="${param.registered == '1'}">
        <p class="notice" role="status">Đã tạo tài khoản thành công. Vui lòng đăng nhập để tiếp tục.</p>
      </c:if>
      <c:if test="${param.reset == '1'}">
        <p class="notice" role="status">Đã đổi mật khẩu. Hãy đăng nhập bằng mật khẩu mới.</p>
      </c:if>
      <c:if test="${not empty error}">
        <p class="notice" role="alert"><c:out value="${error}"/></p>
      </c:if>
      <form class="form auth-form ${signUp ? 'register-form' : ''}" action="${base}/${signUp ? 'register' : 'login'}" method="post">
        <input type="hidden" name="token" value="${sessionScope.token}">
        <input type="hidden" name="vehicle" value="${fn:escapeXml(param.vehicle)}">
        <input type="hidden" name="variant" value="${fn:escapeXml(param.variant)}">
        <c:choose>
          <c:when test="${signUp}">
            <label>Họ và tên
              <input name="full_name" autocomplete="name" maxlength="100" placeholder="Nguyễn Văn A" required value="${fn:escapeXml(param.full_name)}">
            </label>
            <label>Số điện thoại
              <input name="phone" type="tel" pattern="[+]?[0-9]{9,14}" placeholder="09xxxxxxxx" required value="${fn:escapeXml(param.phone)}">
            </label>
            <label class="full-span">Email
              <input name="email" type="email" autocomplete="email" maxlength="120" placeholder="ten@email.com" required value="${fn:escapeXml(param.email)}">
            </label>
            <label class="full-span">Mật khẩu
              <span class="password-field">
                <input id="authPassword" name="password" type="password" autocomplete="new-password" minlength="6" maxlength="72" placeholder="Tối thiểu 6 ký tự" required>
                <button type="button" class="password-eye" data-password-toggle="authPassword" aria-label="Hiện hoặc ẩn mật khẩu">
                  <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12Z"/><circle cx="12" cy="12" r="3"/></svg>
                </button>
              </span>
            </label>
            <label class="full-span">Địa chỉ
              <input name="address" autocomplete="street-address" maxlength="255" placeholder="Số nhà, đường, quận/huyện, tỉnh/thành" required value="${fn:escapeXml(param.address)}">
            </label>
          </c:when>
          <c:otherwise>
            <label>Email
              <input name="email" type="email" autocomplete="email" maxlength="120" placeholder="ten@email.com" required value="${fn:escapeXml(param.email)}">
            </label>
            <label>Mật khẩu
              <span class="password-field">
                <input id="authPassword" name="password" type="password" autocomplete="current-password" minlength="6" maxlength="72" placeholder="Nhập mật khẩu" required>
                <button type="button" class="password-eye" data-password-toggle="authPassword" aria-label="Hiện hoặc ẩn mật khẩu">
                  <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true"><path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12Z"/><circle cx="12" cy="12" r="3"/></svg>
                </button>
              </span>
            </label>
            <div class="auth-helper-row">
              <a class="quiet" href="${base}/forgot">Quên mật khẩu?</a>
            </div>
          </c:otherwise>
        </c:choose>
        <button class="auth-submit" type="submit">${signUp ? 'Tạo tài khoản' : 'Đăng nhập'}</button>
      </form>
      <div class="auth-divider"><span>hoặc</span></div>
      <div class="auth-google-box">
        <c:choose>
          <c:when test="${not empty googleClientId}">
            <script src="https://accounts.google.com/gsi/client" async defer></script>
            <div id="g_id_onload" data-client_id="${fn:escapeXml(googleClientId)}" data-callback="handleLuxeGoogle" data-nonce="${fn:escapeXml(sessionScope.googleNonce)}" data-auto_prompt="false"></div>
            <div class="g_id_signin" data-type="standard" data-theme="outline" data-size="large" data-shape="rectangular" data-text="continue_with" data-logo_alignment="left" data-width="380"></div>
            <form id="google-login-form" method="post" action="${base}/google">
              <input type="hidden" name="token" value="${sessionScope.token}">
              <input type="hidden" name="credential">
            </form>
          </c:when>
          <c:otherwise>
            <button type="button" class="google-btn-styled" disabled>
              <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true"><path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92a5.06 5.06 0 0 1-2.2 3.32v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.1Z"/><path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23Z"/><path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62Z"/><path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53Z"/></svg>
              <span>Đăng nhập bằng Google (chờ cấu hình Client ID)</span>
            </button>
          </c:otherwise>
        </c:choose>
      </div>
      <p class="auth-switch">
        <c:choose>
          <c:when test="${signUp}">Đã có tài khoản? <a href="${base}/login?vehicle=${fn:escapeXml(param.vehicle)}&amp;variant=${fn:escapeXml(param.variant)}">Đăng nhập</a></c:when>
          <c:otherwise>Chưa có tài khoản? <a href="${base}/register?vehicle=${fn:escapeXml(param.vehicle)}&amp;variant=${fn:escapeXml(param.variant)}">Đăng ký ngay</a></c:otherwise>
        </c:choose>
      </p>
    </div>
  </div>
</section>
<jsp:include page="footer.jsp"/>
