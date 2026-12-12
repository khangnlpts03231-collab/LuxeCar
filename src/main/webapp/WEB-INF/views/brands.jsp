<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Nguyễn Quang Khải. -->
<jsp:include page="header.jsp"><jsp:param name="title" value="Quản lý hãng xe"/></jsp:include>
<section class="wrap manage">
<div class="manage-heading"><div><p class="eyebrow">DẤU ẤN THƯƠNG HIỆU</p><h1>Quản lý hãng xe</h1><p>Cập nhật thông tin hãng và khả năng trưng bày trên showroom.</p></div></div>
<c:if test="${param.saved=='1'}"><p class="notice" role="status">Đã cập nhật hãng xe.</p></c:if>
<c:if test="${not empty error}"><p class="notice" role="alert"><c:out value="${error}"/></p></c:if>
<div class="manage-split">
<form class="form panel" method="post" action="${base}/manager/brands/${editingBrand.id==0?'add':'edit'}">
<h2>${editingBrand.id==0?'Thêm hãng xe':'Sửa hãng xe'}</h2>
<input type="hidden" name="token" value="${sessionScope.token}"><input type="hidden" name="id" value="${editingBrand.id}">
<label>Tên hãng<input name="name" maxlength="100" required value="${fn:escapeXml(editingBrand.name)}"></label>
<label>Quốc gia<input name="country" maxlength="80" value="${fn:escapeXml(editingBrand.country)}"></label>
<label>Mô tả<textarea name="description" maxlength="255" rows="4"><c:out value="${editingBrand.description}"/></textarea></label>
<label class="check"><input type="checkbox" name="active" ${editingBrand.active?'checked':''}> Đang trưng bày</label>
<div class="form-actions"><button>Lưu hãng xe</button><a class="quiet" href="${base}/manager/brands">Làm mới</a></div>
</form>
<div class="manage-table panel"><h2>Danh sách hãng</h2><table><thead><tr><th>Hãng xe</th><th>Quốc gia</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>
<c:forEach var="item" items="${brands}"><tr><td><strong><c:out value="${item.name}"/></strong><small><c:out value="${item.description}"/></small></td><td><c:out value="${item.country}"/></td><td><span class="status-pill ${item.active?'is-active':'is-muted'}">${item.active?'Trưng bày':'Đã ẩn'}</span></td><td><div class="row-actions"><a href="${base}/manager/brands?edit=${item.id}">Sửa</a><form method="post" action="${base}/manager/brands/delete" data-confirm="Hãng đang có xe sẽ được ẩn, không xóa liên kết. Tiếp tục?"><input type="hidden" name="token" value="${sessionScope.token}"><input type="hidden" name="id" value="${item.id}"><button class="text danger">Xóa / ẩn</button></form></div></td></tr></c:forEach>
</tbody></table></div></div>
</section>
<jsp:include page="footer.jsp"/>
