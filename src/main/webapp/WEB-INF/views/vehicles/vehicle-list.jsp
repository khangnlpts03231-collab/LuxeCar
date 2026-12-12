<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Trịnh Quốc Anh. -->
<jsp:include page="../header.jsp"><jsp:param name="title" value="Quản lý xe"/></jsp:include>
<section class="wrap manage">
<div class="manage-heading"><div><p class="eyebrow">BỘ SƯU TẬP LUXEMOTOR</p><h1>Xe và kho hàng</h1><p>Mỗi mẫu xe là một câu chuyện. Quản lý nội dung, hình ảnh và từng màu hoàn thiện.</p></div><a class="btn" href="${base}/manager/vehicles/add">+ Thêm mẫu xe</a></div>
<c:if test="${param.saved=='1'}"><p class="notice" role="status">Đã cập nhật xe. Xe có hóa đơn được ngừng bán để giữ lịch sử.</p></c:if>
<form class="manage-filters" method="get" action="${base}/manager/vehicles">
<label>Tên xe / hãng<input name="q" value="${fn:escapeXml(param.q)}" placeholder="Tìm mẫu xe"></label>
<label>Danh mục<select name="category"><option value="">Tất cả</option><c:forEach var="item" items="${categories}"><option value="${item.id}" ${param.category==item.id?'selected':''}><c:out value="${item.name}"/></option></c:forEach></select></label>
<label>Hãng xe<select name="brand"><option value="">Tất cả</option><c:forEach var="item" items="${brands}"><option value="${item.id}" ${param.brand==item.id?'selected':''}><c:out value="${item.name}"/></option></c:forEach></select></label>
<label>Trạng thái<select name="status"><option value="">Tất cả</option><option value="1" ${param.status=='1'?'selected':''}>Đang trưng bày</option><option value="0" ${param.status=='0'?'selected':''}>Ngừng trưng bày</option></select></label>
<button>Tìm kiếm</button><a class="quiet" href="${base}/manager/vehicles">Xóa bộ lọc</a>
</form>
<div class="manage-table panel"><div class="table-title"><h2>Danh sách mẫu xe</h2><span>${pager.total} kết quả · 10 mẫu/trang</span></div>
<table><thead><tr><th>Mẫu xe</th><th>Danh mục</th><th>Tổng tồn</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>
<c:forEach var="item" items="${vehicles}"><tr>
<td><div class="vehicle-cell"><c:if test="${not empty item.imageKey}"><img src="${base}/${fn:escapeXml(item.imageKey)}-1.${fn:startsWith(item.imageKey,'media/')?'png':'webp'}" alt="${fn:escapeXml(item.name)}" loading="lazy"></c:if><div><small><c:out value="${item.brandName}"/></small><strong><c:out value="${item.name}"/></strong><small>#${item.id}</small></div></div></td>
<td><c:out value="${item.categoryName}"/></td><td>${item.stockQuantity} xe</td><td><span class="status-pill ${item.active?'is-active':'is-muted'}">${item.active?'Trưng bày':'Đã ẩn'}</span></td>
<td><div class="row-actions"><a href="${base}/manager/vehicles/edit?id=${item.id}">Chỉnh sửa</a><c:choose><c:when test="${item.active}"><form method="post" action="${base}/manager/vehicles/toggle"><input type="hidden" name="token" value="${sessionScope.token}"><input type="hidden" name="id" value="${item.id}"><input type="hidden" name="active" value="0"><button class="text">Ẩn xe</button></form><form method="post" action="${base}/manager/vehicles/delete" data-confirm="Xe chưa có giao dịch sẽ được xóa; xe đã có hóa đơn sẽ ngừng trưng bày. Tiếp tục?"><input type="hidden" name="token" value="${sessionScope.token}"><input type="hidden" name="id" value="${item.id}"><button class="text danger">Xóa / ẩn</button></form></c:when><c:otherwise><form method="post" action="${base}/manager/vehicles/toggle"><input type="hidden" name="token" value="${sessionScope.token}"><input type="hidden" name="id" value="${item.id}"><input type="hidden" name="active" value="1"><button class="text">Hiện xe</button></form></c:otherwise></c:choose></div></td></tr></c:forEach>
<c:if test="${empty vehicles}"><tr><td colspan="5" class="empty-state">Không có xe phù hợp. Thử thay đổi bộ lọc hoặc thêm mẫu xe mới.</td></tr></c:if>
</tbody></table><jsp:include page="../pagination.jsp"/></div>
</section>
<jsp:include page="../footer.jsp"/>
