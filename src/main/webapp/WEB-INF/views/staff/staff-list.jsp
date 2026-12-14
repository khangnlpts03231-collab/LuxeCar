<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Trần Ngọc Diễm Huyền. -->
<jsp:include page="../header.jsp"><jsp:param name="title" value="Quản lý nhân viên"/></jsp:include>
<section class="wrap manage">
  <div class="manage-heading"><div><p class="eyebrow">ĐỘI NGŨ LUXEMOTOR</p><h1>Quản lý nhân viên</h1><p>Thông tin rõ ràng. Phân quyền đúng người.</p></div><a class="btn" href="${base}/manager/staff/add">+ Thêm nhân viên</a></div>
  <c:if test="${param.saved=='1'}"><p class="notice" role="status">Đã cập nhật nhân viên.</p></c:if>
  <c:if test="${not empty error}"><p class="notice" role="alert"><c:out value="${error}"/></p></c:if>
  <form class="manage-filters" method="get" action="${base}/manager/staff">
    <label>Họ và tên<input name="q" value="${fn:escapeXml(param.q)}" placeholder="Tìm tên nhân viên"></label>
    <label>Email<input name="email" value="${fn:escapeXml(param.email)}" placeholder="Tìm email"></label>
    <label>Trạng thái<select name="status"><option value="">Tất cả</option><option value="1" ${param.status=='1'?'selected':''}>Đang hoạt động</option><option value="0" ${param.status=='0'?'selected':''}>Đã khóa</option></select></label>
    <button>Tìm kiếm</button><a class="quiet" href="${base}/manager/staff">Xóa bộ lọc</a>
  </form>
  <div class="manage-table panel"><div class="table-title"><h2>Đội ngũ nhân viên</h2><span>${pager.total} kết quả · 10 người/trang</span></div>
    <table><thead><tr><th>Nhân viên</th><th>Email</th><th>Số điện thoại</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>
    <c:forEach var="item" items="${staffList}"><tr>
      <td><strong><c:out value="${item.fullName}"/></strong><small>#${item.id}</small></td><td><c:out value="${item.email}"/></td><td><c:out value="${item.phone}"/></td>
      <td><span class="status-pill ${item.active?'is-active':'is-muted'}">${item.active?'Hoạt động':'Đã khóa'}</span></td>
      <td><div class="row-actions"><a href="${base}/manager/staff/edit?id=${item.id}">Sửa</a>
        <form method="post" action="${base}/manager/staff/update-status" data-confirm="${item.active?'Khóa tài khoản này? Nhân viên sẽ mất quyền truy cập.':'Mở lại tài khoản này?'}">
          <input type="hidden" name="token" value="${sessionScope.token}"><input type="hidden" name="id" value="${item.id}"><input type="hidden" name="active" value="${item.active?0:1}"><button class="text">${item.active?'Khóa':'Mở khóa'}</button>
        </form></div>
      </td></tr></c:forEach>
    <c:if test="${empty staffList}"><tr><td colspan="5" class="empty-state">Không có nhân viên phù hợp. Thử đổi bộ lọc.</td></tr></c:if>
    </tbody></table>
    <jsp:include page="../pagination.jsp"/>
  </div>
  <p class="form-help">Nhân viên tự bấm Quên mật khẩu ở trang đăng nhập chọn Nhân viên / quản lý để nhận mật khẩu mới qua email. Không xóa tài khoản để giữ lịch sử phụ trách hóa đơn.</p>
</section>
<jsp:include page="../footer.jsp"/>
