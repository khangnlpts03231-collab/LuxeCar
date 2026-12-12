// Phụ trách: Hoàng Gia Khiêm.
"use strict";

// Menu trang công khai trên điện thoại.
const menuButton = document.querySelector("[data-menu-toggle]");
if (menuButton) {
    const nav = document.getElementById("main-nav");
    menuButton.addEventListener("click", () => {
        const open = nav.classList.toggle("is-open");
        menuButton.setAttribute("aria-expanded", String(open));
    });
}

const carousel = document.querySelector("[data-carousel]");
if (carousel) {
    const slides = [...carousel.querySelectorAll(".slide")];
    const dots = [...carousel.querySelectorAll("[data-goto]")];
    const position = carousel.querySelector("[data-position]");
    let current = 0;
    let timer = null;

    function showSlide(targetIndex) {
        if (!slides.length) return;
        const next = (targetIndex + slides.length) % slides.length;
        slides[current].hidden = true;
        slides[current].classList.remove("is-active");
        current = next;
        slides[current].hidden = false;
        void slides[current].offsetWidth;
        slides[current].classList.add("is-active");
        if (position) position.textContent = (current + 1) + " / " + slides.length;
        for (let i = 0; i < dots.length; i++) {
            dots[i].setAttribute("aria-current", String(i === current));
        }
        restartAuto();
    }

    function move(step) {
        showSlide(current + step);
    }

    function restartAuto() {
        if (timer) clearInterval(timer);
        if (slides.length > 1) {
            timer = setInterval(() => showSlide(current + 1), 5500);
        }
    }

    slides[0]?.classList.add("is-active");
    restartAuto();

    carousel.addEventListener("mouseenter", () => { if (timer) clearInterval(timer); });
    carousel.addEventListener("mouseleave", restartAuto);

    for (const button of carousel.querySelectorAll("[data-step]")) {
        button.addEventListener("click", () => move(Number(button.dataset.step)));
    }
    for (const dot of dots) {
        dot.addEventListener("click", () => showSlide(Number(dot.dataset.goto)));
    }
    carousel.addEventListener("keydown", event => {
        if (event.key === "ArrowLeft") move(-1);
        if (event.key === "ArrowRight") move(1);
    });

    // Hỗ trợ lướt cảm ứng (mobile) và kéo chuột ngang (desktop)
    let startX = 0;
    let dragging = false;
    carousel.addEventListener("touchstart", event => { startX = event.changedTouches[0].clientX; }, {passive:true});
    carousel.addEventListener("touchend", event => {
        const distance = event.changedTouches[0].clientX - startX;
        if (Math.abs(distance) > 55) move(distance > 0 ? -1 : 1);
    }, {passive:true});
    carousel.addEventListener("pointerdown", event => {
        if (event.pointerType === "mouse" && !event.target.closest("a,button")) {
            dragging = true;
            startX = event.clientX;
        }
    });
    carousel.addEventListener("pointerup", event => {
        if (!dragging) return;
        dragging = false;
        const distance = event.clientX - startX;
        if (Math.abs(distance) > 60) move(distance > 0 ? -1 : 1);
    });
    carousel.addEventListener("pointercancel", () => { dragging = false; });

    // Hỗ trợ cuộn ngang trên touchpad để đổi slide
    let wheelLock = false;
    carousel.addEventListener("wheel", event => {
        if (Math.abs(event.deltaX) > 35 && Math.abs(event.deltaX) > Math.abs(event.deltaY)) {
            if (wheelLock) return;
            wheelLock = true;
            move(event.deltaX > 0 ? 1 : -1);
            setTimeout(() => { wheelLock = false; }, 500);
        }
    }, {passive:true});
}

const detail = document.querySelector("[data-detail]");
if (detail) {
    const swatches = [...detail.querySelectorAll("[data-variant]")];
    const angles = [...detail.querySelectorAll("[data-angle]")];
    const photo = detail.querySelector("#studio-car");
    const formatter = new Intl.NumberFormat("vi-VN");
    function compactMoney(value) {
        const num = Number(value) || 0;
        if (Math.abs(num) >= 1e9) {
            return Number((num / 1e9).toFixed(2)).toString().replace(".", ",") + " tỷ ₫";
        }
        if (Math.abs(num) >= 1e6) {
            return Number((num / 1e6).toFixed(1)).toString().replace(".", ",") + " triệu ₫";
        }
        return formatter.format(num) + " ₫";
    }
    let selected = swatches[0];
    let angle = "1";

    function displayVariant() {
        const v = selected.dataset;
        photo.src = v.image + "-" + angle + "." + v.ext;
        photo.alt = detail.querySelector("[data-name]").textContent + " · " + v.colorName + " · góc " + angle;
        detail.querySelector("[data-color]").textContent = v.colorName;
        detail.querySelector("[data-purchase-color]").textContent = v.colorName;
        const compact = compactMoney(v.price);
        for (const priceEl of detail.querySelectorAll("[data-price]:not([data-variant])")) priceEl.textContent = compact;
        const exactPrice = detail.querySelector("[data-exact-price]");
        if (exactPrice) exactPrice.textContent = formatter.format(Number(v.price)) + " ₫";
        detail.querySelector(".facts [data-year]").textContent = v.year;
        detail.querySelector(".facts [data-stock]").textContent = Number(v.stock) > 0 ? "Sẵn sàng tư vấn tại showroom" : "Liên hệ về lịch nhận xe";
        for (const buy of detail.querySelectorAll("[data-buy]")) {
            const url = new URL(buy.href);
            url.searchParams.set("variant", v.variant);
            buy.href = url.href;
            buy.setAttribute("aria-disabled", String(Number(v.stock) === 0));
        }
        const input = detail.querySelector("input[name=variant]");
        for (const login of detail.querySelectorAll("[data-login]")) {
            const url = new URL(login.href);
            url.searchParams.set("variant", v.variant);
            login.href = url.href;
        }
        if (input) {
            input.value = v.variant;
            detail.querySelector("[data-book]").disabled = Number(v.stock) === 0;
        }
        for (const swatch of swatches) swatch.setAttribute("aria-pressed", String(swatch === selected));
        for (const button of angles) button.setAttribute("aria-pressed", String(button.dataset.angle === angle));
    }
    const requested = new URLSearchParams(location.search).get("variant");
    selected = swatches.find(swatch => swatch.dataset.variant === requested) || swatches[0];
    displayVariant();
    for (const buyLink of detail.querySelectorAll("[data-buy]")) {
        buyLink.addEventListener("click", event => {
            if (buyLink.getAttribute("aria-disabled") === "true") {
                event.preventDefault();
                detail.querySelector("#tu-van").scrollIntoView();
            }
        });
    }
    for (const swatch of swatches) swatch.addEventListener("click", () => { selected = swatch; displayVariant(); });
    for (const button of angles) button.addEventListener("click", () => { angle = button.dataset.angle; displayVariant(); });
}

document.querySelector("[data-print]")?.addEventListener("click", () => window.print());
document.querySelector("[data-back]")?.addEventListener("click", () => history.back());
for (const form of document.querySelectorAll("[data-confirm]")) {
    form.addEventListener("submit", event => { if (!window.confirm(form.dataset.confirm)) event.preventDefault(); });
}

const workNav = document.querySelector("[data-work-nav]");
if (workNav) {
    const narrow = window.matchMedia("(max-width: 780px)");
    function fitNav() { workNav.open = !narrow.matches; }
    fitNav();
    narrow.addEventListener("change", fitNav);
}

// Đổi ảnh và liên kết cùng một phiên bản màu trên trang chủ.
const studio = document.querySelector("[data-paint-room]");
if (studio) {
    for (const button of studio.querySelectorAll("[data-src]")) {
        button.addEventListener("click", () => {
            const color = button.textContent.trim();
            const image = studio.querySelector("[data-feature-image]");
            image.src = button.dataset.src;
            image.alt = studio.querySelector("h2").textContent.trim() + " · " + color;
            studio.querySelector("[data-feature-color]").textContent = color;
            studio.querySelector("[data-feature-link]").href = button.dataset.url;
            for (const choice of studio.querySelectorAll("[data-src]")) {
                choice.setAttribute("aria-pressed", String(choice === button));
            }
        });
    }
}

// Máy chủ vẫn kiểm tra booking_key để chống gửi trùng khi tải lại trang.
document.querySelector(".booking")?.addEventListener("submit", event => {
    event.currentTarget.querySelector("[data-book]").disabled = true;
});

// Hiện/ẩn mật khẩu trên trang đăng nhập và đăng ký.
for (const toggle of document.querySelectorAll("[data-password-toggle]")) {
    toggle.addEventListener("click", () => {
        const input = document.getElementById(toggle.dataset.passwordToggle);
        if (!input) return;
        const hidden = input.type === "password";
        input.type = hidden ? "text" : "password";
        toggle.setAttribute("aria-pressed", String(hidden));
    });
}

// Google chỉ gửi ID token; máy chủ xác minh chữ ký, Client ID và nonce.
window.handleLuxeGoogle = response => {
    const form = document.getElementById("google-login-form");
    if(form && response.credential) { form.elements.credential.value=response.credential; form.requestSubmit(); }
};

// Xem trước hóa đơn trên trang lập đơn. Giá cuối cùng luôn được đọc lại ở DAO.
const checkout=document.querySelector("[data-checkout]");
if(checkout) {
    const form=checkout.querySelector(".booking");
    const money=new Intl.NumberFormat("vi-VN");
    function preview() {
        for(const field of ["full_name","phone","address","cccd"]) {
            for(const value of checkout.querySelectorAll(`[data-preview="${field}"]`)) value.textContent=form.elements[field].value;
        }
        const deposit=form.elements.mode.value==="deposit";
        const percent=Math.min(65,Math.max(40,Number(form.elements.percent.value)||40));
        const amount=deposit?Math.round(Number(checkout.dataset.price)*percent/100):0;
        checkout.querySelector("[data-deposit-choice]").hidden=!deposit;
        form.elements.percent.required=deposit;
        checkout.querySelector("[data-preview-mode]").textContent=deposit?"Cọc một lần rồi tất toán":"Trả thẳng";
        checkout.querySelector("[data-preview-deposit]").textContent=money.format(amount)+" đ";
        checkout.querySelector("[data-deposit-total]").textContent=money.format(amount)+" đ";
    }
    form.addEventListener("input",preview);form.addEventListener("change",preview);preview();
}

// Tự động kiểm tra giao dịch SePay mỗi 3 giây trên trang hóa đơn khách hàng (chạy thẳng localhost).
const sepayBox = document.querySelector("[data-sepay-poll]");
if (sepayBox) {
    const checkUrl = sepayBox.dataset.sepayPoll;
    let busy = false;
    let timer = null;
    async function pollSepay() {
        if (busy || document.hidden) return;
        busy = true;
        try {
            const resp = await fetch(checkUrl, { credentials: "same-origin", cache: "no-store" });
            if (resp.ok) {
                const data = await resp.json();
                if (data.paid) {
                    if (timer) clearInterval(timer);
                    sepayBox.textContent = data.message || "Đã nhận thanh toán qua SePay! Đang cập nhật hóa đơn…";
                    setTimeout(() => location.reload(), 800);
                    return;
                }
            }
        } catch (ignored) {
            // Giữ yên lặng nếu mạng chập chờn và thử lại ở chu kỳ 3 giây tiếp theo.
        } finally {
            busy = false;
        }
    }
    timer = setInterval(pollSepay, 3000);
    setTimeout(pollSepay, 1500);
}


