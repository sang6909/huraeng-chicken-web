<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:if test="${not empty livePopupList}">
  <c:set var="popupCount" value="${fn:length(livePopupList)}" />

  <div id="hrMainPopup"
       class="hr-popup"
       data-count="${popupCount}"
       aria-hidden="true"
       role="dialog"
       aria-modal="true"
       aria-label="제철 메뉴 및 매장 안내 팝업">

    <div class="hr-popup__backdrop js-popupClose"></div>

    <div class="hr-popup__dialog">
      <button type="button" class="hr-popup__closeX js-popupClose" aria-label="팝업 닫기">✕</button>

      <div class="swiper hr-popup__swiper" id="hrPopupSwiper">
        <div class="swiper-wrapper">
          <c:forEach var="p" items="${livePopupList}">
            <div class="swiper-slide hr-popup__slide">

              <c:choose>
                <c:when test="${not empty p.linkUrl}">
                  <c:choose>
                    <c:when test="${fn:startsWith(p.linkUrl, '/')}">
                      <c:url var="resolvedPopupLink" value="${p.linkUrl}" />
                    </c:when>
                    <c:otherwise>
                      <c:set var="resolvedPopupLink" value="${p.linkUrl}" />
                    </c:otherwise>
                  </c:choose>

                  <a class="hr-popup__mediaLink"
                     href="<c:out value='${resolvedPopupLink}'/>"
                     <c:if test="${p.linkTarget eq 'BLANK'}">target="_blank" rel="noopener noreferrer"</c:if>>
                    <c:if test="${not empty p.badgeText}">
                      <span class="hr-popup__badge"><c:out value="${p.badgeText}"/></span>
                    </c:if>
                    <img class="hr-popup__img"
                         src="<c:url value='${p.imgViewUrl}'/>"
                         alt="<c:out value='${p.title}'/>" />
                    <!-- <span class="hr-popup__linkHint">자세히 보기 →</span> -->
                  </a>
                </c:when>

                <c:otherwise>
                  <div class="hr-popup__media">
                    <c:if test="${not empty p.badgeText}">
                      <span class="hr-popup__badge"><c:out value="${p.badgeText}"/></span>
                    </c:if>
                    <img class="hr-popup__img"
                         src="<c:url value='${p.imgViewUrl}'/>"
                         alt="<c:out value='${p.title}'/>" />
                  </div>
                </c:otherwise>
              </c:choose>

            </div>
          </c:forEach>
        </div>

        <c:if test="${popupCount > 1}">
          <div class="swiper-button-prev hr-popup__arrow"></div>
          <div class="swiper-button-next hr-popup__arrow"></div>
          <div class="swiper-pagination hr-popup__pagination"></div>
        </c:if>
      </div>

      <div class="hr-popup__foot">
        <button type="button" class="hr-popup__footBtn hr-popup__footBtn--mute js-popupHideToday">
          오늘 하루 보지 않기
        </button>
        <span class="hr-popup__footDiv" aria-hidden="true"></span>
        <button type="button" class="hr-popup__footBtn js-popupClose">
          닫기
        </button>
      </div>
    </div>
  </div>
</c:if>