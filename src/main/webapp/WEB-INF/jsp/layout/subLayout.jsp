<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <meta name="ctx" content="${pageContext.request.contextPath}" />
  <meta name="referrer" content="strict-origin-when-cross-origin">
  <meta http-equiv="X-UA-Compatible" content="IE=edge">
  <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no">
	<c:set var="brandTitle" value="후랭크치킨"/>
	<c:set var="rawTitle" value="${pageTitle}"/>
	<c:set var="finalTitle" value="${brandTitle}"/>
	
	<c:choose>
	  <c:when test="${pageType ne null and fn:startsWith(pageType, 'admin')}">
	    <c:choose>
	      <c:when test="${empty rawTitle}">
	        <c:set var="finalTitle" value="관리자 | ${brandTitle}"/>
	      </c:when>
	      <c:otherwise>
	        <c:set var="finalTitle" value="관리자 - ${rawTitle} | ${brandTitle}"/>
	      </c:otherwise>
	    </c:choose>
	  </c:when>
	
	  <c:otherwise>
	    <c:choose>
	      <c:when test="${rawTitle eq '메인' or fn:trim(rawTitle) eq ''}">
	        <c:set var="finalTitle" value="${brandTitle}"/>
	      </c:when>
	      <c:otherwise>
	        <c:set var="finalTitle" value="${rawTitle} | ${brandTitle}"/>
	      </c:otherwise>
	    </c:choose>
	  </c:otherwise>
	</c:choose>
	
	<title><c:out value="${finalTitle}"/></title>
	<link rel="icon" href="<c:url value='/favicon.ico'/>" type="image/x-icon">
	<link rel="apple-touch-icon" href="<c:url value='/apple-touch-icon.png'/>">
	
	<!-- (선택) png도 같이 명시하면 더 안정적 -->
	<link rel="icon" type="image/png" sizes="32x32" href="<c:url value='/favicon-32.png'/>">
	<link rel="icon" type="image/png" sizes="16x16" href="<c:url value='/favicon-16.png'/>">	

  <!-- 공통 CSS -->
  <link rel="stylesheet" href="<c:url value='/css/common/common.css'/>">
  <link rel="stylesheet" href="<c:url value='/css/xeicon/xeicon.min.css'/>">
  <!-- 페이지 전용 CSS (컨트롤러에서만 세팅) -->
  <c:if test="${not empty pageCss}">
    <link rel="stylesheet" href="<c:url value='${pageCss}'/>">
  </c:if>
	<c:if test="${not empty extraCss}">
	  <link rel="stylesheet" href="<c:url value='${extraCss}'/>" />
	</c:if>
  <!-- 공통 JS -->
  <script src="<c:url value='/js/common/jquery-3.7.1.min.js'/>"></script>  
  <script src="<c:url value='/js/common/common.js'/>"></script>  
</head>

<body class="hr-body page-${pageType}">
  <c:choose>
	  <c:when test="${not empty pageType and fn:startsWith(pageType, 'admin')}">
	    <jsp:include page="/WEB-INF/jsp/layout/adminHeader.jsp"/>
	  </c:when>
	  <c:otherwise>
	    <jsp:include page="/WEB-INF/jsp/layout/header.jsp"/>
	  </c:otherwise>
 </c:choose>


  <div class="hr-container">
    <main class="hr-content">
      <jsp:include page="${contentPage}" />
    </main>
  </div>

  <jsp:include page="/WEB-INF/jsp/layout/footer.jsp" />

  <c:if test="${not empty pageJs}">
    <script src="<c:url value='${pageJs}'/>"></script>
  </c:if>
	<c:if test="${not empty extraJs}">
	  <script src="<c:url value='${extraJs}'/>"></script>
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