<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<div class="menu-page">
  <div class="menu-wrap">

    <!-- 헤더 -->
    <div class="menu-head">
      <div class="menu-kicker">MENU</div>
      <h2 class="menu-title">메뉴</h2>
      <p class="menu-sub">후랭크의 대표 메뉴를 한눈에 확인하세요.</p>
    </div>

    <!-- 카테고리 탭(컨트롤러에서 categoryList 내려준다고 가정) -->
    <div class="menu-tabs">
      <a class="menu-tab<c:if test='${empty param.categoryId}'> is-active</c:if>"
         href="<c:url value='/menu/list.do'/>">전체</a>

      <c:forEach var="c" items="${categoryList}">
        <a class="menu-tab<c:if test='${param.categoryId eq c.categoryId}'> is-active</c:if>"
           href="<c:url value='/menu/list.do'/>?categoryId=${c.categoryId}">
          <c:out value="${c.categoryName}"/>
        </a>
      </c:forEach>
    </div>

    <!-- 카드 그리드 -->
    <div class="menu-grid">
      <c:choose>
        <c:when test="${empty menuList}">
          <div class="menu-empty">
            <div class="menu-empty__t">메뉴 준비중</div>
            <div class="menu-empty__d">곧 맛있는 메뉴로 채워둘게요.</div>
          </div>
        </c:when>

        <c:otherwise>
          <c:forEach var="m" items="${menuList}">
            <c:set var="imgSrc" value="${empty m.imgViewUrl ? '/images/main/default-menu.png' : m.imgViewUrl}" />

			<article class="menu-card"
			         id="menu-${m.menuId}"
			         role="button"
			         tabindex="0"
			         data-menu-id="${m.menuId}"
			         data-name="<c:out value='${m.menuName}'/>"
			         data-price="${m.menuPrice}"
					 data-market-price="${m.marketPriceYn}"
					 data-price-text="<c:out value='${m.priceText}'/>"			         
			         data-desc="<c:out value='${empty m.menuDesc ? "겉바속촉 바삭함, 술안주로 딱!" : m.menuDesc}'/>"
			         data-cat="<c:out value='${m.categoryName}'/>"
			         data-img="<c:url value='${imgSrc}'/>"
			         data-soldout="${m.soldoutYn}">
              <div class="menu-thumb">
                <img src="<c:url value='${imgSrc}'/>" alt="${m.menuName}" loading="lazy" onerror="this.onerror=null; this.src='<c:url value='/images/main/default-menu.png'/>';"/>

                <c:if test="${m.soldoutYn eq 'Y'}">
                  <span class="menu-badge is-soldout">SOLD OUT</span>
                </c:if>
                <span class="menu-badge is-cat"><c:out value="${m.categoryName}"/></span>
              </div>

              <div class="menu-body">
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

                <div class="menu-desc">
                  <c:choose>
                    <c:when test="${not empty m.menuDesc}">
                      <c:out value="${m.menuDesc}"/>
                    </c:when>
                    <c:otherwise>겉바속촉 바삭함, 술안주로 딱!</c:otherwise>
                  </c:choose>
                </div>

                <div class="menu-meta">
                  <span>#${m.menuId}</span>
                  <span class="dot">·</span>
                  <span>포장/매장</span>
                </div>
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

      <div class="hr-modal__meta">
        <span id="menuModalId"></span>
        <span class="dot">·</span>
        <span>포장/매장</span>
      </div>
    </div>
  </div>
</div>

<!-- focusMenuId 처리: 메인에서 넘어온 메뉴 강조 + 스크롤 -->
<script>
(function(){
  var id = "${param.focusMenuId}";
  if(!id) return;
  var el = document.getElementById("menu-" + id);
  if(!el) return;
  el.classList.add("is-focus");
  el.scrollIntoView({behavior:"smooth", block:"center"});
})();
</script>
