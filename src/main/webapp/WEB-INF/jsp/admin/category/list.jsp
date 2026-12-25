<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="admin-wrap">
  <div class="admin-head">
    <div>
      <div class="admin-kicker">ADMIN</div>
      <h2 class="admin-title">카테고리 관리</h2>
      <p class="admin-desc">카테고리 등록/정렬/사용여부를 관리합니다.</p>
    </div>
  </div>

  <div class="admin-card">
    <h3 class="admin-h3">카테고리 등록/수정</h3>

    <form method="post" action="<c:url value='/admin/category/save.do'/>" id="catForm" class="admin-form">
      <input type="hidden" name="categoryId" id="categoryId" />

      <div class="admin-formRow">
        <label class="admin-label" for="categoryName">카테고리명</label>
        <input class="admin-input" type="text" name="categoryName" id="categoryName" maxlength="60" required />
      </div>

      <div class="admin-formRow">
        <label class="admin-label" for="sortNo">정렬순서</label>
        <input class="admin-input" type="number" name="sortNo" id="sortNo" value="0" />
      </div>

      <div class="admin-formRow">
        <label class="admin-label" for="useYn">사용여부</label>
        <select class="admin-select" name="useYn" id="useYn">
          <option value="Y">사용</option>
          <option value="N">미사용</option>
        </select>
      </div>

      <div class="admin-formActions">
        <button type="submit" class="btn btn--primary">저장</button>
        <button type="button" id="btnReset" class="btn btn--ghost">초기화</button>
      </div>
    </form>
  </div>

  <div class="admin-card">
    <div class="admin-section__head">
      <h3 class="admin-h3">목록</h3>
      <p class="admin-p">정렬순서(SORT_NO) 기준으로 노출됩니다.</p>
    </div>

    <div class="admin-tableWrap">
      <table class="admin-table">
        <thead>
          <tr>
            <th style="width:90px;">ID</th>
            <th>카테고리명</th>
            <th style="width:120px;">정렬</th>
            <th style="width:120px;">사용</th>
            <th style="width:180px;">작업</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="c" items="${list}">
            <tr data-id="${c.categoryId}">
              <td>${c.categoryId}</td>
              <td class="td-name"><c:out value="${c.categoryName}"/></td>
              <td class="td-sort">${c.sortNo}</td>
              <td class="td-use">
                <span class="admin-pill ${c.useYn eq 'Y' ? 'is-on' : 'is-off'}">${c.useYn}</span>
              </td>
              <td style="white-space:nowrap;">
                <button type="button" class="btn btn--ghost btnEdit">수정</button>
                <button type="button" class="btn btn--ghost btnToggle">
                  <c:choose>
                    <c:when test="${c.useYn eq 'Y'}">미사용</c:when>
                    <c:otherwise>사용</c:otherwise>
                  </c:choose>
                </button>
              </td>
            </tr>
          </c:forEach>

          <c:if test="${empty list}">
            <tr><td colspan="5" style="text-align:center; opacity:.7;">카테고리가 없습니다.</td></tr>
          </c:if>
        </tbody>
      </table>
    </div>
  </div>
</div>