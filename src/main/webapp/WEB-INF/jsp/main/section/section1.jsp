<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<section class="section is-hero" data-anchor="home">

  <%-- 메인 상단 한줄 공지 --%>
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

  <div class="bg"
       style="--hero-bg-pc: url('<c:url value="/images/main/home-bg.png"/>');
              --hero-bg-mo: url('<c:url value="/images/main/home-bg-mo.png"/>');"></div>
  <div class="overlay"></div>

  <div class="wrap">
    <%-- 자동 오늘 영업 상태 배지 --%>
    <c:if test="${not empty storeStatusCode}">
      <a class="hr-storeStatus hr-storeStatus--hero
                ${storeStatusCode eq 'OPEN' ? 'is-open' : (storeStatusCode eq 'CLOSED' ? 'is-closed' : 'is-before')}"
         href="<c:url value='/holiday/view.do'/>"
         title="휴무달력 확인하기">
        <span class="hr-storeStatus__dot" aria-hidden="true"></span>
        <strong class="hr-storeStatus__label"><c:out value="${storeStatusLabel}"/></strong>
        <span class="hr-storeStatus__sep" aria-hidden="true">·</span>
        <span class="hr-storeStatus__detail"><c:out value="${storeStatusDetail}"/></span>
      </a>
    </c:if>

    <div class="kicker">HURANG CHICKEN · HOF</div>
    <div class="h1">바삭한 치킨, 제철 해산물<br/>오늘은 후랭크</div>
    <p class="p">
      주문 즉시 튀겨내는 치킨과 시원한 생맥주, 신선한 수족관 제철 메뉴까지.<br/>
      만수6동 배달비 무료 자체배달 · 전 메뉴 포장 가능합니다.
    </p>

    <div class="btns">
      <a class="btn primary js-go" href="#signature" data-anchor="signature">대표 메뉴 보기</a>
      <a class="btn js-go" href="#info" data-anchor="info">매장 · 배달 안내</a>
      <c:if test="${not empty livePopupList}">
        <button type="button" class="btn hr-heroPopupBtn js-openMainPopup">
          ✨ 제철·이벤트 보기 (${fn:length(livePopupList)})
        </button>
      </c:if>
    </div>

    <div class="badgeRow">
      <span class="badge">만수6동 배달비 무료</span>
      <span class="badge">전 메뉴 포장</span>
      <span class="badge">제철 수족관 메뉴</span>
      <span class="badge">상가 주차 가능</span>
    </div>
  </div>
</section>