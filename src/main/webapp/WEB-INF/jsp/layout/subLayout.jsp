<%@ page contentType="text/html; charset=UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<meta name="ctx" content="${pageContext.request.contextPath}" />
<meta name="_csrf" content="<c:out value='${sessionScope.CSRF_TOKEN}'/>" />
<meta name="referrer" content="strict-origin-when-cross-origin">
<meta http-equiv="X-UA-Compatible" content="IE=edge">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<c:set var="brandTitle" value="후랭크치킨" />
<c:set var="rawTitle" value="${pageTitle}" />
<c:set var="finalTitle" value="${brandTitle}" />
<c:set var="isAdminOrPrivate" value="${(pageType ne null and fn:startsWith(pageType, 'admin')) or pageType eq 'login' or pageType eq 'join' or pageType eq 'mypage'}" />
<c:set var="metaDesc" value="인천 만수6동 배달비 무료 자체배달 · 치킨, 생맥주, 제철 해산물. 후랭크치킨 메뉴·휴무·공지 안내 (032-465-1910)" />

<c:choose>
	<c:when test="${pageType ne null and fn:startsWith(pageType, 'admin')}">
		<c:choose>
			<c:when test="${empty rawTitle}">
				<c:set var="finalTitle" value="관리자 | ${brandTitle}" />
			</c:when>
			<c:otherwise>
				<c:set var="finalTitle" value="관리자 - ${rawTitle} | ${brandTitle}" />
			</c:otherwise>
		</c:choose>
	</c:when>

	<c:otherwise>
		<c:choose>
			<c:when test="${rawTitle eq '메인' or fn:trim(rawTitle) eq ''}">
				<c:set var="finalTitle" value="${brandTitle}" />
			</c:when>
			<c:otherwise>
				<c:set var="finalTitle" value="${rawTitle} | ${brandTitle}" />
			</c:otherwise>
		</c:choose>
	</c:otherwise>
</c:choose>

<title><c:out value="${finalTitle}" /></title>
<meta name="description" content="<c:out value='${metaDesc}'/>" />
<c:if test="${isAdminOrPrivate}">
	<meta name="robots" content="noindex, nofollow" />
</c:if>

<!-- Open Graph -->
<meta property="og:type" content="website" />
<meta property="og:locale" content="ko_KR" />
<meta property="og:site_name" content="후랭크치킨" />
<meta property="og:title" content="<c:out value='${finalTitle}'/>" />
<meta property="og:description" content="<c:out value='${metaDesc}'/>" />
<meta property="og:image" content="https://hurank.kr/images/main/home-bg.png" />
<meta name="twitter:card" content="summary_large_image" />
<link rel="icon" type="image/svg+xml" href="<c:url value='/favicon.svg'><c:param name='v' value='20261226_4'/></c:url>">
<link rel="icon" href="<c:url value='/favicon.ico'/>" type="image/x-icon">
<link rel="apple-touch-icon" href="<c:url value='/apple-touch-icon.png'/>">
<link rel="icon" type="image/png" sizes="32x32" href="<c:url value='/favicon-32.png'/>">
<link rel="icon" type="image/png" sizes="16x16" href="<c:url value='/favicon-16.png'/>">

<c:set var="assetVer" value="20261226_4" />

<!-- 공통 CSS -->
<link rel="stylesheet" href="<c:url value='/css/common/common.css'><c:param name='v' value='${assetVer}'/></c:url>">
<link rel="stylesheet" href="<c:url value='/css/xeicon/xeicon.min.css'/>">

<!-- 페이지 전용 CSS -->
<c:if test="${not empty pageCss}">
	<link rel="stylesheet" href="<c:url value='${pageCss}'><c:param name='v' value='${assetVer}'/></c:url>">
</c:if>
<c:if test="${not empty extraCss}">
	<link rel="stylesheet" href="<c:url value='${extraCss}'><c:param name='v' value='${assetVer}'/></c:url>" />
</c:if>

<!-- 공통 JS -->
<script src="<c:url value='/js/common/jquery-3.7.1.min.js'/>"></script>
<script src="<c:url value='/js/common/common.js'><c:param name='v' value='${assetVer}'/></c:url>"></script>
</head>

<body class="hr-body page-${pageType}">
	<c:choose>
		<c:when test="${not empty pageType and fn:startsWith(pageType, 'admin')}">
			<jsp:include page="/WEB-INF/jsp/layout/adminHeader.jsp" />
		</c:when>
		<c:otherwise>
			<jsp:include page="/WEB-INF/jsp/layout/header.jsp" />
		</c:otherwise>
	</c:choose>

	<div class="hr-container">
		<main class="hr-content">
			<jsp:include page="${contentPage}" />
		</main>
	</div>

	<jsp:include page="/WEB-INF/jsp/layout/footer.jsp" />

	<c:if test="${not empty pageJs}">
		<script src="<c:url value='${pageJs}'><c:param name='v' value='${assetVer}'/></c:url>"></script>
	</c:if>
	<c:if test="${not empty extraJs}">
		<script src="<c:url value='${extraJs}'><c:param name='v' value='${assetVer}'/></c:url>"></script>
	</c:if>

	<!-- Loading Overlay (공통) -->
	<div id="hrLoading" class="hr-loading" aria-hidden="true">
		<div class="hr-loading__box">
			<div class="hr-loading__spinner" aria-label="loading"></div>
			<div class="hr-loading__text">처리중입니다…</div>
		</div>
	</div>
</body>
</html>