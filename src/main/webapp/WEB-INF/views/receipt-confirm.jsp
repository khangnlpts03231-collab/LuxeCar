<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Nguyễn Quang Khải. -->
<jsp:include page="header.jsp">
  <jsp:param name="title" value="Xác nhận khoản thu"/>
</jsp:include>
<section class="wrap work receipt-review">
  <p class="eyebrow">XÁC NHẬN KHOẢN THU · BƯỚC ${receipt.phase}/2</p>
  <h1>${receipt.phase==1?'Kiểm tra khoản thu':'Xác nhận đã nhận tiền'}</h1>
  <div class="panel">
    <p class="receipt-amount">
      <fmt:formatNumber value="${receipt.amount}"/> đ</p>
    <dl>
      <dt>Hóa đơn</dt>
      <dd>LM-${bill.id}</dd>
      <dt>Khách hàng</dt>
      <dd>
        <c:out value="${bill.customerName}"/>
      </dd>
      <dt>Xe</dt>
      <dd>
        <c:out value="${bill.vehicleLabel}"/> · <c:out value="${bill.color}"/>
      </dd>
      <dt>Khoản thu</dt>
      <dd>${receipt.stage=='deposit'?'Tiền cọc':'Tiền trả thẳng / tất toán'}</dd>
      <dt>Kênh thực nhận</dt>
      <dd>${receipt.channel=='qr'?'Chuyển khoản QR':'Tiền mặt'}</dd>
    </dl>
    <p class="notice">${receipt.phase==1?'Kiểm tra đúng khách, đúng hóa đơn, số tiền và kênh thực nhận trước khi tiếp tục.':'Chỉ xác nhận khi đã đối chiếu tài khoản ngân hàng hoặc đã nhận tiền mặt. Thông báo của khách không thay cho việc đối chiếu.'}</p>
    <form class="form" method="post" action="${base}/employee/bills">
      <input type="hidden" name="token" value="${sessionScope.token}">
      <input type="hidden" name="id" value="${bill.id}">
      <input type="hidden" name="confirmation" value="${receipt.key}">
      <input type="hidden" name="action" value="${receipt.phase==1?'review_receipt':'commit_receipt'}">
      <button type="submit">${receipt.phase==1?'Xác nhận thông tin, tiếp tục':'Xác nhận đã thu tiền'}</button>
      <a class="quiet" href="${base}/employee/bills?id=${bill.id}">Quay lại hóa đơn</a>
    </form>
  </div>
</section>
<jsp:include page="footer.jsp"/>
