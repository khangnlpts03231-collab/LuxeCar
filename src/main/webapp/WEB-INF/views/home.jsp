<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Hoàng Gia Khiêm. -->
<jsp:include page="header.jsp"><jsp:param name="title" value="Showroom xe cao cấp"/></jsp:include>
<c:if test="${not empty heroes}">
<section class="hero" data-carousel aria-label="Xe trưng bày nổi bật" tabindex="0">
  <c:forEach var="car" items="${heroes}" varStatus="i">
    <article class="slide" ${i.first ? '' : 'hidden'}>
      <div class="hero-copy">
        <p class="eyebrow">LUXEMOTOR · THE CURATED COLLECTION</p>
        <p class="hero-brand"><c:out value="${car.brand}"/></p>
        <h1><c:out value="${car.name}"/></h1>
        <p class="hero-description">Một lựa chọn khác biệt.<br>Một hành trình của riêng bạn.</p>
        <div class="hero-price">Giá từ · ${fn:escapeXml(car.color)} <strong title="<fmt:formatNumber value='${car.salePrice}'/> ₫"><c:out value="${car.compactSalePrice}"/></strong></div>
        <a class="hero-link" href="${base}/vehicle?id=${car.id}&amp;variant=${car.variantId}">Khám phá chiếc xe <span aria-hidden="true">↗</span></a>
      </div>
      <a class="hero-image" href="${base}/vehicle?id=${car.id}&amp;variant=${car.variantId}" aria-label="Xem ${fn:escapeXml(car.brand)} ${fn:escapeXml(car.name)}">
        <img src="${base}/${fn:escapeXml(car.imageKey)}-1.${fn:startsWith(car.imageKey,'media/')?'png':'webp'}" alt="${fn:escapeXml(car.brand)} ${fn:escapeXml(car.name)}" fetchpriority="${i.first?'high':'auto'}">
      </a>
      <span class="hero-category"><c:out value="${car.category}"/> / COLLECTION ${i.index + 1}</span>
    </article>
  </c:forEach>
  <div class="hero-bottom">
    <a class="scroll-cue" href="#collection">Khám phá bộ sưu tập <span aria-hidden="true">↓</span></a>
    <div class="slide-dots" role="tablist" aria-label="Chọn mẫu xe nổi bật">
      <c:forEach var="car" items="${heroes}" varStatus="i">
        <button type="button" class="slide-dot" data-goto="${i.index}" aria-label="Xem ${fn:escapeXml(car.brand)} ${fn:escapeXml(car.name)}" aria-current="${i.first ? 'true' : 'false'}">
          <span></span>
        </button>
      </c:forEach>
    </div>
    <div class="slide-nav"><button type="button" data-step="-1" aria-label="Xe trước">←</button><span data-position aria-live="polite">1 / ${fn:length(heroes)}</span><button type="button" data-step="1" aria-label="Xe tiếp theo">→</button></div>
  </div>
</section>
<section class="showroom-finder wrap" aria-label="Tìm chiếc xe phù hợp"><div><p class="eyebrow">BẮT ĐẦU HÀNH TRÌNH CỦA BẠN</p><h2>Bạn đang tìm chiếc xe nào?</h2></div><form action="${base}/catalog" method="get"><label class="sr-only" for="home-car-search">Tên xe hoặc hãng</label><input id="home-car-search" type="search" name="q" maxlength="100" placeholder="Nhập tên mẫu xe hoặc hãng…"><button type="submit">Tìm xe ↗</button><a href="${base}/catalog">Xem bộ sưu tập</a></form></section>

</c:if>
<section class="wrap collection home-collections" id="collection">
  <div class="collection-heading">
    <div><p class="eyebrow">TUYỂN CHỌN TẠI LUXEMOTOR</p><h2>Chạm vào đam mê.<br>Chọn lối đi riêng.</h2></div>
    <div><p>Từ thanh lịch mỗi ngày đến phấn khích sau tay lái. Khám phá chiếc xe phù hợp với bạn.</p><a class="under-link" href="${base}/catalog">Toàn bộ bộ sưu tập <span>↗</span></a></div>
  </div>
  <c:forEach var="showcase" items="${showcases}" varStatus="i">
    <c:set var="category" value="${showcase.category}"/>
    <c:if test="${category.active and not empty showcase.vehicles}">
      <section class="category-showcase" aria-label="${fn:escapeXml(category.name)}">
        <div class="section-intro">
          <div class="category-title"><span class="section-number">0${i.index + 1}</span><div><h3><c:out value="${category.name}"/></h3><p><c:out value="${category.description}"/></p></div></div>
          <a class="under-link" href="${base}/catalog?category=${category.id}">Xem thêm <span aria-hidden="true">↗</span></a>
        </div>
        <div class="car-grid">
          <c:forEach var="car" items="${showcase.vehicles}">
            <a class="car-card" href="${base}/vehicle?id=${car.id}&amp;variant=${car.variantId}">
              <div class="card-photo"><img loading="lazy" src="${base}/${fn:escapeXml(car.imageKey)}-1.${fn:startsWith(car.imageKey,'media/')?'png':'webp'}" alt="${fn:escapeXml(car.brand)} ${fn:escapeXml(car.name)}"><span class="card-open" aria-hidden="true">↗</span></div>
              <div class="card-body"><p class="eyebrow"><c:out value="${car.brand}"/></p><h3><c:out value="${car.name}"/></h3><div class="price"><span>Giá từ · <c:out value="${car.color}"/></span><strong title="<fmt:formatNumber value='${car.salePrice}'/> ₫"><c:out value="${car.compactSalePrice}"/></strong></div></div>
            </a>
          </c:forEach>
        </div>
      </section>
    </c:if>
  </c:forEach>
</section>
<c:if test="${not empty paints}">
<section class="paint-section" aria-label="Trải nghiệm màu sơn">
  <div class="wrap paint-room" data-paint-room>
    <div class="paint-copy"><p class="eyebrow">DẤU ẤN CỦA BẠN</p><p class="paint-brand"><c:out value="${feature.brand}"/></p><h2><c:out value="${feature.name}"/></h2>
      <p>Đổi màu sơn. Đổi cảm hứng.<br>Khám phá phiên bản dành cho bạn.</p>
      <p class="paint-color">Màu đang chọn · <strong data-feature-color><c:out value="${paints[0].color}"/></strong></p>
      <div class="paint-buttons"><c:forEach var="p" items="${paints}" varStatus="i">
        <button type="button" style="--tone:${fn:escapeXml(p.colorHex)}" data-src="${base}/${fn:escapeXml(p.imageKey)}-1.${fn:startsWith(p.imageKey,'media/')?'png':'webp'}" data-url="${base}/vehicle?id=${feature.id}&amp;variant=${p.id}" aria-pressed="${i.first}"><c:out value="${p.color}"/></button>
      </c:forEach></div>
      <a class="hero-link" data-feature-link href="${base}/vehicle?id=${feature.id}&amp;variant=${paints[0].id}">Xem phiên bản này <span aria-hidden="true">↗</span></a>
    </div>
    <div class="paint-stage"><span aria-hidden="true">F-TYPE</span><img data-feature-image loading="lazy" src="${base}/${fn:escapeXml(paints[0].imageKey)}-1.${fn:startsWith(paints[0].imageKey,'media/')?'png':'webp'}" alt="${fn:escapeXml(feature.name)} · ${fn:escapeXml(paints[0].color)}"></div>
  </div>
</section>
</c:if>
<section class="wrap visit" id="showroom">
  <div class="visit-photo"><img loading="lazy" src="${base}/assets/gallery.webp" alt="Không gian trưng bày minh họa LuxeMotor"><span>THE LUXEMOTOR EXPERIENCE</span></div>
  <div class="visit-copy"><p class="eyebrow">KHÔNG GIAN CỦA NHỮNG LỰA CHỌN</p><h2>Hơn một chiếc xe.<br>Một trải nghiệm.</h2><p>Tìm hiểu từng mẫu xe, chọn đúng màu sơn và trao đổi trực tiếp với nhân viên phụ trách. Mỗi hóa đơn gắn với một chiếc xe và một hành trình riêng.</p>
    <div class="visit-highlights">
      <div><strong>26+</strong><span>Mẫu xe tuyển chọn</span></div>
      <div><strong>1–1</strong><span>Tư vấn chuyên biệt</span></div>
      <div><strong>100%</strong><span>Hóa đơn minh bạch</span></div>
    </div>
    <a class="under-link" href="#contact">Kết nối với LuxeMotor <span>↗</span></a>
  </div>
</section>
<section class="journey-section"><div class="wrap">
  <div class="section-intro"><div><p class="eyebrow">TỪ LỰA CHỌN ĐẾN CẦM LÁI</p><h2>Mua xe tại LuxeMotor</h2></div><a class="under-link" href="${base}/catalog">Bắt đầu khám phá <span>↗</span></a></div>
  <ol class="journey"><li><span>01</span><h3>Chọn chiếc xe</h3><p>Khám phá mẫu xe, màu sơn, hai góc nhìn và giá tham khảo trong bộ sưu tập.</p></li><li><span>02</span><h3>Lập hóa đơn</h3><p>Nhập thông tin mua xe và CCCD. Chọn trả thẳng hoặc cọc một lần rồi trả phần còn lại.</p></li><li><span>03</span><h3>Sẵn sàng hành trình</h3><p>Nhân viên xác nhận khoản thu, hỗ trợ trao đổi và bàn giao theo hóa đơn.</p></li></ol>
</div></section>
<jsp:include page="footer.jsp"/>
