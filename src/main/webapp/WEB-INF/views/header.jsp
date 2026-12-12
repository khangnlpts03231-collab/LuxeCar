<%@ page pageEncoding="UTF-8" %>
<!-- Phụ trách: Hoàng Gia Khiêm. -->
<!doctype html>
<html lang="vi"><head>
  <meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="theme-color" content="#1d1b17">
  <title><c:out value="${param.title}"/> · LuxeMotor</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${base}/assets/style.css?v=ux40">
  <script src="${base}/assets/showroom.js?v=ux40" defer></script>
  <link rel="stylesheet" href="${base}/assets/management.css?v=ux40">
  <script src="${base}/assets/management.js?v=ux40" defer></script>
  <link rel="stylesheet" href="${base}/assets/workspace.css?v=ux40">
</head><body>
<a class="skip" href="#content">Đến nội dung</a>
<header class="site-head">
  <a class="wordmark" href="${base}/home" aria-label="LuxeMotor — Trang chủ">LUXE<span>MOTOR</span><small>A CURATED DRIVING EXPERIENCE</small></a>
  <button class="mobile-menu" type="button" data-menu-toggle aria-expanded="false" aria-controls="main-nav">Menu <span aria-hidden="true">☰</span></button>
  <nav id="main-nav" aria-label="Điều hướng chính">
    <a href="${base}/home" aria-current="${pagePath == '/home' ? 'page' : 'false'}">Trang chủ</a>
    <a href="${base}/catalog">Bộ sưu tập</a>
    <c:if test="${empty workspacePath and (empty user or user.role=='customer')}"><a href="${base}/home#showroom">Showroom</a><a href="#contact">Liên hệ</a></c:if>
    <c:choose><c:when test="${empty sessionScope.user}"><a class="nav-button" href="${base}/login">Đăng nhập <span aria-hidden="true">↗</span></a></c:when>
    <c:otherwise><c:if test="${sessionScope.user.role=='customer'}"><a class="nav-button" href="${base}/customer/home">Tài khoản <span aria-hidden="true">↗</span></a></c:if><form method="post" action="${base}/logout"><input type="hidden" name="token" value="${sessionScope.token}"><button class="text" type="submit">Đăng xuất</button></form></c:otherwise></c:choose>
  </nav>
  <c:if test="${not empty user and user.role!='customer'}"><a class="workspace-return" data-workspace-return href="${base}/${user.role}/home"><span aria-hidden="true">↗</span><span class="return-long">${user.role=='manager'?'Về trang quản lý':'Về trang nhân viên'}</span><span class="return-short">${user.role=='manager'?'Quản lý':'Nhân viên'}</span></a></c:if>
</header>
<c:if test="${not empty workspacePath}"><div class="portal-layout"><jsp:include page="sidebar.jsp"/></c:if>
<main id="content">
