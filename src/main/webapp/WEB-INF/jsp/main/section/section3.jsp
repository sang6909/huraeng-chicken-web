<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<section class="section s-signature" data-anchor="signature">
  <div class="wrap">
    <div class="kicker">SIGNATURE</div>

    <div class="sig-head">
      <h2 class="h2">후랭크 대표 메뉴</h2>

      <div class="sig-head__actions">
        <c:if test="${fn:length(menuPreviewList) > 1}">
          <button type="button"
                  class="sig-autoBtn js-sigAutoToggle"
                  aria-pressed="false"
                  title="자동 슬라이드 일시정지/재생">
            <span class="sig-autoBtn__ico" aria-hidden="true">⏸</span>
            <span class="sig-autoBtn__txt">일시정지</span>
          </button>
        </c:if>

        <a class="sig-head__link" href="<c:url value='/menu/list.do'/>">
          전체 메뉴 바로가기 →
        </a>
      </div>
    </div>

    <c:choose>
      <c:when test="${empty menuPreviewList}">
        <div class="sig-empty">
          <div class="sig-empty__title">대표 메뉴 준비중</div>
          <div class="sig-empty__desc">곧 맛있는 메뉴로 채워둘게요.</div>
        </div>
      </c:when>

      <c:otherwise>
        <div class="sig-swiperWrap">
          <div id="sigSwiper" class="swiper sig-swiper">
            <div class="swiper-wrapper">
              <c:forEach var="m" items="${menuPreviewList}">
                <div class="swiper-slide sig-slide">
                  <a class="sig-link" href="<c:url value='/menu/list.do'/>?focusMenuId=${m.menuId}">
                    <article class="sig-card">
                      <div class="sig-thumb">
                        <c:set var="imgSrc"
                               value="${empty m.imgViewUrl ? '/images/main/default-menu.png' : m.imgViewUrl}" />
                        <img class="sig-thumb__img"
                             src="<c:url value='${imgSrc}'/>"
                             alt="<c:out value='${m.menuName}'/>"
                             loading="lazy"
                             onerror="this.onerror=null; this.src='<c:url value='/images/main/default-menu.png'/>';" />

                        <span class="sig-badge">추천</span>

                        <c:if test="${m.soldoutYn eq 'Y'}">
                          <span class="sig-soldout">SOLD OUT</span>
                        </c:if>
                      </div>

                      <div class="sig-body">
                        <div class="sig-top">
                          <div class="sig-name"><c:out value="${m.menuName}"/></div>
                          <div class="sig-price">
                            <c:choose>
                              <c:when test="${m.marketPriceYn eq 'Y'}">
                                <span class="price"><c:out value="${empty m.priceText ? '시가' : m.priceText}"/></span>
                              </c:when>
                              <c:otherwise>
                                <span class="price"><fmt:formatNumber value="${m.menuPrice}" pattern="#,###"/>원</span>
                              </c:otherwise>
                            </c:choose>
                          </div>
                        </div>

                        <div class="sig-desc">
                          <c:choose>
                            <c:when test="${not empty m.menuDesc}">
                              <c:out value="${m.menuDesc}"/>
                            </c:when>
                            <c:otherwise>
                              겉바속촉 바삭함, 술안주로 딱!
                            </c:otherwise>
                          </c:choose>
                        </div>

                        <div class="sig-meta">
                          <span class="sig-id">#${m.menuId}</span>
                          <span class="sig-dot">·</span>
                          <span class="sig-meta__hint"><c:out value="${m.categoryName}"/></span>
                        </div>
                      </div>
                    </article>
                  </a>
                </div>
              </c:forEach>
            </div>

            <div class="swiper-pagination sig-pagination"></div>
          </div>

          <button type="button" class="sig-navBtn sig-navBtn--prev" aria-label="이전 메뉴"></button>
          <button type="button" class="sig-navBtn sig-navBtn--next" aria-label="다음 메뉴"></button>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</section>