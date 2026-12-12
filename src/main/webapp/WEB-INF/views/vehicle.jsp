<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Hoàng Gia Khiêm. -->
<jsp:include page="header.jsp">
  <jsp:param name="title" value="${car.brand} ${car.name}"/>
</jsp:include>
<div class="vehicle-showroom" data-detail>
  <section class="vehicle-hero" id="ngoai-that" aria-labelledby="vehicle-title">
    <div class="wrap">
      <nav class="vehicle-breadcrumb" aria-label="Vị trí trang">
        <a href="${base}/catalog">Bộ sưu tập</a>
        <span>/</span>
        <c:out value="${car.brand}"/>
      </nav>
      <div class="vehicle-hero-copy">
        <p class="eyebrow">
          <c:out value="${car.brand}"/> · <c:out value="${car.category}"/>
        </p>
        <h1 id="vehicle-title" data-name>
          <c:out value="${car.name}"/>
        </h1>
        <p class="vehicle-tagline">
          <c:out value="${empty car.headline?car.specification:car.headline}"/>
        </p>
      </div>
      <div class="vehicle-stage">
        <span class="vehicle-stage-word" aria-hidden="true">
          <c:out value="${car.brand}"/>
        </span>
        <img id="studio-car" fetchpriority="high" width="1200" height="650" src="${base}/${colors[0].imageKey}-1.${fn:startsWith(colors[0].imageKey,'media/')?'png':'webp'}" alt="${fn:escapeXml(car.name)} · ${fn:escapeXml(colors[0].color)}">
        <button type="button" class="vehicle-expand" data-zoom-current aria-label="Phóng to ảnh xe">Mở rộng ảnh ↗</button>
      </div>
      <div class="vehicle-config">
        <fieldset class="vehicle-colors">
          <legend>Màu hoàn thiện · <strong data-color>
              <c:out value="${colors[0].color}"/>
            </strong>
          </legend>
          <div class="swatches">
            <c:forEach var="v" items="${colors}" varStatus="i">
              <button type="button" class="swatch" style="--paint:${fn:escapeXml(v.colorHex)}"
              data-variant="${v.id}" data-color-name="${fn:escapeXml(v.color)}" data-price="${v.salePrice}" data-year="${v.modelYear}" data-stock="${v.stockQuantity}"
              data-image="${base}/${fn:escapeXml(v.imageKey)}" data-ext="${fn:startsWith(v.imageKey,'media/')?'png':'webp'}"
              title="${fn:escapeXml(v.color)}" aria-label="${fn:escapeXml(v.color)}" aria-pressed="${i.first}">
            </button>
          </c:forEach>
        </div>
      </fieldset>
      <div class="vehicle-views" aria-label="Chọn góc nhìn">
        <button type="button" data-angle="1" aria-pressed="true">
          <span>01</span> Góc trước</button>
        <button type="button" data-angle="2" aria-pressed="false">
          <span>02</span> Góc sau</button>
      </div>
      <div class="vehicle-config-cta">
        <div class="vehicle-config-price">
          <span>Giá tham khảo</span>
          <strong data-price><c:out value="${colors[0].compactSalePrice}"/></strong>
        </div>
        <c:choose>
          <c:when test="${sessionScope.user.role=='customer'}">
            <a class="btn vehicle-quick-buy" data-buy href="${base}/customer/checkout?variant=${colors[0].id}">Mua ngay <span aria-hidden="true">↗</span></a>
          </c:when>
          <c:when test="${empty sessionScope.user}">
            <a class="btn vehicle-quick-buy" data-buy data-login href="${base}/register?vehicle=${car.id}&amp;variant=${colors[0].id}">Mua ngay <span aria-hidden="true">↗</span></a>
          </c:when>
          <c:otherwise>
            <a class="vehicle-scroll" href="#tu-van">Thông tin tư vấn <span>↓</span></a>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </div>
</section>
<nav class="vehicle-nav" aria-label="Khám phá mẫu xe">
  <div class="wrap">
    <div class="vehicle-nav-title">
      <strong><c:out value="${car.name}"/></strong>
      <span class="vehicle-nav-price" data-price><c:out value="${colors[0].compactSalePrice}"/></span>
    </div>
    <div class="vehicle-nav-links">
      <a href="#ngoai-that">Ngoại thất</a>
      <a href="#khoang-lai">${motorcycle?'Chi tiết xe':'Khoang lái'}</a>
      <a href="#thong-so">Thông số</a>
      <a href="#trang-bi">Trang bị</a>
      <a href="#tu-van" class="vehicle-nav-contact">Tư vấn riêng</a>
    </div>
    <c:choose>
      <c:when test="${sessionScope.user.role=='customer'}">
        <a class="vehicle-nav-buy" data-buy href="${base}/customer/checkout?variant=${colors[0].id}">Mua ngay <span aria-hidden="true">↗</span></a>
      </c:when>
      <c:when test="${empty sessionScope.user}">
        <a class="vehicle-nav-buy" data-buy data-login href="${base}/register?vehicle=${car.id}&amp;variant=${colors[0].id}">Mua ngay <span aria-hidden="true">↗</span></a>
      </c:when>
    </c:choose>
  </div>
</nav>
<section class="wrap vehicle-intro" id="cau-chuyen">
  <div>
    <p class="eyebrow">01 / DẤU ẤN RIÊNG</p>
    <h2>
      <c:out value="${empty car.headline?car.name:car.headline}"/>
    </h2>
  </div>
  <div class="vehicle-intro-text">
    <p>
      <c:out value="${empty car.story?car.specification:car.story}"/>
    </p>
    <a class="under-link" href="#thong-so">Tìm hiểu cấu hình <span>↗</span>
    </a>
  </div>
</section>
<section class="vehicle-cabin" id="khoang-lai">
  <div class="wrap vehicle-editorial">
    <figure class="vehicle-photo">
      <c:choose>
        <c:when test="${not empty car.cabinPhoto}">
          <button type="button" data-gallery-image="${base}/${fn:escapeXml(car.cabinPhoto)}" data-gallery-caption="${fn:escapeXml(car.brand)} ${fn:escapeXml(car.name)} · ${motorcycle?'Chi tiết trang bị':'Khoang lái'}">
            <img src="${base}/${fn:escapeXml(car.cabinPhoto)}" loading="lazy" width="1500" height="1000" alt="${fn:escapeXml(car.brand)} ${fn:escapeXml(car.name)} · ${motorcycle?'Chi tiết trang bị':'Khoang lái'}">
            <span>Xem ảnh ↗</span>
          </button>
        </c:when>
        <c:otherwise>
          <img src="${base}/${colors[0].imageKey}-2.${fn:startsWith(colors[0].imageKey,'media/')?'png':'webp'}" loading="lazy" alt="Góc nhìn khác của ${fn:escapeXml(car.name)}">
        </c:otherwise>
      </c:choose>
      <figcaption>${motorcycle?'Ảnh chi tiết dòng xe từ hãng.':'Ảnh khoang xe từ nguồn hãng.'} Màu và trang bị được xác nhận theo xe khi tư vấn.</figcaption>
    </figure>
    <div class="vehicle-editorial-copy">
      <p class="eyebrow">02 / ${motorcycle?'GÓC NHÌN GẦN HƠN':'KHÔNG GIAN CỦA BẠN'}</p>
      <h2>${motorcycle?'Từng chi tiết.<br>Một cá tính.':'Bước vào.<br>Cảm nhận khác biệt.'}</h2>
      <p>${motorcycle?'Khám phá khu vực điều khiển và những bộ phận tạo nên trải nghiệm của chiếc xe. Từ tay lái đến hệ thống phanh, từng lựa chọn đều đáng được tìm hiểu.':'Quan sát cách bố trí bảng điều khiển, vị trí ghế và các bề mặt hoàn thiện. Một chiếc xe phù hợp bắt đầu từ cảm giác thoải mái khi bạn ngồi vào vị trí của mình.'}</p>
      <div class="vehicle-editorial-detail">
        <span>TRONG BỘ SƯU TẬP</span>
        <strong>
          <c:out value="${car.brand}"/> <c:out value="${car.name}"/>
        </strong>
      </div>
      <a class="under-link" href="#trang-bi">Khám phá trang bị <span>↗</span>
      </a>
    </div>
  </div>
</section>
<section class="vehicle-dynamics" id="van-hanh">
  <div class="wrap vehicle-dynamics-grid">
    <div>
      <p class="eyebrow">03 / BÊN DƯỚI THIẾT KẾ</p>
      <h2>Hiểu chiếc xe.<br>Cảm nhận hành trình.</h2>
      <c:if test="${not empty technical}">
        <dl class="vehicle-key-specs">
          <c:forEach var="item" items="${technical}" begin="0" end="2">
            <div>
              <dt>
                <c:out value="${item.label}"/>
              </dt>
              <dd>
                <c:out value="${item.value}"/>
              </dd>
            </div>
          </c:forEach>
        </dl>
      </c:if>
      <a class="under-link" href="#thong-so">Xem bảng thông số <span>↓</span>
      </a>
    </div>
    <c:if test="${not empty car.detailPhoto}">
      <figure class="vehicle-photo">
        <button type="button" data-gallery-image="${base}/${fn:escapeXml(car.detailPhoto)}" data-gallery-caption="${fn:escapeXml(car.brand)} ${fn:escapeXml(car.name)} · Thiết kế và cơ khí">
          <img src="${base}/${fn:escapeXml(car.detailPhoto)}" loading="lazy" width="1500" height="1000" alt="Chi tiết thiết kế của ${fn:escapeXml(car.brand)} ${fn:escapeXml(car.name)}">
          <span>Xem chi tiết ↗</span>
        </button>
      </figure>
    </c:if>
  </div>
</section>
<section class="wrap vehicle-specifications" id="thong-so">
  <div class="vehicle-section-heading">
    <div>
      <p class="eyebrow">04 / HIỂU RÕ LỰA CHỌN</p>
      <h2>Thông số kỹ thuật</h2>
    </div>
    <p>Động cơ, truyền động và những thông tin cần biết về <c:out value="${car.name}"/>.</p>
  </div>
  <c:choose>
    <c:when test="${not empty technical}">
      <dl class="vehicle-spec-grid">
        <c:forEach var="item" items="${technical}">
          <div>
            <dt>
              <c:out value="${item.label}"/>
            </dt>
            <dd>
              <c:out value="${item.value}"/>
            </dd>
          </div>
        </c:forEach>
      </dl>
    </c:when>
    <c:otherwise>
      <p class="notice">Showroom đang cập nhật cấu hình chi tiết của mẫu xe này. Liên hệ để được cung cấp thông tin trước khi quyết định.</p>
    </c:otherwise>
  </c:choose>
  <div class="vehicle-source">
    <p>Thông số tham khảo theo cấu hình hãng công bố; trang bị có thể khác theo đời xe và thị trường. Nhân viên sẽ đối chiếu chiếc xe cụ thể khi tư vấn.</p>
    <c:if test="${fn:startsWith(car.sourceUrl,'https://')}">
      <a href="${fn:escapeXml(car.sourceUrl)}" target="_blank" rel="noopener">Tài liệu từ hãng ↗</a>
    </c:if>
  </div>
</section>
<c:if test="${not empty equipment}">
  <section class="vehicle-equipment" id="trang-bi">
    <div class="wrap">
      <div class="vehicle-section-heading">
        <div>
          <p class="eyebrow">05 / NHỮNG ĐIỂM ĐÁNG KHÁM PHÁ</p>
          <h2>Trang bị & trải nghiệm</h2>
        </div>
        <p>Những chi tiết làm nên cá tính của <c:out value="${car.name}"/>.</p>
      </div>
      <div class="vehicle-equipment-grid">
        <c:forEach var="item" items="${equipment}" varStatus="i">
          <article>
            <span>0${i.count}</span>
            <h3>
              <c:out value="${item.label}"/>
            </h3>
            <p>
              <c:out value="${item.value}"/>
            </p>
          </article>
        </c:forEach>
      </div>
    </div>
  </section>
</c:if>
<section class="wrap vehicle-consult" id="tu-van">
  <div class="vehicle-consult-copy">
    <p class="eyebrow">MỘT CUỘC HẸN DÀNH CHO ĐAM MÊ</p>
    <h2>Gặp chiếc xe.<br>Tìm lựa chọn của bạn.</h2>
    <p>Trao đổi cùng showroom về <strong>
        <c:out value="${car.brand}"/> <c:out value="${car.name}"/>
      </strong>, cấu hình mong muốn và thời gian đến xem xe.</p>
    <a class="vehicle-phone" href="tel:${fn:escapeXml(initParam.contactPhone)}">
      <c:out value="${initParam.contactPhone}"/> <span>↗</span>
    </a>
    <p class="vehicle-contact-address">
      <c:out value="${initParam.contactAddress}"/>
      <br>
      <c:out value="${initParam.contactHours}"/>
    </p>
  </div>
  <div class="vehicle-purchase">
    <p class="eyebrow">PHIÊN BẢN BẠN ĐANG KHÁM PHÁ</p>
    <h3>
      <c:out value="${car.name}"/>
    </h3>
    <p class="vehicle-purchase-note">Màu hoàn thiện: <strong data-purchase-color><c:out value="${colors[0].color}"/></strong></p>
    <p class="facts">Đời xe <b data-year>${colors[0].modelYear}</b> · <span data-stock>Sẵn sàng tư vấn tại showroom</span>
    </p>
    <span class="vehicle-price-label">Giá trưng bày tham khảo</span>
    <p class="detail-price" data-price>
      <c:out value="${colors[0].compactSalePrice}"/></p>
    <p class="vehicle-purchase-note" style="margin:-10px 0 14px">Giá niêm yết đầy đủ: <strong data-exact-price><fmt:formatNumber value="${colors[0].salePrice}"/> ₫</strong></p>
    <p class="vehicle-purchase-note">Bạn có thể trao đổi trước để xác nhận cấu hình, màu và lịch xem xe. Khi đã lựa chọn, bước tiếp theo sẽ lập hóa đơn riêng cho chiếc xe này.</p>
    <c:choose>
      <c:when test="${sessionScope.user.role=='customer'}">
        <a class="btn buy-now" data-buy href="${base}/customer/checkout?variant=${colors[0].id}">Mua ngay <span>↗</span>
        </a>
      </c:when>
      <c:when test="${empty sessionScope.user}">
        <a class="btn buy-now" data-buy data-login href="${base}/register?vehicle=${car.id}&amp;variant=${colors[0].id}">Mua ngay <span>↗</span>
        </a>
      </c:when>
    </c:choose>
    <a class="vehicle-quiet-link" href="#ngoai-that">Xem lại màu & góc nhìn ↑</a>
  </div>
</section>
</div>
<c:if test="${not empty catalog}">
  <section class="wrap collection related">
    <div class="section-intro">
      <div>
        <p class="eyebrow">TIẾP TỤC KHÁM PHÁ</p>
        <h2>Những lựa chọn khác</h2>
      </div>
      <a class="under-link" href="${base}/catalog">Bộ sưu tập <span>↗</span>
      </a>
    </div>
    <jsp:include page="cards.jsp"/>
  </section>
</c:if>
<dialog class="vehicle-lightbox" data-vehicle-lightbox aria-label="Xem ảnh xe">
  <button type="button" data-gallery-close aria-label="Đóng ảnh">Đóng ✕</button>
  <img alt="" data-gallery-large>
  <p data-gallery-title>
  </p>
</dialog>
<jsp:include page="footer.jsp"/>
