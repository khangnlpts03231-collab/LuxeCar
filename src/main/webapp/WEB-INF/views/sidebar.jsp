<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Trần Ngọc Diễm Huyền. -->
<aside class="portal-side">
  <details open data-work-nav>
    <summary>Menu ${user.role=='manager'?'quản lý':user.role=='employee'?'nhân viên':'khách hàng'}</summary>
    <div class="portal-identity">
      <div class="portal-avatar">
        <c:choose>
          <c:when test="${not empty user.avatar}">
            <img src="${base}/${fn:escapeXml(user.avatar)}" alt="Ảnh đại diện của ${fn:escapeXml(user.fullName)}">
          </c:when>
          <c:otherwise>
            <span><c:out value="${fn:substring(user.fullName, 0, 1)}"/></span>
          </c:otherwise>
        </c:choose>
      </div>
      <div>
        <span>${user.role=='manager'?'Quản lý':user.role=='employee'?'Nhân viên':'Khách hàng'}</span>
        <strong><c:out value="${user.fullName}"/></strong>
      </div>
    </div>
    <nav aria-label="Chức năng theo vai trò">
      <a href="${base}/${user.role}/home" aria-current="${fn:endsWith(workspacePath,'/home') ? 'page' : 'false'}">Tổng quan</a>
      <c:choose>
      <c:when test="${user.role=='customer'}">
        <a href="${base}/customer/bills" aria-current="${workspacePath == '/customer/bills' ? 'page' : 'false'}">Lịch sử mua hàng</a>
        <a href="${base}/customer/profile" aria-current="${workspacePath == '/customer/profile' ? 'page' : 'false'}">Hồ sơ cá nhân</a>
        <a href="${base}/customer/messages" aria-current="${workspacePath == '/customer/messages' ? 'page' : 'false'}">Nhắn tin</a>
      </c:when>
      <c:otherwise>
        <a href="${base}/${user.role}/bills" aria-current="${fn:endsWith(workspacePath,'/bills') ? 'page' : 'false'}">Quản lý hóa đơn</a>
        <a href="${base}/${user.role}/profile" aria-current="${fn:endsWith(workspacePath,'/profile') ? 'page' : 'false'}">Hồ sơ cá nhân</a>
        <c:if test="${user.role!='customer'}">
        <a href="${base}/${user.role}/messages" aria-current="${fn:endsWith(workspacePath,'/messages') ? 'page' : 'false'}">${user.role=='manager'?'Giám sát hội thoại':'Nhắn tin'}</a>
        </c:if>
        <c:if test="${user.role=='manager'}">
        <a href="${base}/manager/refunds" aria-current="${workspacePath == '/manager/refunds' ? 'page' : 'false'}">Duyệt hoàn tiền</a>
        <a href="${base}/manager/categories" aria-current="${workspacePath == '/manager/categories' ? 'page' : 'false'}">Danh mục</a>
        <a href="${base}/manager/brands" aria-current="${fn:startsWith(workspacePath,'/manager/brands') ? 'page' : 'false'}">Hãng xe</a>
        <a href="${base}/manager/vehicles" aria-current="${fn:startsWith(workspacePath,'/manager/vehicles') ? 'page' : 'false'}">Xe và kho hàng</a>
        <a href="${base}/manager/staff" aria-current="${fn:startsWith(workspacePath,'/manager/staff') ? 'page' : 'false'}">Nhân viên</a>
        <a href="${base}/manager/customers" aria-current="${workspacePath == '/manager/customers' ? 'page' : 'false'}">Khách hàng</a>
        <a href="${base}/manager/reports" aria-current="${workspacePath == '/manager/reports' ? 'page' : 'false'}">Thống kê báo cáo</a>
        </c:if>
      </c:otherwise>
      </c:choose>
    </nav>
  </details>
</aside>
