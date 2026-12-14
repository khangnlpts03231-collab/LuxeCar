<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Trần Ngọc Diễm Huyền. -->
<jsp:include page="../header.jsp"><jsp:param name="title" value="Thông tin nhân viên"/></jsp:include>
<section class="wrap manage">
  <a class="back" href="${base}/manager/staff">← Danh sách nhân viên</a>
  <div class="manage-heading"><div><p class="eyebrow">HỒ SƠ NHÂN SỰ</p><h1>${staff.id==0?'Thêm nhân viên':'Chỉnh sửa nhân viên'}</h1><p>Quyền nhân viên được hệ thống gán sẵn.</p></div></div>
  <c:if test="${not empty error}"><p class="notice" role="alert"><c:out value="${error}"/></p></c:if>
  <form class="form panel manage-form" method="post" action="${base}/manager/staff/${staff.id==0?'add':'edit'}">
    <input type="hidden" name="token" value="${sessionScope.token}"><input type="hidden" name="id" value="${staff.id}">
    <div class="field-pair"><label>Họ và tên<input name="full_name" maxlength="100" required autocomplete="name" value="${fn:escapeXml(staff.fullName)}"></label><label>Email<input name="email" type="email" maxlength="120" required autocomplete="off" value="${fn:escapeXml(staff.email)}"></label></div>
    <div class="field-pair"><label>Số điện thoại<input name="phone" type="tel" pattern="[+]?[0-9]{9,14}" required value="${fn:escapeXml(staff.phone)}"></label><label>Mật khẩu ${staff.id==0?'':'(để trống để giữ nguyên)'}<input name="password" type="password" minlength="6" maxlength="72" autocomplete="new-password" ${staff.id==0?'required':''}></label></div>
    <label class="check"><input type="checkbox" name="active" ${staff.active?'checked':''}> Cho phép tài khoản hoạt động</label>
    <div class="form-actions"><button type="submit">${staff.id==0?'Thêm nhân viên':'Lưu thay đổi'}</button><a class="quiet" href="${base}/manager/staff">Hủy</a></div>
  </form>
</section>
<jsp:include page="../footer.jsp"/>
