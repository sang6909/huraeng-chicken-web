<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<section class="section is-hero" data-anchor="home">

  <%-- 메인 상단 공지  --%>
  <c:if test="${not empty liveBanner}">
    <div class="hr-topNotice hr-topNotice--hero" role="region" aria-label="공지">
      <div class="hr-topNotice__inner">
        <c:choose>
          <c:when test="${not empty liveBanner.linkUrl}">
            <a class="hr-topNotice__link"
               href="<c:out value='${liveBanner.linkUrl}'/>"
               <c:if test="${liveBanner.linkTarget eq 'BLANK'}">target="_blank" rel="noopener noreferrer"</c:if>>
              <span class="hr-topNotice__badge">공지</span>
              <span class="hr-topNotice__msg"><c:out value="${liveBanner.message}"/></span>
              <span class="hr-topNotice__cta">자세히</span>
            </a>
          </c:when>

          <c:otherwise>
            <div class="hr-topNotice__plain">
              <span class="hr-topNotice__badge">공지</span>
              <span class="hr-topNotice__msg"><c:out value="${liveBanner.message}"/></span>
            </div>
          </c:otherwise>
        </c:choose>

        <button type="button" class="hr-topNotice__close" aria-label="공지 닫기">×</button>
      </div>
    </div>
  </c:if>

  <div class="bg" style="background-image:url('<c:url value="/images/main/home-bg.png"/>');"></div>
  <div class="overlay"></div>

  <div class="wrap">
    <div class="kicker">HURANG CHICKEN · HOF</div>
    <div class="h1">바삭한 치킨, 시원한 맥주<br/>오늘은 후랭크</div>
    <p class="p">
      퇴근 후 한 잔, 친구와 한 판. 부담 없이 들어와서<br/>
      가장 맛있는 순간만 챙겨가세요.
    </p>

    <div class="btns">
      <a class="btn primary" href="#signature">메뉴 보기</a>
      <a class="btn" href="#location">오시는 길</a>
    </div>

    <div class="badgeRow">
      <span class="badge">생맥주 관리</span>
      <span class="badge">편안한 분위기</span>
      <span class="badge">포장/배달</span>
    </div>
  </div>
</section>


