<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="loginUser" value="${sessionScope.loginUser}" />
<c:set var="isAdmin" value="${not empty loginUser and loginUser.role eq 'ADMIN'}" />
<c:set var="isAuthPage" value="${pageType eq 'login' or pageType eq 'join'}" />
<c:set var="isBoardPage" value="${pageType eq 'notice' or pageType eq 'qna' or pageType eq 'faq'}" />
<c:set var="isHolidayPage" value="${pageType eq 'infoHoliday' or pageType eq 'calendar'}" />
<c:set var="isGamePage" value="${pageType eq 'eventGame'}" />

<header class="hr-header">
  <div class="hr-header__inner">

    <!-- 로고 -->
    <a class="hr-header__logo" href="<c:url value='/main.do'/>">
      <img class="hr-header__logoImg"
           src="<c:url value='/images/logo-huraeng.svg'><c:param name='v' value='20261226_4'/></c:url>"
           alt="후랭크치킨">
    </a>

    <!-- join/login 페이지: 미니 네비 -->
    <c:if test="${isAuthPage}">
      <div class="hr-header__miniNav">
        <a href="<c:url value='/main.do'/>" class="hr-miniLink">홈으로</a>

        <c:if test="${pageType eq 'login'}">
          <a href="<c:url value='/user/joinView.do'/>"
             class="hr-miniLink hr-miniLink--primary">회원가입</a>
        </c:if>

        <c:if test="${pageType eq 'join'}">
          <a href="<c:url value='/user/loginView.do'/>"
             class="hr-miniLink hr-miniLink--primary">로그인</a>
        </c:if>
      </div>
    </c:if>

    <!-- 상단 네비게이션 -->
    <c:if test="${not isAuthPage}">
      <nav class="hr-header__nav" aria-label="주 메뉴">
        <a href="<c:url value='/main.do'/>#home"
           <c:if test="${pageType eq 'main'}">class="js-go is-active" data-anchor="home"</c:if>>홈</a>

        <div class="hr-navItem hr-navItem--dropdown"
             <c:if test="${pageType eq 'menu'}">data-active="true"</c:if>>
          <a href="<c:url value='/menu/list.do'/>"
             class="hr-navLink"
             aria-haspopup="true"
             aria-expanded="false">메뉴 <span class="hr-navCaret" aria-hidden="true">▾</span></a>

          <div class="hr-dropdown" role="menu" aria-label="메뉴 카테고리">
            <a class="hr-dropdown__link"
               href="<c:url value='/menu/list.do'/>"
               <c:if test="${pageType eq 'menu' and empty param.categoryId}">data-active="true"</c:if>>
              전체 메뉴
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

        <a href="<c:url value='/main.do'/>#info"
           <c:if test="${pageType eq 'main'}">class="js-go" data-anchor="info"</c:if>>매장·배달</a>

        <a href="<c:url value='/main.do'/>#location"
           <c:if test="${pageType eq 'main'}">class="js-go" data-anchor="location"</c:if>>오시는길</a>

        <!-- 게시판 드롭다운 -->
        <div class="hr-navItem hr-navItem--dropdown"
             <c:if test="${isBoardPage}">data-active="true"</c:if>>
          <a href="<c:url value='/board/notice/list.do'/>"
             class="hr-navLink"
             aria-haspopup="true"
             aria-expanded="false">게시판 <span class="hr-navCaret" aria-hidden="true">▾</span></a>

          <div class="hr-dropdown" role="menu" aria-label="게시판 메뉴">
            <a class="hr-dropdown__link"
               href="<c:url value='/board/notice/list.do'/>"
               <c:if test="${pageType eq 'notice'}">data-active="true"</c:if>>
              공지사항
            </a>

            <a class="hr-dropdown__link"
               href="<c:url value='/board/qna/list.do'/>"
               <c:if test="${pageType eq 'qna' or pageType eq 'faq'}">data-active="true"</c:if>>
              Q&amp;A · FAQ
            </a>
          </div>
        </div>

        <a href="<c:url value='/holiday/view.do'/>"<c:if test="${isHolidayPage}"> class="is-active"</c:if>>휴무달력</a>

        <a href="<c:url value='/event/game.do'/>"
           class="hr-gnbGameLink<c:if test='${isGamePage}'> is-active</c:if>">
          아케이드 <span class="hr-betaBadge">BETA</span>
        </a>
      </nav>

      <!-- 우측 영역: 검색 + PC 유저 메뉴(드롭다운) + 모바일 햄버거 -->
      <div class="hr-header__right">
        <button type="button"
                class="hr-header__searchBtn js-openMenuSearch"
                aria-label="메뉴 검색 열기"
                aria-controls="hrSearchSheet"
                aria-expanded="false">
          <span aria-hidden="true">🔍</span>
          <span class="hr-header__searchTxt">메뉴검색</span>
        </button>

        <!-- PC용 유저 영역 -->
        <div class="hr-header__user hr-header__user--pcOnly">
          <c:choose>
            <c:when test="${empty loginUser}">
              <a class="hr-userLink" href="<c:url value='/user/loginView.do'/>">로그인</a>
              <a class="hr-userJoinBtn" href="<c:url value='/user/joinView.do'/>">회원가입</a>
            </c:when>
            <c:otherwise>
              <div class="hr-navItem hr-navItem--dropdown hr-userDrop"
                   <c:if test="${pageType eq 'mypage'}">data-active="true"</c:if>>
                <a href="<c:url value='/mypage/main.do'/>"
                   class="hr-userPill hr-navLink"
                   aria-haspopup="true"
                   aria-expanded="false">
                  <span class="hr-userPill__dot" aria-hidden="true"></span>
                  <span class="hr-userPill__name"><c:out value="${loginUser.userName}" /></span>
                  <span class="hr-navCaret" aria-hidden="true">▾</span>
                </a>

                <div class="hr-dropdown hr-dropdown--right" role="menu" aria-label="회원 메뉴">
                  <a class="hr-dropdown__link"
                     href="<c:url value='/mypage/main.do'/>"
                     <c:if test="${pageType eq 'mypage'}">data-active="true"</c:if>>
                    👤 마이페이지
                  </a>
                  <c:if test="${isAdmin}">
                    <a class="hr-dropdown__link hr-dropdown__link--admin"
                       href="<c:url value='/admin/main.do'/>">
                      🛠️ 관리자 페이지
                    </a>
                  </c:if>
                  <div class="hr-dropdown__sep" role="separator"></div>
                  <a class="hr-dropdown__link" href="<c:url value='/user/logout.do'/>">
                    🚪 로그아웃
                  </a>
                </div>
              </div>
            </c:otherwise>
          </c:choose>
        </div>

        <button type="button"
                class="hr-mobileMenuToggle"
                aria-label="전체 메뉴 열기"
                aria-expanded="false">
          ☰
        </button>
      </div>
    </c:if>
  </div>

  <!-- 모바일 전체메뉴 -->
  <c:if test="${not isAuthPage}">
    <div class="hr-mobileMenuOverlay"></div>

    <div class="hr-mobileMenuPanel">
      <div class="hr-mobileMenuTop">
        <strong>전체 메뉴</strong>
        <button type="button" class="hr-mobileMenuClose" aria-label="전체 메뉴 닫기">✕</button>
      </div>

      <form class="hr-mobileSearch" method="get" action="<c:url value='/menu/list.do'/>" role="search">
        <input type="search"
               name="keyword"
               class="hr-mobileSearch__input"
               value="<c:out value='${keyword}'/>"
               placeholder="어떤 메뉴를 찾으시나요?"
               maxlength="50"
               inputmode="search"
               enterkeyhint="search"
               autocomplete="off" />
        <button type="submit" class="hr-mobileSearch__btn">검색</button>
      </form>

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
             <c:if test="${pageType eq 'qna' or pageType eq 'faq'}"> class="is-active"</c:if>>
            Q&amp;A
          </a>

          <a href="<c:url value='/holiday/view.do'/>"
             data-ico="📅"
             <c:if test="${isHolidayPage}"> class="is-active"</c:if>>
            휴무달력
          </a>

          <a href="<c:url value='/main.do'/>#location" class="js-go" data-anchor="location" data-ico="📍">오시는길</a>

          <a href="<c:url value='/event/game.do'/>"
             class="hr-mGameLink hr-mGameLink--full<c:if test='${isGamePage}'> is-active</c:if>"
             data-ico="🎮">
            <span>황금 튀김 아케이드</span>
            <span class="hr-betaBadge">BETA</span>
          </a>
        </div>
      </div>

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

      <div class="hr-mobileMenuSection">
        <div class="hr-mobileMenuLabel">회원</div>
        <c:choose>
          <c:when test="${empty loginUser}">
            <a href="<c:url value='/user/loginView.do'/>" data-ico="🔐">로그인</a>
            <a href="<c:url value='/user/joinView.do'/>" data-ico="✨">회원가입</a>
          </c:when>
          <c:otherwise>
            <a href="<c:url value='/mypage/main.do'/>"
               <c:if test="${pageType eq 'mypage'}">class="is-active"</c:if>
               data-ico="👤">마이페이지 (<c:out value="${loginUser.userName}"/>)</a>
            <c:if test="${isAdmin}">
              <a href="<c:url value='/admin/main.do'/>" data-ico="🛠️">관리자</a>
            </c:if>
            <a href="<c:url value='/user/logout.do'/>" data-ico="🚪">로그아웃</a>
          </c:otherwise>
        </c:choose>
      </div>

      <div class="hr-mobileMenuSection">
        <div class="hr-mobileMenuLabel">메인 섹션</div>
        <a href="<c:url value='/main.do'/>#home" class="js-go" data-anchor="home" data-ico="🏠">홈</a>
        <a href="<c:url value='/main.do'/>#signature" class="js-go" data-anchor="signature" data-ico="🍗">대표 메뉴</a>
        <a href="<c:url value='/main.do'/>#info" class="js-go" data-anchor="info" data-ico="🍻">매장 · 배달 안내</a>
        <a href="<c:url value='/main.do'/>#location" class="js-go" data-anchor="location" data-ico="📍">오시는길</a>
      </div>
    </div>

    <!-- 전역 메뉴 검색 시트 -->
    <div class="hr-searchSheet" id="hrSearchSheet" aria-hidden="true">
      <div class="hr-searchSheet__backdrop js-closeMenuSearch"></div>

      <div class="hr-searchSheet__panel" role="dialog" aria-modal="true" aria-label="메뉴 검색">
        <div class="hr-searchSheet__head">
          <form class="hr-searchSheet__form js-menuSearchForm"
                method="get"
                action="<c:url value='/menu/list.do'/>"
                role="search">
            <span class="hr-searchSheet__ico" aria-hidden="true">🔍</span>
            <input type="search"
                   id="hrGlobalSearchInput"
                   name="keyword"
                   class="hr-searchSheet__input"
                   value="<c:out value='${keyword}'/>"
                   placeholder="메뉴명, 재료, 카테고리 검색"
                   maxlength="50"
                   inputmode="search"
                   enterkeyhint="search"
                   autocomplete="off" />
            <button type="submit" class="hr-searchSheet__submit">검색</button>
          </form>

          <button type="button" class="hr-searchSheet__close js-closeMenuSearch" aria-label="검색 닫기">✕</button>
        </div>

        <div class="hr-searchSheet__body">
          <div class="hr-searchSheet__suggest" id="hrSuggestSec" style="display:none;" role="listbox" aria-label="자동완성 메뉴">
            <div class="hr-suggestList" id="hrSuggestList"></div>
          </div>

          <div id="hrSearchDefaultSec">
            <div class="hr-searchSheet__sec" id="hrRecentSearchSec" style="display:none;">
              <div class="hr-searchSheet__secHead">
                <span>최근 검색어</span>
                <button type="button" class="hr-searchSheet__clearAll" id="hrClearRecentSearch">전체 삭제</button>
              </div>
              <div class="hr-searchSheet__chips" id="hrRecentSearchChips"></div>
            </div>

            <c:if test="${not empty categoryList}">
              <div class="hr-searchSheet__sec">
                <div class="hr-searchSheet__secHead">
                  <span>카테고리 바로가기</span>
                </div>
                <div class="hr-searchSheet__chips">
                  <a class="hr-searchChip" href="<c:url value='/menu/list.do'/>">전체 메뉴</a>
                  <c:forEach var="c" items="${categoryList}">
                    <c:url var="quickCatUrl" value="/menu/list.do">
                      <c:param name="categoryId" value="${c.categoryId}" />
                    </c:url>
                    <a class="hr-searchChip" href="${quickCatUrl}">
                      <c:out value="${c.categoryName}"/>
                    </a>
                  </c:forEach>
                </div>
              </div>
            </c:if>
          </div>
        </div>
      </div>
    </div>
  </c:if>
</header>