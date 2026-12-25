<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="isAdminPage" value="${not empty pageType and fn:startsWith(pageType, 'admin')}" />
<c:set var="isAuthPage" value="${pageType eq 'login' or pageType eq 'join'}" />
<c:set var="showMobileBar" value="${not isAdminPage and not isAuthPage}" />

<footer class="hr-footer ${showMobileBar ? 'has-mobileBar' : ''}">
  <button type="button" class="hr-footer__toggle" aria-expanded="false">
    사업자정보 / 약관 보기
  </button>

  <!-- PC 기본 하단 바 -->
  <div class="hr-footer__mini">
    <strong>후랭크치킨</strong>
    <span>&nbsp;인천 남동구 담방로21번길 55&nbsp;</span>
    <span>032-465-1910</span>
  </div>

  <!-- 모바일 하단 고정 4버튼 액션바 -->
  <c:if test="${showMobileBar}">
    <nav class="hr-mobileBar" aria-label="모바일 빠른 메뉴">
      <a class="hr-mobileBar__item hr-mobileBar__item--call" href="tel:032-465-1910">
        <span class="hr-mobileBar__ico" aria-hidden="true">📞</span>
        <span class="hr-mobileBar__txt">전화</span>
      </a>

      <a class="hr-mobileBar__item ${pageType eq 'menu' ? 'is-active' : ''}" href="<c:url value='/menu/list.do'/>">
        <span class="hr-mobileBar__ico" aria-hidden="true">🍗</span>
        <span class="hr-mobileBar__txt">메뉴</span>
      </a>

      <button type="button"
              class="hr-mobileBar__item js-openDeliverySheet"
              aria-controls="hrDeliverySheet"
              aria-expanded="false">
        <span class="hr-mobileBar__ico" aria-hidden="true">🛵</span>
        <span class="hr-mobileBar__txt">배달안내</span>
      </button>

      <a class="hr-mobileBar__item ${pageType eq 'main' ? 'js-go' : ''}"
         href="<c:url value='/main.do'/>#location"
         data-anchor="location">
        <span class="hr-mobileBar__ico" aria-hidden="true">📍</span>
        <span class="hr-mobileBar__txt">오시는길</span>
      </a>
    </nav>
  </c:if>

  <!-- 슬라이드업 사업자정보 패널 -->
  <div class="hr-footer__panel" aria-hidden="true">
    <div class="hr-footer__inner">
      <div class="hr-footer__cols">
        <div class="hr-footer__col">
          <div class="hr-footer__title">사업자정보</div>
          <div class="hr-footer__text">
            상호명: 후랭크치킨<br/>
            대표자: 문○희<br/>
            사업자등록번호: 131-06-85396<br/>
            주소: 인천 남동구 담방로21번길 55 뉴서울상가 1층 후랭크치킨<br/>
            전화번호: <a href="tel:032-465-1910">032-465-1910</a><br/>
            홈페이지 문의: <a href="mailto:huraengk.shop@gmail.com">huraengk.shop@gmail.com</a>
          </div>
        </div>

        <div class="hr-footer__col">
          <div class="hr-footer__title">정책</div>
          <div class="hr-footer__links">
            <a href="<c:url value='/policy/terms.do'/>">이용약관</a>
            <a href="<c:url value='/policy/privacy.do'/>">개인정보처리방침</a>
          </div>
        </div>
      </div>

      <div class="hr-footer__copy">© 2026 Huraengk. All rights reserved.</div>
    </div>
  </div>
</footer>

<!-- 카카오톡 1:1 상담 플로팅 버튼 + 배달안내 바텀시트 -->
<c:if test="${showMobileBar}">
  <a class="hr-kakaoFab"
     href="https://pf.kakao.com/_YiMkX/chat"
     target="_blank"
     rel="noopener noreferrer"
     aria-label="후랭크치킨 카카오톡 1:1 문의">
    <svg class="hr-kakaoFab__ico" viewBox="0 0 24 24" aria-hidden="true">
      <path fill="currentColor" d="M12 3C6.48 3 2 6.58 2 11c0 2.84 1.87 5.33 4.68 6.75l-.95 3.55c-.08.3.25.54.51.37l4.23-2.81c.5.07 1.01.14 1.53.14 5.52 0 10-3.58 10-8s-4.48-8-10-8z"/>
    </svg>
    <span class="hr-kakaoFab__txt">카톡 문의</span>
  </a>

  <div id="hrDeliverySheet" class="hr-sheet" aria-hidden="true" role="dialog" aria-modal="true" aria-label="배달 및 매장 이용안내">
    <div class="hr-sheet__backdrop js-closeDeliverySheet"></div>

    <div class="hr-sheet__panel">
      <div class="hr-sheet__head">
        <strong>🛵 만수6동 배달 · 이용 안내</strong>
        <button type="button" class="hr-sheet__close js-closeDeliverySheet" aria-label="닫기">✕</button>
      </div>

      <div class="hr-sheet__body">
        <div class="hr-sheet__highlight">
          만수6동 전 지역 <strong>배달비 무료</strong> 자체배달 운영중!
        </div>

        <ul class="hr-sheet__list">
          <li>
            <strong>배달 구역</strong>
            <span>인천 남동구 만수6동 전용 (배달앱 미운영)</span>
          </li>
          <li>
            <strong>결제 안내</strong>
            <span>배달 시 카드 단말기 미보유로 <b>현금 · 계좌이체</b>만 가능합니다. (전화 주문 시 안내)</span>
          </li>
          <li>
            <strong>영업 시간</strong>
            <span>매일 14:00 ~ 24:00 (공휴일 정상영업 · 쉬는시간 없음)</span>
          </li>
          <li>
            <strong>포장 · 주차</strong>
            <span>전 메뉴 포장 가능 · 뉴서울상가 주차 가능 · 아담한 소규모 매장</span>
          </li>
        </ul>

        <div class="hr-sheet__actions">
          <a class="hr-sheet__callBtn" href="tel:032-465-1910">
            📞 전화로 바로 주문하기 (032-465-1910)
          </a>
          <button type="button"
                  class="hr-sheet__copyBtn js-copyText"
                  data-copy="인천 남동구 담방로21번길 55 뉴서울상가 1층">
            주소 복사하기
          </button>
        </div>
      </div>
    </div>
  </div>
</c:if>