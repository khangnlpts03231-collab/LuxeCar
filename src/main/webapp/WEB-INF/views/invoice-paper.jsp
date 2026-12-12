<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Nguyễn Lâm Phú Khang. -->
<article class="invoice-paper" aria-label="Hóa đơn mua xe">
  <div class="invoice-company">
    <strong>LUXEMOTOR</strong>
    <p>
      <c:out value="${initParam.contactAddress}"/>
    </p>
    <p>Liên hệ: <c:out value="${initParam.contactPhone}"/>
    </p>
  </div>
  <h2>HÓA ĐƠN MUA XE</h2>
  <p class="invoice-date">
    <c:out value="${b.dateLine}"/>
  </p>
  <p class="invoice-code">Mã hóa đơn: <strong>
      <c:out value="${draft?'BẢN XEM TRƯỚC':'LM-'}"/>
      <c:if test="${not draft}">${b.id}</c:if>
    </strong>
  </p>
  <dl class="invoice-info">
    <dt>Người mua:</dt>
    <dd data-preview="full_name">
      <c:out value="${b.customerName}"/>
    </dd>
    <dt>Số điện thoại:</dt>
    <dd data-preview="phone">
      <c:out value="${b.phone}"/>
    </dd>
    <dt>CCCD:</dt>
    <dd data-preview="cccd">
      <c:out value="${b.cccd}"/>
    </dd>
    <dt>Địa chỉ hiện tại:</dt>
    <dd data-preview="address">
      <c:out value="${b.buyerAddress}"/>
    </dd>
    <dt>Người bán:</dt>
    <dd>
      <c:out value="${b.employeeName}"/>
    </dd>
  </dl>
  <table class="invoice-table">
    <thead>
      <tr>
        <th>STT</th>
        <th>Thông tin xe</th>
        <th>SL</th>
        <th>Đơn giá</th>
        <th>Thành tiền</th>
      </tr>
    </thead>
    <tbody>
      <tr>
        <td>1</td>
        <td>
          <strong>
            <c:out value="${b.vehicleLabel}"/>
          </strong>
          <br>Màu: <c:out value="${b.color}"/>
          <br>Danh mục: <c:out value="${b.category}"/>
        </td>
        <td>1 xe</td>
        <td><fmt:formatNumber value="${b.salePrice}"/> đ</td>
        <td>
          <fmt:formatNumber value="${b.salePrice}"/> đ</td>
      </tr>
    </tbody>
  </table>
  <dl class="invoice-totals">
    <dt>Giá chốt bán:</dt>
    <dd>
      <fmt:formatNumber value="${b.salePrice}"/> đ</dd>
    <dt>Hình thức mua:</dt>
    <dd data-preview-mode>${b.paymentMode=='deposit'?'Cọc một lần rồi tất toán':'Trả thẳng'}</dd>
    <dt>Tiền cọc đăng ký:</dt>
    <dd data-preview-deposit>
      <fmt:formatNumber value="${b.expectedDeposit}"/> đ</dd>
    <dt>Đã thu:</dt>
    <dd>
      <fmt:formatNumber value="${b.depositAmount+b.finalAmount}"/> đ</dd>
    <dt>Còn phải trả:</dt>
    <dd>
      <fmt:formatNumber value="${b.deliveryStatus=='cancelled'?0:b.balance}"/> đ</dd>
  </dl>
  <p class="invoice-note">Thông tin người mua và giá bán được ghi nhận tại thời điểm lập hóa đơn. Người mua và người bán kiểm tra nội dung trước khi ký.</p>
  <div class="invoice-signatures">
    <div>
      <strong>NGƯỜI MUA</strong>
      <i>(Ký, ghi rõ họ tên)</i>
      <span data-preview="full_name">
        <c:out value="${b.customerName}"/>
      </span>
    </div>
    <div>
      <strong>NGƯỜI BÁN</strong>
      <i>(Ký, ghi rõ họ tên)</i>
      <span>
        <c:out value="${draft?'':b.employeeName}"/>
      </span>
    </div>
  </div>
</article>
