<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Trịnh Quốc Anh. -->
<jsp:include page="header.jsp"><jsp:param name="title" value="Doanh thu và vận hành"/></jsp:include>
<section class="wrap manage reports-page" data-reports data-today="${reportToday}">
<div class="manage-heading"><div><p class="eyebrow">LUXEMOTOR · HIỆU QUẢ SHOWROOM</p><h1>Doanh thu &amp; vận hành</h1><p>Theo dõi dòng tiền, tiến độ bán xe và hiệu quả đội ngũ trong một khoảng thời gian.</p></div><span class="page-stamp">Dữ liệu từ hóa đơn thực tế</span></div>
<form class="panel report-filter" action="${base}/manager/reports" method="get" data-report-filter><div class="date-presets"><button type="button" data-period="month">Tháng này</button><button type="button" data-period="30">30 ngày qua</button><button type="button" data-period="year">Năm nay</button></div><label>Từ ngày<input type="date" name="from" required value="${reportFrom}"></label><label>Đến hết ngày<input type="date" name="to" required value="${reportTo}"></label><button type="submit">Xem thống kê ↗</button></form>
<section class="panel chart-card lab6-revenue" aria-labelledby="revenue-title">
  <p class="eyebrow">DOANH THU BÁN XE</p>
  <div class="table-title"><h2 id="revenue-title">Doanh thu theo ngày</h2><span>${completedBills} hóa đơn hoàn tất</span></div>
  <p class="amount-large" title="<fmt:formatNumber value='${totalRevenue}'/> ₫"><c:out value="${totalRevenueShort}"/></p>
  <p class="chart-note">Chỉ tính xe đã bàn giao và đã tất toán. Doanh thu là tổng giá chốt trên hóa đơn; lọc theo ngày lập, lấy đến hết ngày kết thúc. Tiền cọc và khoản hoàn được theo dõi riêng bên dưới.</p>
  <div class="chart-scroll" data-revenue-chart aria-label="Biểu đồ cột doanh thu bán xe theo ngày"></div>
  <div class="revenue-table-scroll">
    <table><thead><tr><th>Ngày lập hóa đơn</th><th>Số hóa đơn hoàn tất</th><th>Doanh thu</th></tr></thead><tbody>
      <c:forEach var="r" items="${revenues}">
        <tr data-revenue-day data-date="${r.revenueDate}" data-bills="${r.totalBills}" data-revenue="${r.totalRevenue}">
          <td><fmt:formatDate value="${r.revenueDate}" pattern="dd/MM/yyyy"/></td><td>${r.totalBills}</td><td><fmt:formatNumber value="${r.totalRevenue}"/> ₫</td>
        </tr>
      </c:forEach>
      <c:if test="${empty revenues}"><tr><td colspan="3" class="empty-state">Chưa có hóa đơn đã bàn giao và tất toán trong khoảng ngày này.</td></tr></c:if>
    </tbody><tfoot><tr><th>Tổng cộng</th><td>${completedBills}</td><td><strong><fmt:formatNumber value="${totalRevenue}"/> ₫</strong></td></tr></tfoot></table>
  </div>
</section>
<div class="report-kpis">
<article class="kpi kpi-primary" title="<fmt:formatNumber value='${totals.collected}'/> ₫"><span>Đã thực thu trong kỳ</span><strong><c:out value="${totals.collectedShort}"/></strong><small>Tiền cọc + khoản tất toán đã xác nhận</small></article>
<article class="kpi" title="<fmt:formatNumber value='${totals.net}'/> ₫"><span>Thực thu sau hoàn</span><strong><c:out value="${totals.netShort}"/></strong><small>Thực thu trừ khoản đã hoàn trong kỳ</small></article>
<article class="kpi" title="<fmt:formatNumber value='${totals.refunded}'/> ₫"><span>Đã hoàn cho khách</span><strong><c:out value="${totals.refundedShort}"/></strong><small>${totals.refundCount} hồ sơ đã chốt hoàn tiền</small></article>
<article class="kpi" title="<fmt:formatNumber value='${totals.outstanding}'/> ₫"><span>Còn phải thu</span><strong><c:out value="${totals.outstandingShort}"/></strong><small>Các đơn lập trong kỳ, chưa hủy</small></article>
<article class="kpi"><span>Hóa đơn lập trong kỳ</span><strong>${totals.orders}</strong><small>${totals.cancelled} đơn đã hủy</small></article>
<article class="kpi"><span>Đã bàn giao</span><strong>${totals.delivered}</strong><small>Trạng thái hiện tại của đơn lập trong kỳ</small></article>
<article class="kpi" title="<fmt:formatNumber value='${totals.orderValue}'/> ₫"><span>Giá trị đơn còn hiệu lực</span><strong><c:out value="${totals.orderValueShort}"/></strong><small>Tổng giá bán, không tính đơn đã hủy</small></article>
<article class="kpi" title="<fmt:formatNumber value='${totals.averageOrder}' maxFractionDigits='0'/> ₫"><span>Giá trị đơn trung bình</span><strong><c:out value="${totals.averageOrderShort}"/></strong><small>Trên hóa đơn chưa hủy trong kỳ</small></article>
</div>
<div class="report-charts"><article class="panel chart-card"><div class="table-title"><div><p class="eyebrow">DÒNG TIỀN THEO THÁNG</p><h2>Thu và hoàn tiền</h2></div><div class="chart-legend"><span><i class="legend-dot gold"></i>Thực thu</span><span><i class="legend-dot rust"></i>Đã hoàn</span></div></div><div class="chart-scroll" data-bar-chart aria-label="Biểu đồ cột tiền thu và hoàn theo tháng"></div><p class="chart-note">Tính theo ngày xác nhận thu hoặc hoàn tiền, gồm cả giao dịch của đơn lập trước kỳ.</p>
<details class="chart-data"><summary>Xem số liệu theo tháng</summary><table><thead><tr><th>Tháng</th><th>Đã thu</th><th>Đã hoàn</th></tr></thead><tbody><c:forEach var="m" items="${monthly}"><tr data-bar-month data-label="${m.label}" data-collected="${m.collected}" data-refunded="${m.refunded}"><td>${m.label}</td><td><fmt:formatNumber value="${m.collected}"/> ₫</td><td><fmt:formatNumber value="${m.refunded}"/> ₫</td></tr></c:forEach></tbody></table></details></article>
<article class="panel chart-card"><p class="eyebrow">TIẾN ĐỘ ĐƠN HÀNG</p><h2>Cơ cấu hóa đơn</h2><div class="donut-chart" data-donut-chart aria-label="Biểu đồ tròn trạng thái hóa đơn"></div><ul class="donut-legend"><c:forEach var="st" items="${statuses}" varStatus="loop"><li data-donut-item data-label="${st.label}" data-value="${st.value}" data-index="${loop.index}"><span><i class="legend-dot tone-${loop.index}"></i>${st.label}</span><strong>${st.value}</strong><small data-percent></small></li></c:forEach></ul><p class="chart-note">Đơn lập trong khoảng ngày đã chọn, theo trạng thái hiện tại.</p></article></div>
<div class="report-tables"><article class="panel manage-table">
<div class="table-title"><h2>Top 5 xe bán chạy</h2><span>Đã bàn giao và tất toán</span></div>
<table><thead><tr><th>Hạng</th><th>Mẫu xe</th><th>Số xe đã bán</th><th>Doanh thu</th></tr></thead><tbody>
<c:forEach var="v" items="${bestSellingVehicles}" varStatus="rank"><tr><td>${rank.count}</td><td><strong><c:out value="${v.vehicleName}"/></strong><small><c:out value="${v.brandName}"/></small></td><td>${v.totalQuantitySold}</td><td><fmt:formatNumber value="${v.totalRevenue}"/> ₫</td></tr></c:forEach>
<c:if test="${empty bestSellingVehicles}"><tr><td colspan="4" class="empty-state">Chưa có xe bán hoàn tất trong kỳ.</td></tr></c:if>
</tbody></table><p class="chart-note">Gộp các màu của cùng mẫu xe. Xếp giảm dần theo số xe đã bán; bằng số lượng thì so doanh thu, sau đó mã xe. Mỗi hóa đơn hiện mua 1 xe.</p></article>
<article class="panel manage-table"><div class="table-title"><h2>Hiệu quả nhân viên</h2><span>Theo người phụ trách hóa đơn</span></div><table><thead><tr><th>Nhân viên</th><th>Đơn</th><th>Đã giao</th><th>Giá trị chưa hủy</th></tr></thead><tbody><c:forEach var="e" items="${workloads}"><tr><td><strong><c:out value="${e.fullName}"/></strong></td><td>${e.orders}</td><td>${e.delivered}</td><td><fmt:formatNumber value="${e.orderValue}"/> ₫</td></tr></c:forEach></tbody></table></article></div>
<div class="report-footnote"><p><strong>${totals.stock} xe</strong> đang còn tồn bán được tại showroom · Số tồn hiện tại, không phụ thuộc khoảng ngày.</p><div><span>Thực thu theo hình thức:</span><c:forEach var="c" items="${channels}"><span>${c.channel=='cash'?'Tiền mặt':'Chuyển khoản'} <strong><fmt:formatNumber value="${c.amount}"/> ₫</strong></span></c:forEach></div><p>Thực thu là tiền đã xác nhận nhận được. Giá trị đơn là giá bán trên hóa đơn; hai chỉ số này không phải lợi nhuận.</p></div>
</section><script src="${base}/assets/reports.js?v=lab6-01" defer></script><jsp:include page="footer.jsp"/>
