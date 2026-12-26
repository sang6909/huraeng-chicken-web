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
<c:set var="metaDesc" value="인천 만수6동 배달비 무료 자체배달 · 주문 즉시 튀기는 바삭한 치킨, 시원한 생맥주, 신선한 제철 수족관 메뉴. 매일 14:00~24:00 영업 (032-465-1910)" />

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
				<c:set var="finalTitle" value="${brandTitle} | 만수6동 무료배달 · 치킨 · 제철회" />
			</c:when>
			<c:otherwise>
				<c:set var="finalTitle" value="${rawTitle} | ${brandTitle}" />
			</c:otherwise>
		</c:choose>
	</c:otherwise>
</c:choose>

<title><c:out value="${finalTitle}" /></title>
<meta name="description" content="<c:out value='${metaDesc}'/>" />
<link rel="canonical" href="https://hurank.kr/main.do" />

<!-- Open Graph -->
<meta property="og:type" content="website" />
<meta property="og:locale" content="ko_KR" />
<meta property="og:site_name" content="후랭크치킨" />
<meta property="og:title" content="<c:out value='${finalTitle}'/>" />
<meta property="og:description" content="<c:out value='${metaDesc}'/>" />
<meta property="og:url" content="https://hurank.kr/main.do" />
<meta property="og:image" content="https://hurank.kr/images/main/home-bg.png" />
<meta name="twitter:card" content="summary_large_image" />

<!-- 지역 검색 SEO (Restaurant JSON-LD) -->
<script type="application/ld+json">
{
  "@context": "https://schema.org",
  "@type": "Restaurant",
  "name": "후랭크치킨",
  "url": "https://hurank.kr/main.do",
  "image": "https://hurank.kr/images/main/shop-outer.png",
  "telephone": "+82-32-465-1910",
  "servesCuisine": ["치킨", "호프", "제철 해산물"],
  "address": {
    "@type": "PostalAddress",
    "streetAddress": "담방로21번길 55 뉴서울상가 1층",
    "addressLocality": "남동구",
    "addressRegion": "인천광역시",
    "addressCountry": "KR"
  },
  "openingHoursSpecification": [
    {
      "@type": "OpeningHoursSpecification",
      "dayOfWeek": ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"],
      "opens": "14:00",
      "closes": "24:00"
    }
  ]
}
</script>
<link rel="icon" type="image/svg+xml" href="<c:url value='/favicon.svg'><c:param name='v' value='20261226_4'/></c:url>">
<link rel="icon" href="<c:url value='/favicon.ico'/>" type="image/x-icon">
<link rel="apple-touch-icon" href="<c:url value='/apple-touch-icon.png'/>">
<link rel="icon" type="image/png" sizes="32x32" href="<c:url value='/favicon-32.png'/>">
<link rel="icon" type="image/png" sizes="16x16" href="<c:url value='/favicon-16.png'/>">

<c:set var="assetVer" value="20261226_4" />

<link rel="stylesheet" href="<c:url value='/css/main/jquery.fullpage.css'/>">
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/swiper@11/swiper-bundle.min.css">
<link rel="stylesheet" href="<c:url value='/css/common/common.css'><c:param name='v' value='${assetVer}'/></c:url>">

<script src="<c:url value='/js/common/jquery-3.7.1.min.js'/>"></script>
<script src="<c:url value='/js/main/jquery.fullpage.js'/>"></script>
<script src="https://cdn.jsdelivr.net/npm/swiper@11/swiper-bundle.min.js"></script>
<script src="<c:url value='/js/common/common.js'><c:param name='v' value='${assetVer}'/></c:url>"></script>

<c:if test="${not empty pageCss}">
	<link rel="stylesheet"
		href="<c:url value='${pageCss}'><c:param name='v' value='${assetVer}'/></c:url>">
</c:if>
</head>

<body class="hr-body hr-body--main">
	<jsp:include page="/WEB-INF/jsp/layout/header.jsp" />

	<div id="fullpage">
		<jsp:include page="${contentPage}" />
	</div>

	<jsp:include page="/WEB-INF/jsp/layout/footer.jsp" />
	<jsp:include page="/WEB-INF/jsp/main/popupModal.jsp" />

	<c:if test="${not empty pageJs}">
		<script
			src="<c:url value='${pageJs}'><c:param name='v' value='${assetVer}'/></c:url>"></script>
	</c:if>
</body>
</html>