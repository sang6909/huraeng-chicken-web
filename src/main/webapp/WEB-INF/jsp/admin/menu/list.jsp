<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" uri="http://egovframework.gov/ctl/ui" %>

<div class="admin-page">
  <div class="admin-head">
    <div class="admin-head__left">
      <div class="admin-kicker">ADMIN · MENU</div>
      <h2 class="admin-title">메뉴 관리</h2>
      <p class="admin-desc">메뉴 노출, 품절, 추천 및 정렬 순서를 관리합니다.</p>
    </div>

    <div class="admin-head__right">
      <a class="btn btn--ghost" href="<c:url value='/admin/category/list.do'/>">카테고리 관리</a>
      <a class="btn btn--primary" href="<c:url value='/admin/menu/form.do'/>">+ 메뉴 등록</a>
    </div>
  </div>

  <!-- 검색 -->
  <form id="menuForm" class="filter" method="get" action="<c:url value='/admin/menu/list.do'/>">
    <input type="hidden" name="pageIndex" value="<c:out value='${search.pageIndex}'/>" />
    <select name="categoryId">
      <option value="">전체 카테고리</option>
      <c:forEach var="c" items="${categoryList}">
        <option value="${c.categoryId}" <c:if test="${search.categoryId == c.categoryId}">selected</c:if>>
          <c:out value="${c.categoryName}"/>
        </option>
      </c:forEach>
    </select>

    <input type="text" name="keyword" value="<c:out value='${search.keyword}'/>" placeholder="메뉴명/설명 검색"/>
    <button class="btn btn--ghost" type="submit">검색</button>
  </form>

  <!-- 리스트 -->
  <div class="admin-tableWrap">
    <table class="tbl">
      <thead>
        <tr>
          <th>카테고리</th>
          <th>메뉴명</th>
          <th>가격</th>
          <th>노출</th>
          <th>품절</th>
          <th>추천</th>
          <th>정렬</th>
          <th>관리</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach var="m" items="${list}">
          <tr data-id="${m.menuId}">
            <td><c:out value="${m.categoryName}"/></td>
            <td><c:out value="${m.menuName}"/></td>
            <td>
              <c:choose>
                <c:when test="${m.marketPriceYn eq 'Y'}">
                  <c:out value="${empty m.priceText ? '시가' : m.priceText}"/>
                </c:when>
                <c:otherwise>
                  <c:out value="${m.menuPrice}"/>
                </c:otherwise>
              </c:choose>
            </td>

            <td>
              <button type="button" class="chip js-visible">
                <c:out value="${m.visibleYn}"/>
              </button>
            </td>

            <td>
              <button type="button" class="chip js-soldout">
                <c:out value="${m.soldoutYn}"/>
              </button>
            </td>

            <td>
              <button type="button" class="chip js-signature">
                <c:out value="${m.signatureYn}"/>
              </button>
            </td>

            <td style="white-space:nowrap;">
              <input class="sort js-sort" type="number" value="${empty m.sortNo ? 9999 : m.sortNo}" min="0" />
              <button type="button" class="btn xs js-sort-save">저장</button>
            </td>

            <td>
              <a class="btn xs" href="<c:url value='/admin/menu/form.do?menuId=${m.menuId}'/>">수정</a>
            </td>
          </tr>
        </c:forEach>

        <c:if test="${empty list}">
          <tr><td colspan="8" class="empty">메뉴가 없습니다.</td></tr>
        </c:if>
      </tbody>
    </table>
  </div>

  <c:if test="${not empty paginationInfo and paginationInfo.totalRecordCount > 0}">
    <div class="paging">
      <ui:pagination paginationInfo="${paginationInfo}" type="text" jsFunction="goPage"/>
    </div>
  </c:if>
</div>