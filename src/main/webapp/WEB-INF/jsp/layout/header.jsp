<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="loginUser" value="${sessionScope.loginUser}" />
<c:set var="isAdmin" value="${not empty loginUser and loginUser.role eq 'ADMIN'}" />

<header class="hr-header">
  <div class="hr-header__inner">


    <!-- =========================
         로고
    ========================= -->
    <a class="hr-header__logo" href="<c:url value='/main.do'/>">
      <img class="hr-header__logoImg"
           src="<c:url value='/images/logo-huraeng.svg'/>"
           alt="후랭크치킨">
    </a>
    
	<!-- join/login 페이지: 홈 + 반대 액션 -->
	<c:if test="${pageType eq 'login' or pageType eq 'join'}">
	  <div class="hr-header__miniNav">
	
	    <!-- 홈 -->
	    <a href="<c:url value='/main.do'/>" class="hr-miniLink">홈으로</a>
	
	    <!-- 로그인 페이지면 → 회원가입 -->
	    <c:if test="${pageType eq 'login'}">
	      <a href="<c:url value='/user/joinAgree.do'/>"
	         class="hr-miniLink hr-miniLink--primary">
	        회원가입
	      </a>
	    </c:if>
	
	    <!-- 회원가입 페이지면 → 로그인 -->
	    <c:if test="${pageType eq 'join'}">
	      <a href="<c:url value='/user/loginView.do'/>"
	         class="hr-miniLink hr-miniLink--primary">
	        로그인
	      </a>
	    </c:if>
	
	  </div>
	</c:if>
		
	    <!-- =========================
         모바일 전체메뉴 토글
         - main 에서만 보여줌 (너 기존 정책 유지)
    ========================= -->
    <c:if test="${pageType ne 'login' and pageType ne 'join'}">
      <button type="button"
              class="hr-mobileMenuToggle"
              aria-label="전체 메뉴 열기"
              aria-expanded="false">
        ☰
      </button>
    </c:if>

    <!-- =========================
         상단 네비게이션
         - join/login 에서는 숨김(심플)
         - main: 섹션은 fullpage 있으면 moveTo, 없으면 #anchor
         - sub/mypage: main.do#anchor 로 이동
    ========================= -->
    <c:if test="${pageType ne 'join' and pageType ne 'login'}">
      <nav class="hr-header__nav">
        <!-- 메인 섹션 -->
        <c:choose>
          <c:when test="${pageType eq 'main'}">
            <a href="<c:url value='/main.do'/>#home" class="js-go" data-anchor="home" data-ico="🏠">HOME</a>
            <a href="<c:url value='/main.do'/>#story" class="js-go" data-anchor="story" data-ico="📖">스토리</a>
			<div class="hr-navItem hr-navItem--dropdown"
			     <c:if test="${pageType eq 'menu'}">data-active="true"</c:if>>
			
			  <a href="<c:url value='/menu/list.do'/>"
			     class="hr-navLink"
			     aria-haspopup="true"
			     aria-expanded="false">
			    메뉴
			  </a>
			
			  <div class="hr-dropdown" role="menu" aria-label="메뉴 카테고리">
			    <a class="hr-dropdown__link"
			       href="<c:url value='/menu/list.do'/>"
			       <c:if test="${pageType eq 'menu' and empty param.categoryId}">data-active="true"</c:if>>
			      전체
			    </a>
			
			    <c:forEach var="c" items="${categoryList}">
			      <a class="hr-dropdown__link"
			         href="<c:url value='/menu/list.do'/>?categoryId=${c.categoryId}"
			         <c:if test="${param.categoryId eq c.categoryId}">data-active="true"</c:if>>
			        <c:out value="${c.categoryName}"/>
			      </a>
			    </c:forEach>
			  </div>
			</div>
            <a href="<c:url value='/main.do'/>#atmosphere" class="js-go" data-anchor="atmosphere" data-ico="🍻">분위기</a>
            <a href="<c:url value='/main.do'/>#location" class="js-go" data-anchor="location" data-ico="📍">오시는길</a>
          </c:when>
          <c:otherwise>
            <a href="<c:url value='/main.do'/>#home" data-ico="🏠">HOME</a>
            <a href="<c:url value='/main.do'/>#story" data-ico="📖">스토리</a>
			<div class="hr-navItem hr-navItem--dropdown"
			     <c:if test="${pageType eq 'menu'}">data-active="true"</c:if>>
			
			  <a href="<c:url value='/menu/list.do'/>"
			     class="hr-navLink"
			     aria-haspopup="true"
			     aria-expanded="false">
			    메뉴
			  </a>
			
			  <div class="hr-dropdown" role="menu" aria-label="메뉴 카테고리">
			    <a class="hr-dropdown__link"
			       href="<c:url value='/menu/list.do'/>"
			       <c:if test="${pageType eq 'menu' and empty param.categoryId}">data-active="true"</c:if>>
			      전체
			    </a>
			
			    <c:forEach var="c" items="${categoryList}">
			      <a class="hr-dropdown__link"
			         href="<c:url value='/menu/list.do'/>?categoryId=${c.categoryId}"
			         <c:if test="${param.categoryId eq c.categoryId}">data-active="true"</c:if>>
			        <c:out value="${c.categoryName}"/>
			      </a>
			    </c:forEach>
			  </div>
			</div>            
            <a href="<c:url value='/main.do'/>#atmosphere" data-ico="🍻">분위기</a>
            <a href="<c:url value='/main.do'/>#location" data-ico="📍">오시는길</a>
          </c:otherwise>
        </c:choose>

        <!-- 기능/콘텐츠 -->
		<c:set var="isBoardPage"
		       value="${pageType eq 'notice' or pageType eq 'qna'}" />
		
		<div class="hr-navItem hr-navItem--dropdown"
		     <c:if test="${isBoardPage}">data-active="true"</c:if>>
		  <a href="<c:url value='/board/notice/list.do'/>"
		     class="hr-navLink"
		     aria-haspopup="true"
		     aria-expanded="false">
		    게시판
		  </a>
		
		  <div class="hr-dropdown" role="menu" aria-label="게시판 메뉴">
		    <a class="hr-dropdown__link"
		       href="<c:url value='/board/notice/list.do'/>"
		       <c:if test="${pageType eq 'notice'}">data-active="true"</c:if>>
		      공지사항
		    </a>
		
		    <a class="hr-dropdown__link"
		       href="<c:url value='/board/qna/list.do'/>"
		       <c:if test="${pageType eq 'qna'}">data-active="true"</c:if>>
		      Q&amp;A
		    </a>
		
		  </div>
		</div>
        <a href="<c:url value='/holiday/view.do'/>"<c:if test="${pageType eq 'calendar'}"> class="is-active"</c:if>>휴무달력</a>
      </nav>
    </c:if>


	<!-- PC용 유저 메뉴 (login/join 에서는 미니네비로 대체하므로 숨김) -->
	<c:if test="${pageType ne 'login' and pageType ne 'join'}">
	  <div class="hr-header__user hr-header__user--pcOnly">
	    <c:choose>
	      <c:when test="${empty loginUser}">
	        <a href="<c:url value='/user/loginView.do'/>" data-ico="🔐">로그인</a>
	        <a href="<c:url value='/user/joinAgree.do'/>" data-ico="✨">회원가입</a>
	      </c:when>
	      <c:otherwise>
	        <span class="hr-header__userName"><c:out value="${loginUser.userName}" /></span>
	        <a href="<c:url value='/mypage/main.do'/>" data-ico="👤">마이페이지</a>
	        <a href="<c:url value='/user/logout.do'/>" data-ico="🚪">로그아웃</a>
	        <c:if test="${isAdmin}">
	          <a href="<c:url value='/admin/main.do'/>" data-ico="🛠️">관리자</a>
	        </c:if>
	      </c:otherwise>
	    </c:choose>
	  </div>
	</c:if>




  </div>

  <!-- =========================
       모바일 전체메뉴 (main에서만 렌더)
  ========================= -->
	<c:if test="${pageType ne 'login' and pageType ne 'join'}">
	  <div class="hr-mobileMenuOverlay"></div>
	
	  <div class="hr-mobileMenuPanel">
	    <div class="hr-mobileMenuTop">
	      <strong>전체 메뉴</strong>
	      <button type="button" class="hr-mobileMenuClose" aria-label="전체 메뉴 닫기">✕</button>
	    </div>

      <!-- 바로가기(타일) -->
      <div class="hr-mobileMenuSection hr-mobileMenuSection--tiles">
        <div class="hr-mobileMenuLabel">바로가기</div>

        <div class="hr-mobileMenuGrid">
          <a href="<c:url value='/main.do'/>" data-ico="🏠">홈</a>

          <a href="<c:url value='/menu/list.do'/>"
             data-ico="🍗"
             <c:if test="${pageType eq 'menu' and empty param.categoryId}"> class="is-active"</c:if>>
            전체메뉴
          </a>

          <a href="<c:url value='/board/notice/list.do'/>"
             data-ico="📣"
             <c:if test="${pageType eq 'notice'}"> class="is-active"</c:if>>
            공지사항
          </a>

          <a href="<c:url value='/board/qna/list.do'/>"
             data-ico="✉️"
             <c:if test="${pageType eq 'qna'}"> class="is-active"</c:if>>
            Q&amp;A
          </a>

          <a href="<c:url value='/holiday/view.do'/>"
             data-ico="📅"
             <c:if test="${pageType eq 'calendar'}"> class="is-active"</c:if>>
            휴무달력
          </a>

          <a href="<c:url value='/main.do'/>#location" class="js-go" data-anchor="location" data-ico="📍" data-ico="📍">오시는길</a>
        </div>
      </div>

      <!-- 메뉴 카테고리 -->
      <div class="hr-mobileMenuSection">
        <div class="hr-mobileMenuLabel">메뉴 카테고리</div>

        <a href="<c:url value='/menu/list.do'/>"
           data-ico="📋"
           <c:if test="${pageType eq 'menu' and empty param.categoryId}"> class="is-active"</c:if>>
          전체
        </a>

        <c:forEach var="c" items="${categoryList}">
          <a href="<c:url value='/menu/list.do'/>?categoryId=${c.categoryId}"
             data-ico="🍺"
             <c:if test="${param.categoryId eq c.categoryId}"> class="is-active"</c:if>>
            <c:out value="${c.categoryName}"/>
          </a>
        </c:forEach>
      </div>

<!-- 회원 -->
      <div class="hr-mobileMenuSection">
        <div class="hr-mobileMenuLabel">회원</div>
        <c:choose>
          <c:when test="${empty loginUser}">
            <a href="<c:url value='/user/loginView.do'/>" data-ico="🔐">로그인</a>
            <a href="<c:url value='/user/joinAgree.do'/>" data-ico="✨">회원가입</a>
          </c:when>
          <c:otherwise>
            <a href="<c:url value='/mypage/main.do'/>" data-ico="👤">마이페이지</a>
            <a href="<c:url value='/user/logout.do'/>" data-ico="🚪">로그아웃</a>
            <c:if test="${isAdmin}">
              <a href="<c:url value='/admin/main.do'/>" data-ico="🛠️">관리자</a>
            </c:if>
          </c:otherwise>
        </c:choose>
      </div>

      <!-- 메인 섹션 -->
      <div class="hr-mobileMenuSection">
        <div class="hr-mobileMenuLabel">메인 섹션</div>
        <a href="<c:url value='/main.do'/>#home" class="js-go" data-anchor="home" data-ico="🏠">HOME</a>
        <a href="<c:url value='/main.do'/>#story" class="js-go" data-anchor="story" data-ico="📖">스토리</a>
        <a href="<c:url value='/main.do'/>#signature" class="js-go" data-anchor="signature" data-ico="🍗">메뉴</a>
        <a href="<c:url value='/main.do'/>#atmosphere" class="js-go" data-anchor="atmosphere" data-ico="🍻">분위기</a>
        <a href="<c:url value='/main.do'/>#location" class="js-go" data-anchor="location" data-ico="📍">오시는길</a>
      </div>

    </div>
  </c:if>
</header>
