<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Trần Ngọc Diễm Huyền. -->
<jsp:include page="header.jsp">
  <jsp:param name="title" value="Hồ sơ cá nhân"/>
</jsp:include>
<section class="wrap work profile">
  <p class="eyebrow">KHÔNG GIAN CỦA BẠN</p>
  <h1>Hồ sơ cá nhân</h1>
  <c:if test="${param.saved=='1'}">
    <p class="notice">Đã lưu hồ sơ cá nhân.</p>
  </c:if>
  <c:if test="${param.passwordChanged=='1'}">
    <p class="notice">Đã thay đổi mật khẩu.</p>
  </c:if>
  <c:if test="${not empty error}">
    <p class="notice" role="alert">
      <c:out value="${error}"/>
    </p>
  </c:if>
  <div class="profile-grid">
    <div class="panel">
      <div class="profile-head">
        <div class="profile-avatar-lg">
          <c:choose>
            <c:when test="${not empty profile.avatar}">
              <img src="${base}/${fn:escapeXml(profile.avatar)}" alt="Ảnh đại diện của ${fn:escapeXml(profile.fullName)}">
            </c:when>
            <c:otherwise>
              <span><c:out value="${fn:substring(profile.fullName, 0, 1)}"/></span>
            </c:otherwise>
          </c:choose>
        </div>
        <div>
          <h2><c:out value="${profile.fullName}"/></h2>
          <p class="form-help">
            ${user.role=='manager'?'Quản lý showroom':user.role=='employee'?'Nhân viên tư vấn':'Khách hàng thành viên'} · <c:out value="${profile.email}"/>
          </p>
        </div>
      </div>
      <c:if test="${not empty profile.bio}">
        <p class="profile-bio-preview"><c:out value="${profile.bio}"/></p>
      </c:if>
      <form class="form" method="post" action="${base}${profilePath}" enctype="multipart/form-data">
        <input type="hidden" name="token" value="${sessionScope.token}">
        <input type="hidden" name="action" value="profile">
        <label>Ảnh đại diện (PNG hoặc JPG, tối đa 5 MB)
          <input name="avatar_file" type="file" accept="image/png,image/jpeg">
        </label>
        <c:if test="${not empty profile.avatar}">
          <label class="checkbox-inline">
            <input type="checkbox" name="remove_avatar" value="1">
            Gỡ ảnh đại diện hiện tại
          </label>
        </c:if>
        <label>Email đăng nhập
          <input value="${fn:escapeXml(profile.email)}" readonly>
        </label>
        <label>Họ và tên
          <input name="full_name" maxlength="100" required value="${fn:escapeXml(profile.fullName)}">
        </label>
        <label>Số điện thoại
          <input name="phone" type="tel" pattern="[+]?[0-9]{9,14}" required value="${fn:escapeXml(profile.phone)}">
        </label>
        <c:if test="${user.role=='customer'}">
          <label>Địa chỉ
            <input name="address" maxlength="255" required value="${fn:escapeXml(profile.address)}">
          </label>
        </c:if>
        <label>Tiểu sử
          <textarea name="bio" rows="4" maxlength="500" placeholder="Giới thiệu ngắn về bản thân, kinh nghiệm tư vấn hoặc sở thích dòng xe..."><c:out value="${profile.bio}"/></textarea>
        </label>
        <button>Lưu hồ sơ</button>
      </form>
    </div>
    <div class="panel">
      <h2>${hasPassword?'Đổi mật khẩu':'Đặt mật khẩu đăng nhập'}</h2>
      <p class="form-help">${hasPassword?'Xác nhận mật khẩu hiện tại trước khi thay đổi.':'Tài khoản Google có thể đặt thêm mật khẩu trong vòng 10 phút sau khi đăng nhập Google.'}</p>
      <form class="form" method="post" action="${base}${profilePath}">
        <input type="hidden" name="token" value="${sessionScope.token}">
        <input type="hidden" name="action" value="password">
        <c:if test="${hasPassword}">
          <label>Mật khẩu hiện tại
            <input name="current_password" type="password" autocomplete="current-password" required maxlength="72">
          </label>
        </c:if>
        <label>Mật khẩu mới
          <input name="password" type="password" autocomplete="new-password" minlength="6" maxlength="72" required>
        </label>
        <label>Nhập lại mật khẩu mới
          <input name="confirm" type="password" autocomplete="new-password" minlength="6" maxlength="72" required>
        </label>
        <button>Lưu mật khẩu mới</button>
      </form>
    </div>
  </div>
</section>
<jsp:include page="footer.jsp"/>
