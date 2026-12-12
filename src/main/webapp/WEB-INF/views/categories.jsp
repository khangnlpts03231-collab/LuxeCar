<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Nguyễn Quang Khải. -->
<jsp:include page="header.jsp">
  <jsp:param name="title" value="Quản lý danh mục"/>
</jsp:include>
<section class="wrap manage">
  <a class="back" href="${base}/${user.role}/home">← Không gian của tôi</a>
  <h1>Quản lý danh mục</h1>
  <c:if test="${param.saved == '1'}">
    <p class="notice" role="status">Đã cập nhật.</p>
  </c:if>
  <div class="manage-split">
    <div class="panel">
      <h2>${empty editing?'Thêm danh mục':'Sửa danh mục'}</h2>
      <form class="form" method="post" action="${base}/manager/categories/${empty editing ? 'add' : 'edit'}">
        <input type="hidden" name="token" value="${sessionScope.token}">
        <input type="hidden" name="id" value="${empty editing ? 0 : editing.id}">
        <label>Tên danh mục<input name="name" maxlength="100" required value="${fn:escapeXml(editing.name)}">
        </label>
        <label>Mô tả<textarea name="description" maxlength="255"><c:out value="${editing.description}"/></textarea>
        </label>
        <label>Thứ tự hiển thị<input name="display_order" type="number" min="0" max="9999" required value="${empty editing ? 0 : editing.displayOrder}">
        </label>
        <label class="check">
          <input type="checkbox" name="active" ${empty editing or editing.active ? 'checked' : ''}> Đang hoạt động</label>
        <button type="submit" >Lưu danh mục</button>
        <c:if test="${not empty editing}">
          <a href="${base}/manager/categories">Hủy sửa</a>
        </c:if>
      </form>
    </div>
    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Tên danh mục</th>
            <th>Thứ tự</th>
            <th>Hiển thị</th>
            <th>Thao tác</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="x" items="${categories}">
            <tr>
              <td>
                <c:out value="${x.name}"/>
              </td>
              <td>${x.displayOrder}</td>
              <td>${x.active?'Có':'Ẩn'}</td>
              <td>
                <a class="quiet" href="${base}/manager/categories?edit=${x.id}">Sửa</a>
                <form class="inline" method="post" action="${base}/manager/categories/delete" data-confirm="Danh mục đã có xe sẽ được ẩn. Tiếp tục?">
                  <input type="hidden" name="token" value="${sessionScope.token}">
                  <input type="hidden" name="action" value="delete">
                  <input type="hidden" name="id" value="${x.id}">
                  <button class="text danger">Xóa / ẩn</button>
                </form>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </div>
</section>
<jsp:include page="footer.jsp"/>
