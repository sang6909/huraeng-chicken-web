<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<div class="menu-page" data-focus-menu-id="<c:out value='${focusMenuId}'/>">
  <div class="menu-wrap">

    <!-- 헤더 -->
    <div class="menu-head">
      <div class="menu-kicker">MENU</div>
      <div class="menu-head__row">
        <h2 class="menu-title">메뉴</h2>
        <span class="menu-count">총 <strong>${fn:length(menuList)}</strong>개</span>
      </div>
      <p class="menu-sub">후랭크치킨의 메뉴를 한눈에 확인하세요. (전 메뉴 포장 · 만수6동 배달비 무료)</p>
    </div>

    <!-- 검색바 + 카테고리 탭 -->
    <div class="menu-controls">
      <form id="menuPageSearchForm"
            class="menu-search"
            method="get"
            action="<c:url value='/menu/list.do'/>"
            role="search">
        <c:if test="${not empty categoryId}">
          <input type="hidden" name="categoryId" value="${categoryId}" />
        </c:if>

        <div class="menu-search__box">
          <span class="menu-search__ico" aria-hidden="true">🔍</span>
          <input type="search"
                 id="menuPageSearchInput"
                 name="keyword"
                 class="menu-search__input"
                 value="<c:out value='${keyword}'/>"
                 placeholder="메뉴명, 설명, 카테고리 검색"
                 maxlength="50"
                 inputmode="search"
                 enterkeyhint="search"
                 autocomplete="off" />

          <c:if test="${not empty keyword}">
            <c:url var="clearKeywordUrl" value="/menu/list.do">
              <c:if test="${not empty categoryId}">
                <c:param name="categoryId" value="${categoryId}" />
              </c:if>
            </c:url>
            <a class="menu-search__clear" href="${clearKeywordUrl}" aria-label="검색어 지우기">✕</a>
          </c:if>

          <button type="submit" class="menu-search__btn">검색</button>
        </div>

        <!-- 자동완성 드롭다운 -->
        <div class="menu-suggest" id="menuPageSuggest" style="display:none;" role="listbox" aria-label="메뉴 자동완성">
          <div class="hr-suggestList" id="menuPageSuggestList"></div>
        </div>
      </form>

      <!-- 카테고리 탭 (검색어 유지) -->
      <div class="menu-tabs" role="tablist" aria-label="메뉴 카테고리">
        <c:url var="allTabUrl" value="/menu/list.do">
          <c:if test="${not empty keyword}">
            <c:param name="keyword" value="${keyword}" />
          </c:if>
        </c:url>
        <a class="menu-tab<c:if test='${empty categoryId}'> is-active</c:if>" href="${allTabUrl}">전체</a>

        <c:forEach var="c" items="${categoryList}">
          <c:url var="catTabUrl" value="/menu/list.do">
            <c:param name="categoryId" value="${c.categoryId}" />
            <c:if test="${not empty keyword}">
              <c:param name="keyword" value="${keyword}" />
            </c:if>
          </c:url>
          <a class="menu-tab<c:if test='${categoryId eq c.categoryId}'> is-active</c:if>" href="${catTabUrl}">
            <c:out value="${c.categoryName}"/>
          </a>
        </c:forEach>
      </div>
    </div>

    <!-- 검색 결과 상태바 -->
    <c:if test="${not empty keyword}">
      <div class="menu-searchStatus">
        <span>
          <strong>"<c:out value='${keyword}'/>"</strong> 검색 결과
          <strong>${fn:length(menuList)}</strong>건
        </span>
        <a class="menu-searchStatus__reset" href="<c:url value='/menu/list.do'/>">초기화</a>
      </div>
    </c:if>

    <!-- 카드 그리드 (PC: 카드형 / 모바일: 가로 리스트형) -->
    <div class="menu-grid">
      <c:choose>
        <c:when test="${empty menuList}">
          <div class="menu-empty">
            <c:choose>
              <c:when test="${not empty keyword}">
                <div class="menu-empty__t">검색 결과가 없습니다</div>
                <div class="menu-empty__d">"<c:out value='${keyword}'/>"와 일치하는 메뉴를 찾지 못했어요.</div>
                <a class="menu-empty__btn" href="<c:url value='/menu/list.do'/>">전체 메뉴 보기</a>
              </c:when>
              <c:otherwise>
                <div class="menu-empty__t">메뉴 준비중</div>
                <div class="menu-empty__d">곧 맛있는 메뉴로 채워둘게요.</div>
              </c:otherwise>
            </c:choose>
          </div>
        </c:when>

        <c:otherwise>
          <c:forEach var="m" items="${menuList}">
            <c:set var="imgSrc" value="${empty m.imgViewUrl ? '/images/main/default-menu.png' : m.imgViewUrl}" />
            <c:set var="trimmedDesc" value="${fn:trim(m.menuDesc)}" />

            <article class="menu-card<c:if test='${m.soldoutYn eq "Y"}'> is-soldout</c:if>"
                     id="menu-${m.menuId}"
                     role="button"
                     tabindex="0"
                     data-menu-id="${m.menuId}"
                     data-name="<c:out value='${m.menuName}'/>"
                     data-price="${m.menuPrice}"
                     data-market-price="${m.marketPriceYn}"
                     data-price-text="<c:out value='${m.priceText}'/>"
                     data-desc="<c:out value='${trimmedDesc}'/>"
                     data-cat="<c:out value='${m.categoryName}'/>"
                     data-img="<c:url value='${imgSrc}'/>"
                     data-soldout="${m.soldoutYn}">

              <div class="menu-thumb">
                <img src="<c:url value='${imgSrc}'/>"
                     alt="<c:out value='${m.menuName}'/>"
                     loading="lazy"
                     onerror="this.onerror=null; this.src='<c:url value='/images/main/default-menu.png'/>';" />

                <span class="menu-badge is-cat"><c:out value="${m.categoryName}"/></span>

                <c:if test="${m.soldoutYn eq 'Y'}">
                  <span class="menu-badge is-soldout">품절</span>
                </c:if>
              </div>

              <div class="menu-body">
                <div class="menu-catInline">
                  <c:out value="${m.categoryName}"/>
                  <c:if test="${m.soldoutYn eq 'Y'}">
                    <span class="menu-soldoutTxt">· 품절</span>
                  </c:if>
                </div>

                <div class="menu-row">
                  <div class="menu-name"><c:out value="${m.menuName}"/></div>
                  <div class="menu-price">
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

                <c:if test="${not empty trimmedDesc}">
                  <div class="menu-desc"><c:out value="${trimmedDesc}"/></div>
                </c:if>
              </div>
            </article>
          </c:forEach>
        </c:otherwise>
      </c:choose>
    </div>

  </div>
</div>

<!-- 메뉴 상세 모달 -->
<div class="hr-modal" id="menuModal" aria-hidden="true">
  <div class="hr-modal__backdrop" data-close="1"></div>

  <div class="hr-modal__panel" role="dialog" aria-modal="true" aria-labelledby="menuModalTitle" tabindex="-1">
    <button type="button" class="hr-modal__close" aria-label="닫기" data-close="1">✕</button>

    <div class="hr-modal__thumb">
      <img id="menuModalImg" src="" alt="" loading="lazy">
      <span class="hr-modal__badge" id="menuModalCat"></span>
      <span class="hr-modal__badgeSoldout" id="menuModalSoldout" style="display:none;">SOLD OUT</span>
    </div>

    <div class="hr-modal__body">
      <div class="hr-modal__row">
        <h3 class="hr-modal__title" id="menuModalTitle"></h3>
        <div class="hr-modal__price" id="menuModalPrice"></div>
      </div>

      <p class="hr-modal__desc" id="menuModalDesc"></p>

      <div class="hr-modal__notice">
        🛵 만수6동 배달비 무료 (현금·계좌이체) · 🥡 전 메뉴 포장 가능
      </div>

      <div class="hr-modal__actions">
        <a class="hr-modal__callBtn" href="tel:032-465-1910">
          📞 전화 주문 · 문의 (032-465-1910)
        </a>
      </div>
    </div>
  </div>
</div>

<!-- focusMenuId 처리 (XSS 안전 버전) -->
<script>
(function(){
  var page = document.querySelector(".menu-page");
  var id = page ? page.getAttribute("data-focus-menu-id") : "";
  if(!id || !/^\d+$/.test(id)) return;
  var el = document.getElementById("menu-" + id);
  if(!el) return;
  el.classList.add("is-focus");
  el.scrollIntoView({behavior:"smooth", block:"center"});
})();
</script>