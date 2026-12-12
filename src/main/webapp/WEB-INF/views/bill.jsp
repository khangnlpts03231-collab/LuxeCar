<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Nguyễn Lâm Phú Khang. -->
<jsp:include page="header.jsp">
  <jsp:param name="title" value="Hóa đơn mua xe"/>
</jsp:include>
<c:set var="b" value="${bill}" scope="request"/>
<c:set var="billUrl" value="${base}/${user.role}/bills"/>
<section class="wrap work bill-work">
  <div class="bill-heading noprint">
    <div>
      <p class="eyebrow">HỒ SƠ MUA XE · LM-${b.id}</p>
      <h1>${user.role=='customer'?'Hóa đơn của bạn':'Chi tiết hóa đơn'}</h1>
    </div>
    <span class="status-chip">${b.statusLabel}</span>
  </div>
  <div class="bill-toolbar noprint">
    <a class="secondary" href="${billUrl}">← Danh sách hóa đơn</a>
    <button class="secondary" type="button" data-print>In hóa đơn</button>
    <a class="secondary" href="${base}/${user.role}/invoice?id=${b.id}&amp;format=pdf">Tải PDF ↓</a>
    <a class="secondary" href="${base}/${user.role}/invoice?id=${b.id}&amp;format=docx">Tải Word ↓</a>
    <c:if test="${user.role!='manager'}">
      <a class="under-link" href="${base}/${user.role}/messages?id=${b.id}">Nhắn tin theo hóa đơn ↗</a>
    </c:if>
  </div>
  <c:if test="${blocked}">
    <p class="notice noprint">Đang yêu cầu hủy · Tạm khóa bàn giao và thu tiếp tiền trong lúc xử lý.</p>
  </c:if>
  <div class="bill-layout">
    <div>
      <jsp:include page="invoice-paper.jsp"/>
    </div>
    <aside class="bill-controls noprint">
      <div class="panel">
        <p class="eyebrow">TIẾN TRÌNH HÓA ĐƠN</p>
        <h2>${b.statusLabel}</h2>
        <p class="form-help">Nhân viên phụ trách: <strong>
            <c:out value="${b.employeeName}"/>
          </strong>
        </p>
        <c:choose>
          <c:when test="${not empty b.invoiceConfirmedAt}">
            <p>Đã xác nhận thông tin bởi <c:out value="${b.invoiceConfirmedBy}"/>.</p>
          </c:when>
          <c:otherwise>
            <p class="form-help">Nhân viên sẽ kiểm tra thông tin và trao đổi với khách trước khi chuyển sang Đang bàn giao.</p>
          </c:otherwise>
        </c:choose>
        <c:if test="${not blocked and user.role!='customer' and b.deliveryStatus=='processing'}">
          <div class="stock-check-box ${b.variantStock > 0 ? 'is-available' : 'is-empty'}">
            <span>Tồn kho hiện tại (${fn:escapeXml(b.color)})</span>
            <strong>${b.variantStock > 0 ? 'Còn ' : 'Hết xe trong kho ('}${b.variantStock}${b.variantStock > 0 ? ' xe sẵn sàng' : ' xe)'}</strong>
          </div>
          <c:choose>
            <c:when test="${b.variantStock > 0}">
              <form method="post" action="${billUrl}" data-confirm="Xác nhận duyệt hóa đơn và giữ 1 xe từ kho cho khách?">
                <input type="hidden" name="token" value="${sessionScope.token}">
                <input type="hidden" name="id" value="${b.id}">
                <input type="hidden" name="action" value="accept_invoice">
                <button>Duyệt hóa đơn &amp; giữ xe</button>
              </form>
            </c:when>
            <c:otherwise>
              <p class="notice" role="alert">Phiên bản này hiện đã hết xe trong kho nên không thể duyệt xuất xe. Hãy thông báo cho khách hàng bên dưới.</p>
            </c:otherwise>
          </c:choose>
          <details class="out-of-stock-box" ${b.variantStock == 0 ? 'open' : ''}>
            <summary>Báo hết xe cho khách hàng &amp; hủy đơn</summary>
            <p class="form-help">Hệ thống sẽ hủy đơn chưa duyệt và tự động gửi lời nhắn giải thích vào mục Nhắn tin của khách hàng.</p>
            <form class="form" method="post" action="${billUrl}" data-confirm="Gửi thông báo hết xe cho khách và hủy hóa đơn này?">
              <input type="hidden" name="token" value="${sessionScope.token}">
              <input type="hidden" name="id" value="${b.id}">
              <input type="hidden" name="action" value="out_of_stock">
              <label>Lời nhắn gửi khách hàng
                <textarea name="reason" rows="3" maxlength="255" required>Rất xin lỗi quý khách, phiên bản ${fn:escapeXml(b.vehicleLabel)} (${fn:escapeXml(b.color)}) hiện đã hết xe trong kho. Showroom rất mong được hỗ trợ quý khách chọn màu khác hoặc đặt lịch chờ đợt nhập xe kế tiếp.</textarea>
              </label>
              <button class="secondary">Gửi thông báo hết xe &amp; hủy đơn</button>
            </form>
          </details>
        </c:if>
        <c:if test="${user.role=='manager' and b.deliveryStatus!='cancelled' and b.deliveryStatus!='delivered'}">
          <div class="assign-staff-box">
            <p class="eyebrow">PHÂN CÔNG NHÂN VIÊN</p>
            <form class="form" method="post" action="${billUrl}" data-confirm="Xác nhận chuyển nhân viên phụ trách hóa đơn này?">
              <input type="hidden" name="token" value="${sessionScope.token}">
              <input type="hidden" name="id" value="${b.id}">
              <input type="hidden" name="action" value="assign_employee">
              <label>Nhân viên phụ trách mới
                <select name="employee_id" required>
                  <c:forEach var="st" items="${activeStaff}">
                    <option value="${st.id}" ${b.employeeId == st.id ? 'selected' : ''}><c:out value="${st.fullName}"/></option>
                  </c:forEach>
                </select>
              </label>
              <button class="secondary">Phân công nhân viên</button>
            </form>
          </div>
        </c:if>
        <c:if test="${not blocked and user.role!='customer' and b.deliveryStatus=='delivering' and (not empty b.depositAt or not empty b.finalAt)}">
          <form method="post" action="${billUrl}" data-confirm="Xác nhận xe đã được giao thực tế cho khách?">
            <input type="hidden" name="token" value="${sessionScope.token}">
            <input type="hidden" name="id" value="${b.id}">
            <input type="hidden" name="action" value="handover">
            <button>Xác nhận đã bàn giao xe</button>
          </form>
        </c:if>
      </div>
      <c:if test="${not blocked and b.deliveryStatus!='cancelled' and empty b.finalAt}">
        <div class="panel payment-panel">
          <p class="eyebrow">THANH TOÁN</p>
          <h2>${b.paymentMode=='deposit' and empty b.depositAt?'Khoản cọc':'Khoản còn lại'}</h2>
          <p class="amount-large">
            <fmt:formatNumber value="${due}"/> đ</p>
          <c:if test="${not empty b.transferNotifiedAt}">
            <p class="notice">Khách đã thông báo chuyển khoản. Nhân viên cần đối chiếu thực nhận.</p>
            <c:if test="${user.role!='customer'}">
              <details>
                <summary>Đối chiếu chưa nhận được tiền</summary>
                <form class="form" method="post" action="${billUrl}" data-confirm="Bạn đã kiểm tra và xác định chưa nhận được khoản tiền khách thông báo?">
                  <input type="hidden" name="token" value="${sessionScope.token}">
                  <input type="hidden" name="id" value="${b.id}">
                  <input type="hidden" name="action" value="clear_transfer">
                  <label>Kết quả đối chiếu<textarea name="reason" maxlength="255" required></textarea></label>
                  <button class="secondary">Ghi nhận chưa nhận tiền</button>
                </form>
              </details>
            </c:if>
          </c:if>
          <c:if test="${user.role=='customer' and b.requestedChannel=='qr'}">
            <img class="payment-qr" src="${base}/customer/payment-qr?id=${b.id}" alt="QR chuyển khoản cho hóa đơn LM-${b.id}">
            <dl>
              <dt>Ngân hàng</dt>
              <dd>
                <c:out value="${initParam.bankName}"/>
              </dd>
              <dt>Người nhận</dt>
              <dd>
                <c:out value="${initParam.bankOwner}"/>
              </dd>
              <dt>Số tài khoản</dt>
              <dd>
                <c:out value="${initParam.bankAccount}"/>
              </dd>
              <dt>Nội dung chuyển khoản</dt>
              <dd>
                <c:out value="${transferNote}"/>
              </dd>
            </dl>
            <p class="notice" data-sepay-poll="${base}/customer/payment-check?id=${b.id}" role="status">Đang kiểm tra thanh toán...</p>
            <p class="form-help">Quét QR điền sẵn khoản tiền và nội dung theo hóa đơn. Khi chuyển khoản thành công, hệ thống tự động đối chiếu qua SePay và cập nhật hóa đơn.</p>
            <form method="post" action="${billUrl}" data-confirm="Bạn đã chuyển đúng số tiền và nội dung cho hóa đơn này?">
              <input type="hidden" name="token" value="${sessionScope.token}">
              <input type="hidden" name="id" value="${b.id}">
              <input type="hidden" name="action" value="transfer">
              <button ${not empty b.transferNotifiedAt?'disabled':''}>Tôi đã chuyển khoản</button>
            </form>
          </c:if>
          <c:if test="${user.role=='customer' and b.requestedChannel=='cash'}">
            <p class="form-help">Thanh toán tiền mặt cho nhân viên phụ trách. Chỉ nhân viên mới xác nhận khoản thực thu.</p>
          </c:if>
          <c:if test="${user.role!='customer' and b.deliveryStatus!='processing'}">
            <form class="form" method="post" action="${billUrl}">
              <input type="hidden" name="token" value="${sessionScope.token}">
              <input type="hidden" name="id" value="${b.id}">
              <input type="hidden" name="action" value="prepare_receipt">
              <input type="hidden" name="stage" value="${b.paymentMode=='deposit' and empty b.depositAt?'deposit':'final'}">
              <label>Kênh thực nhận<select name="channel">
                  <option value="qr" ${b.requestedChannel=='qr'?'selected':''}>Chuyển khoản QR</option>
                  <option value="cash" ${b.requestedChannel=='cash'?'selected':''}>Tiền mặt</option>
                </select>
              </label>
              <button>Xác nhận khoản thu</button>
              <p class="form-help">Hai bước kiểm tra trước khi ghi nhận đã nhận tiền.</p>
            </form>
          </c:if>
        </div>
      </c:if>
      <c:if test="${not blocked and b.deliveryStatus!='cancelled' and (empty b.finalAt or user.role=='manager')}">
        <details class="panel">
          <summary>Yêu cầu hủy hóa đơn</summary>
          <p class="form-help">${empty b.depositAt and empty b.finalAt?'Chưa thu tiền: có thể chốt hủy và trả lại tồn.':'Đã thu tiền: cần xử lý hoàn tiền trước khi chốt hủy. Đơn đã tất toán chỉ quản lý được khởi tạo hủy.'}</p>
          <form class="form" method="post" action="${billUrl}">
            <input type="hidden" name="token" value="${sessionScope.token}">
            <input type="hidden" name="id" value="${b.id}">
            <input type="hidden" name="action" value="cancel">
            <label>Lý do hủy<textarea name="reason" maxlength="255" required>
              </textarea>
            </label>
            <button class="secondary">Gửi yêu cầu hủy</button>
          </form>
        </details>
      </c:if>
      <c:if test="${not empty b.depositAt or not empty b.finalAt}">
        <div class="panel">
          <h2>Khoản đã ghi nhận</h2>
          <c:if test="${not empty b.depositAt}">
            <p>Đã thu cọc: <fmt:formatNumber value="${b.depositAmount}"/> đ</p>
            <p class="form-help">
              <c:out value="${b.depositConfirmer}"/> · ${b.depositAt}</p>
          </c:if>
          <c:if test="${not empty b.finalAt}">
            <p>Đã thu đủ: <fmt:formatNumber value="${b.finalAmount}"/> đ</p>
            <p class="form-help">
              <c:out value="${b.finalConfirmer}"/> · ${b.finalAt}</p>
          </c:if>
        </div>
      </c:if>
    </aside>
  </div>
  <div class="noprint">
    <c:forEach var="f" items="${refunds}">
      <section class="panel refund-panel">
        <div class="section-intro">
          <div>
            <p class="eyebrow">HỒ SƠ HỦY / HOÀN TIỀN · #${f.id}</p>
            <h2>${f.statusLabel}</h2>
          </div>
          <span>Quản lý phụ trách #${f.managerId}</span>
        </div>
        <p>
          <strong>Lý do:</strong> <c:out value="${f.reason}"/>
        </p>
        <c:if test="${not empty f.conditionNote}">
          <p>
            <strong>Tình trạng xe:</strong> <c:out value="${f.conditionNote}"/>
          </p>
        </c:if>
        <c:if test="${not empty f.disputeNote}">
          <p class="notice">Khách yêu cầu xem xét: <c:out value="${f.disputeNote}"/>
          </p>
        </c:if>
        <div class="refund-amounts">
          <div>
            <span>Tổng tiền đã thu</span>
            <strong>
              <fmt:formatNumber value="${b.depositAmount+b.finalAmount}"/> đ</strong>
          </div>
          <div>
            <span>Bồi thường ${f.status=='review' or f.status=='waiting_return'?'đề xuất':'đã duyệt'}</span>
            <strong>
              <fmt:formatNumber value="${f.compensation}"/> đ</strong>
          </div>
          <div>
            <span>${f.status=='customer' or f.status=='approved' or f.status=='settled'?'Tiền hoàn':'Tiền hoàn đang xem xét'}</span>
            <strong>
              <fmt:formatNumber value="${f.refundAmount}"/> đ</strong>
          </div>
        </div>
        <c:if test="${not empty f.proofFile}">
          <a class="under-link" href="${billUrl}?id=${b.id}&amp;proof=${f.id}" target="_blank" rel="noopener">Xem ảnh tình trạng xe ↗</a>
        </c:if>
        <c:if test="${not empty f.receivedAt}">
          <p class="form-help">Đã ghi nhận nhận lại xe · ${f.receivedAt}. ${f.returnToStock?'Đủ điều kiện đưa lại vào tồn bán sau khi chốt hủy.':'Chưa đủ điều kiện bán lại; không tự cộng tồn bán.'}</p>
        </c:if>
        <c:if test="${user.role!='customer' and f.status=='requested'}">
          <form method="post" action="${billUrl}">
            <input type="hidden" name="token" value="${sessionScope.token}">
            <input type="hidden" name="id" value="${b.id}">
            <input type="hidden" name="refund" value="${f.id}">
            <input type="hidden" name="action" value="receive_request">
            <button>Tiếp nhận yêu cầu hủy</button>
          </form>
        </c:if>
        <c:if test="${user.role!='customer' and f.status=='waiting_return'}">
          <form class="form inspection-form" method="post" action="${billUrl}" enctype="multipart/form-data">
            <input type="hidden" name="token" value="${sessionScope.token}">
            <input type="hidden" name="id" value="${b.id}">
            <input type="hidden" name="refund" value="${f.id}">
            <input type="hidden" name="action" value="inspect">
            <label>Tình trạng xe<textarea name="condition" maxlength="255" required>
              </textarea>
            </label>
            <label>Bồi thường đề xuất (đồng)<input name="amount" type="number" min="0" required>
            </label>
            <label>Ảnh kiểm tra (tùy chọn, PNG/JPG tối đa 5 MB)<input name="proof_photo" type="file" accept="image/png,image/jpeg">
            </label>
            <label class="check">
              <input type="checkbox" name="received" required>Đã nhận lại và kiểm tra xe</label>
            <label class="check">
              <input type="checkbox" name="saleable">Xe đủ điều kiện bán lại</label>
            <button>Gửi quản lý duyệt</button>
          </form>
        </c:if>
        <c:if test="${user.role=='manager' and f.status=='review'}">
          <form class="filters" method="post" action="${billUrl}">
            <input type="hidden" name="token" value="${sessionScope.token}">
            <input type="hidden" name="id" value="${b.id}">
            <input type="hidden" name="refund" value="${f.id}">
            <label>Bồi thường chốt (đồng)<input name="amount" type="number" min="0" required value="${fn:escapeXml(f.compensation)}">
            </label>
            <button name="action" value="approve">Duyệt và gửi khách xác nhận</button>
            <button class="secondary" name="action" value="reject">Từ chối yêu cầu</button>
          </form>
          <p class="form-help">Nếu bồi thường vượt tổng tiền đã thu, cần tiếp tục thống nhất; hệ thống chưa tự tạo khoản nợ mới.</p>
        </c:if>
        <c:if test="${user.role=='customer' and f.status=='customer'}">
          <form class="form" method="post" action="${billUrl}">
            <input type="hidden" name="token" value="${sessionScope.token}">
            <input type="hidden" name="id" value="${b.id}">
            <input type="hidden" name="refund" value="${f.id}">
            <input type="hidden" name="action" value="accept_refund">
            <input type="hidden" name="proposal" value="${fn:escapeXml(f.approvedAt)}">
            <label class="check">
              <input type="checkbox" name="agree_amount" required>Tôi đã kiểm tra và đồng ý mức bồi thường cùng số tiền hoàn hiển thị.</label>
            <button>Đồng ý khoản bồi thường và tiền hoàn</button>
          </form>
          <details>
            <summary>Yêu cầu xem xét lại</summary>
            <form class="form" method="post" action="${billUrl}">
              <input type="hidden" name="token" value="${sessionScope.token}">
              <input type="hidden" name="id" value="${b.id}">
              <input type="hidden" name="refund" value="${f.id}">
              <input type="hidden" name="action" value="dispute">
              <input type="hidden" name="proposal" value="${fn:escapeXml(f.approvedAt)}">
              <label>Lý do<textarea name="reason" maxlength="255" required>
                </textarea>
              </label>
              <button class="secondary">Gửi yêu cầu xem xét lại</button>
            </form>
          </details>
        </c:if>
        <c:if test="${user.role!='customer' and f.status=='approved'}">
          <p class="notice">Khách đã đồng ý khoản bồi thường và tiền hoàn. ${f.refundAmount==0?'Không phát sinh tiền hoàn; vẫn cần chốt xử lý.':'Đối chiếu việc hoàn tiền thực tế trước khi chốt.'}</p>
          <form method="post" action="${billUrl}" data-confirm="Đã hoàn thành xử lý khoản tiền và kiểm tra điều kiện nhập lại xe?">
            <input type="hidden" name="token" value="${sessionScope.token}">
            <input type="hidden" name="id" value="${b.id}">
            <input type="hidden" name="refund" value="${f.id}">
            <input type="hidden" name="action" value="settle">
            <button>${f.refundAmount==0?'Chốt hủy không phát sinh tiền hoàn':'Xác nhận đã hoàn tiền và chốt hủy'}</button>
          </form>
        </c:if>
      </section>
    </c:forEach>
    <section class="panel history-panel">
      <h2>Lịch sử xử lý</h2>
      <c:if test="${empty history}">
        <p class="form-help">Hóa đơn cũ chưa có lịch sử trước lần nâng cấp này.</p>
      </c:if>
      <ol class="order-history">
        <c:forEach var="event" items="${history}">
          <li>
            <strong>
              <c:out value="${event.body}"/>
            </strong>
            <small>
              <c:out value="${event.actor}"/> · <c:out value="${event.at}"/>
            </small>
          </li>
        </c:forEach>
      </ol>
    </section>
  </div>
</section>
<jsp:include page="footer.jsp"/>
