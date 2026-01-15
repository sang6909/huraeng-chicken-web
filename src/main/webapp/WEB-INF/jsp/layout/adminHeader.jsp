<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" />

<header class="hr-header admin">
  <div class="hr-header__inner">

    <!-- 로고: 관리자 메인 -->
    <a class="hr-header__logo" href="<c:url value='/admin/main.do'/>">
      <img class="hr-header__logoImg" src="<c:url value='/images/logo-huraeng-admin.svg'/>" alt="후랭크치킨">
    </a>

    <!-- 관리자 네비(필요 최소만) -->
    <nav class="hr-header__nav admin-nav">
      <a href="<c:url value='/admin/main.do'/>">대시보드</a>
      <a href="<c:url value='/admin/menu/list.do'/>">메뉴관리</a>
      <a href="<c:url value='/main.do'/>" target="_blank" rel="noopener">사이트 보기</a>
      <a href="<c:url value='/admin/notice/list.do'/>">한줄 공지 목록</a>
    </nav>
    
    <button type="button"
            class="admin-menuBtn"
            onclick="document.body.classList.toggle('adminMenuOpen')" aria-expanded="false">
      관리 메뉴
    </button>    

    <!-- 우측: 로그인 정보/로그아웃 -->
    <div class="hr-header__auth admin-auth">
      <span class="admin-badge">ADMIN</span>
      <c:if test="${not empty loginUser}">
        <span class="admin-user"><c:out value="${loginUser.userName}"/></span>
      </c:if>
      <a class="admin-logout" href="<c:url value='/user/logout.do'/>">로그아웃</a>
    </div>

  </div>
</header>

<c:if test="${empty loginUser or loginUser.role ne 'ADMIN'}">
  <script>
    location.href = "<c:url value='/user/loginView.do'/>";
  </script>
</c:if>
