<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<section class="section s-location" data-anchor="location">
  <div class="wrap split">

    <div class="loc-info">
      <div class="kicker">LOCATION</div>
      <h2 class="h2">오시는 길</h2>

      <div class="card loc-card">
        <div class="loc-card__top">
          <div class="t" style="margin:0;">후랭크치킨</div>

          <c:if test="${not empty storeStatusCode}">
            <span class="hr-storeStatus hr-storeStatus--sm
                         ${storeStatusCode eq 'OPEN' ? 'is-open' : (storeStatusCode eq 'CLOSED' ? 'is-closed' : 'is-before')}">
              <span class="hr-storeStatus__dot" aria-hidden="true"></span>
              <c:out value="${storeStatusLabel}"/>
            </span>
          </c:if>
        </div>

        <div class="loc-row">
          <span class="loc-label">주소</span>
          <div class="loc-val">
            <span>인천 남동구 담방로21번길 55 뉴서울상가 1층</span>
            <button type="button"
                    class="loc-copyBtn js-copyText"
                    data-copy="인천 남동구 담방로21번길 55 뉴서울상가 1층">
              복사
            </button>
          </div>
        </div>

        <div class="loc-row">
          <span class="loc-label">영업시간</span>
          <div class="loc-val">
            <span>매일 14:00 ~ 24:00 <em class="loc-muted">(공휴일 정상영업 · 쉬는시간 없음)</em></span>
            <c:if test="${not empty nextHolidayLabel}">
              <div class="loc-holidayHint">
                다음 임시휴무 예정: <strong><c:out value="${nextHolidayLabel}"/></strong>
              </div>
            </c:if>
          </div>
        </div>

        <div class="loc-row">
          <span class="loc-label">전화</span>
          <div class="loc-val">
            <a class="loc-tel" href="tel:032-465-1910">032-465-1910</a>
            <a class="loc-subLink" href="<c:url value='/holiday/view.do'/>">휴무달력 보기 →</a>
          </div>
        </div>

        <div class="loc-row">
          <span class="loc-label">이용안내</span>
          <div class="loc-val loc-muted">
            만수6동 자체배달 무료(현금·계좌이체) · 전 메뉴 포장 · 상가 주차 가능
          </div>
        </div>
      </div>

      <div class="btns">
        <a class="btn primary" href="${kakaoSearchUrl}" target="_blank" rel="noopener noreferrer">카카오맵 길찾기</a>
        <a class="btn" href="${naverSearchUrl}" target="_blank" rel="noopener noreferrer">네이버지도 길찾기</a>
      </div>
    </div>

    <!-- 우측: 약도 / 매장 외관 탭 전환 -->
    <div class="loc-media">
      <div class="loc-tabs" role="tablist" aria-label="위치 보기 전환">
        <button type="button"
                class="loc-tab js-locTab is-active"
                role="tab"
                aria-selected="true"
                data-target="locPanelMap">
          🗺️ 약도 보기
        </button>
        <button type="button"
                class="loc-tab js-locTab"
                role="tab"
                aria-selected="false"
                data-target="locPanelPhoto">
          🏪 매장 외관
        </button>
      </div>

      <div id="locPanelMap" class="loc-panel is-active" role="tabpanel">
        <iframe class="loc-mapFrame"
                title="후랭크치킨 위치 약도"
                loading="lazy"
                referrerpolicy="no-referrer-when-downgrade"
                src="https://maps.google.com/maps?q=%EC%9D%B8%EC%B2%9C%20%EB%82%A8%EB%8F%99%EA%B5%AC%20%EB%8B%B4%EB%B0%A9%EB%A1%9C21%EB%B2%88%EA%B8%B8%2055&t=&z=17&ie=UTF8&iwloc=&output=embed">
        </iframe>
      </div>

      <div id="locPanelPhoto" class="loc-panel" role="tabpanel" hidden>
        <img class="loc-photo"
             src="<c:url value='/images/main/shop-outer.png'/>"
             alt="후랭크치킨 매장 외관" />
      </div>
    </div>

  </div>
</section>