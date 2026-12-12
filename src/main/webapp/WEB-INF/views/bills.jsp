<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Nguyễn Quang Khải. -->
<jsp:include page="header.jsp"><jsp:param name="title" value="Hóa đơn và thanh toán"/></jsp:include>
<section class="wrap manage ledger-page">
<div class="manage-heading"><div><p class="eyebrow">LUXEMOTOR · VẬN HÀNH SHOWROOM</p><h1>${queue?'Duyệt hoàn tiền':payments?'Quản lý thanh toán':user.role=='customer'?'Hóa đơn của tôi':'Quản lý hóa đơn'}</h1><p>${payments?'Đối chiếu từng khoản thu, theo dõi cọc và phần còn lại.':queue?'Kiểm tra hồ sơ, bồi thường và số tiền hoàn cho khách.':'Tìm đúng giao dịch, theo dõi người phụ trách và tiến độ bàn giao.'}</p></div><span class="page-stamp">${queue?'Hồ sơ hoàn tiền':payments?'Đối chiếu thu tiền':'Hồ sơ mua xe'}</span></div>
<c:if test="${param.assigned=='1'}"><p class="notice" role="status">Đã cập nhật nhân viên phụ trách hóa đơn.</p></c:if>
<c:choose><c:when test="${queue}">
<div class="panel manage-table"><div class="table-title"><h2>Danh sách hồ sơ</h2><span>Giữ đầy đủ lịch sử xử lý</span></div>
<table><thead><tr><th>Hồ sơ</th><th>Khách hàng · Xe</th><th>Đã thu / Bồi thường</th><th>Hoàn tiền</th><th>Trạng thái</th><th></th></tr></thead><tbody>
<c:forEach var="f" items="${reviews}"><tr><td>#${f.id}<small>LM-${f.paymentBillId}</small></td><td><strong><c:out value="${f.customerName}"/></strong><small><c:out value="${f.vehicle}"/></small></td><td><fmt:formatNumber value="${f.receivedAmount}"/> ₫<small>Bồi thường: <fmt:formatNumber value="${f.compensation}"/> ₫</small></td><td><fmt:formatNumber value="${f.refundAmount}"/> ₫</td><td><span class="state-tag"><c:out value="${f.statusLabel}"/></span></td><td><a class="action-link" href="${base}/manager/refunds?id=${f.paymentBillId}">Xem hồ sơ ↗</a></td></tr></c:forEach>
<c:if test="${empty reviews}"><tr><td colspan="6" class="empty-state">Chưa có hồ sơ hoàn tiền.</td></tr></c:if></tbody></table></div>
</c:when><c:otherwise>
<c:if test="${payments}"><nav class="ledger-tabs" aria-label="Nhóm thanh toán">
<c:forTokens var="t" items="all,notified,pending,deposit,paid" delims=","><c:url var="tabUrl" value="${listPath}"><c:param name="tab" value="${t}"/><c:param name="q" value="${param.q}"/><c:param name="status" value="${param.status}"/><c:param name="channel" value="${param.channel}"/><c:param name="employee" value="${param.employee}"/><c:param name="from" value="${param.from}"/><c:param name="to" value="${param.to}"/></c:url><a href="${fn:escapeXml(tabUrl)}" aria-current="${tab==t?'page':'false'}">${t=='all'?'Tất cả':t=='notified'?'Khách báo chuyển khoản':t=='pending'?'Chưa thu tiền':t=='deposit'?'Đã thu cọc':'Đã tất toán'}</a></c:forTokens>
</nav></c:if>
<div class="ledger-metrics"><div><span>Kết quả tra cứu</span><strong>${totals.total}</strong><small>hóa đơn phù hợp</small></div><div><span>Đã thực thu</span><strong class="money"><fmt:formatNumber value="${totals.collected}"/> <i>₫</i></strong><small>của các hóa đơn tìm được</small></div><div><span>Còn phải thu</span><strong class="money"><fmt:formatNumber value="${totals.balance}"/> <i>₫</i></strong><small>không tính hóa đơn đã hủy</small></div><div class="metric-attention"><span>Chờ đối chiếu</span><strong>${totals.notified}</strong><small>khách đã báo chuyển khoản</small></div></div>
<form class="panel search-panel" method="get" action="${base}${listPath}">
<c:if test="${payments}"><input type="hidden" name="tab" value="${tab}"></c:if>
<div class="search-primary"><label><span>Tìm nhanh hóa đơn</span><input type="search" name="q" maxlength="100" value="${fn:escapeXml(param.q)}" placeholder="Mã LM, tên khách, SĐT, CCCD hoặc tên xe…"></label><button type="submit">Tìm hóa đơn <span aria-hidden="true">↗</span></button><a class="reset-search" href="${base}${listPath}">Xóa bộ lọc</a></div>
<div class="search-options"><label>Tiến độ bàn giao<select name="status"><option value="">Tất cả trạng thái</option><c:forTokens var="st" items="processing,delivering,delivered,cancelled" delims=","><option value="${st}" ${param.status==st?'selected':''}>${st=='processing'?'Đang xử lý':st=='delivering'?'Đang bàn giao':st=='delivered'?'Đã bàn giao':'Đã hủy'}</option></c:forTokens></select></label>
<c:if test="${not payments}"><label>Thanh toán<select name="pay"><option value="all">Tất cả khoản thu</option><option value="pending" ${param.pay=='pending'?'selected':''}>Chưa thu tiền</option><option value="deposit" ${param.pay=='deposit'?'selected':''}>Đã thu cọc</option><option value="paid" ${param.pay=='paid'?'selected':''}>Đã tất toán</option><option value="notified" ${param.pay=='notified'?'selected':''}>Khách báo chuyển khoản</option></select></label></c:if>
<c:if test="${payments}"><label>Hình thức khách chọn<select name="channel"><option value="">Tất cả hình thức</option><option value="qr" ${param.channel=='qr'?'selected':''}>Chuyển khoản / QR</option><option value="cash" ${param.channel=='cash'?'selected':''}>Tiền mặt</option></select></label></c:if>
<label>Ngày lập từ<input type="date" name="from" value="${fn:escapeXml(param.from)}"></label><label>Đến hết ngày<input type="date" name="to" value="${fn:escapeXml(param.to)}"></label>
<c:if test="${user.role=='manager'}"><label>Nhân viên phụ trách<select name="employee"><option value="">Tất cả nhân viên</option><c:forEach var="e" items="${invoiceStaff}"><option value="${e.id}" ${param.employee==e.id?'selected':''}><c:out value="${e.fullName}"/>${e.active?'':' · đã khóa'}</option></c:forEach></select></label></c:if>
</div><p class="search-caption">Kết hợp nhiều điều kiện · 10 hóa đơn mỗi trang · Khoảng ngày lọc theo ngày lập hóa đơn</p>
</form>
<div class="panel manage-table ledger-table"><div class="table-title"><h2>${payments?'Danh sách đối chiếu':'Danh sách hóa đơn'}</h2><span>${totals.total==0?0:pager.offset+1}–${pager.offset+fn:length(bills)} / ${totals.total} kết quả</span></div>
<table><thead><tr><th>Hóa đơn</th><c:if test="${user.role!='customer'}"><th>Khách hàng</th></c:if><th>Xe / Phụ trách</th><th>Tiến độ</th><th>Tình hình thu tiền</th><th></th></tr></thead><tbody>
<c:forEach var="b" items="${bills}"><tr><td><strong class="bill-code">LM-${b.id}</strong><small><fmt:formatDate value="${b.createdAt}" pattern="dd/MM/yyyy HH:mm"/></small><small>${b.paymentMode=='full'?'Trả thẳng':'Đặt cọc'}</small></td>
<c:if test="${user.role!='customer'}"><td><strong><c:out value="${b.customerName}"/></strong><small><c:out value="${b.phone}"/></small></td></c:if>
<td><strong><c:out value="${b.brand}"/> <c:out value="${b.vehicle}"/></strong><small><c:out value="${b.color}"/> · Kho: ${b.variantStock}</small><small>NV: <c:out value="${b.employeeName}"/></small>
<c:if test="${user.role=='manager' and not empty activeStaff and b.deliveryStatus!='cancelled' and b.deliveryStatus!='delivered'}">
<form class="inline-assign-form" method="post" action="${base}/manager/bills">
<input type="hidden" name="token" value="${sessionScope.token}">
<input type="hidden" name="id" value="${b.id}">
<input type="hidden" name="action" value="assign_employee">
<input type="hidden" name="return_to" value="list">
<select name="employee_id" aria-label="Phân công nhân viên cho hóa đơn LM-${b.id}">
<c:forEach var="st" items="${activeStaff}"><option value="${st.id}" ${b.employeeId==st.id?'selected':''}><c:out value="${st.fullName}"/></option></c:forEach>
</select>
<button type="submit">Giao</button>
</form>
</c:if>
</td>
<td><span class="state-tag state-${b.deliveryStatus}">${b.statusLabel}</span><small>${b.deliveryStatus=='cancelled'?'Đã hủy giao dịch':not empty b.finalAt?'Đã tất toán':not empty b.depositAt?'Đã thu cọc':'Chưa thu tiền'}</small><c:if test="${not empty b.transferNotifiedAt and empty b.finalAt and b.deliveryStatus!='cancelled'}"><span class="notice-tag">Khách báo chuyển khoản</span></c:if></td>
<td><strong><fmt:formatNumber value="${b.depositAmount+b.finalAmount}"/> ₫</strong><small>Còn: <fmt:formatNumber value="${b.deliveryStatus=='cancelled'?0:b.balance}"/> ₫</small></td>
<td><a class="action-link" href="${base}/${user.role}/bills?id=${b.id}">${payments?'Đối chiếu':'Chi tiết'} ↗</a></td></tr></c:forEach>
<c:if test="${empty bills}"><tr><td colspan="6" class="empty-state"><strong>Không có hóa đơn phù hợp</strong><br>Thử mã LM khác, kiểm tra số điện thoại hoặc mở rộng khoảng ngày.<br><a href="${base}${listPath}">Xem lại tất cả hóa đơn</a></td></tr></c:if>
</tbody></table><jsp:include page="pagination.jsp"/></div>
</c:otherwise></c:choose>
</section><jsp:include page="footer.jsp"/>
