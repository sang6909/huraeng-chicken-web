<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="isEdit" value="${not empty vo.bannerId}" />

<div class="admin-page">
  <div class="admin-head">
    <div class="admin-head__left">
      <div class="admin-kicker">ADMIN · NOTICE</div>
      <h2 class="admin-title">
        <c:choose>
          <c:when test="${isEdit}">메인 공지 수정</c:when>
          <c:otherwise>메인 공지 등록</c:otherwise>
        </c:choose>
      </h2>
      <p class="admin-desc">메인 상단 한줄 공지/휴무 문구를 설정합니다.</p>
    </div>

    <div class="admin-head__right">
      <a class="btn btn--ghost" href="<c:url value='/admin/notice/list.do'/>">목록</a>
    </div>
  </div>

  <div class="admin-card">
    <form id="bannerForm"
          method="post"
          action="<c:url value='${isEdit ? "/admin/notice/update.do" : "/admin/notice/insert.do"}'/>"
          autocomplete="off">

      <c:if test="${isEdit}">
        <input type="hidden" name="bannerId" value="<c:out value='${vo.bannerId}'/>"/>
      </c:if>

      <div class="form-row">
        <label class="form-label" for="bannerMsg">문구(필수)</label>
        <input class="form-input" id="bannerMsg" type="text" name="message"
               value="<c:out value='${vo.message}'/>"
               maxlength="300" required />
      </div>

      <div class="form-row">
        <label class="form-label" for="linkUrl">링크 URL(선택)</label>
        <input class="form-input" id="linkUrl" type="text" name="linkUrl"
               value="<c:out value='${vo.linkUrl}'/>"
               maxlength="500" placeholder="https://..." />
        <div class="form-help">example.com처럼 입력해도 자동으로 https://를 붙여 저장할 수 있어요.</div>
      </div>

      <div class="form-row">
        <label class="form-label" for="linkTarget">새창 열기</label>
        <select class="form-select" name="linkTarget" id="linkTarget">
          <option value="SELF"  <c:if test="${vo.linkTarget eq 'SELF'}">selected</c:if>>같은 창</option>
          <option value="BLANK" <c:if test="${vo.linkTarget eq 'BLANK'}">selected</c:if>>새 창</option>
        </select>
        <div class="form-help">링크 URL이 있을 때만 의미가 있어요.</div>
      </div>

      <div class="form-row">
        <span class="form-label">노출 기간(선택)</span>
        <div class="form-inline">
          <input class="form-input" type="date" name="startAt" id="startAt"
                 value="<c:out value='${vo.startAt}'/>"
                 inputmode="none"/>
          <span class="dash">~</span>
          <input class="form-input" type="date" name="endAt" id="endAt"
                 value="<c:out value='${vo.endAt}'/>"
                 inputmode="none"/>
        </div>
        <div class="form-help">기간이 지나면 LIVE에서 자동으로 제외돼요.</div>
      </div>

      <div class="form-row">
        <label class="form-label" for="sortNo">정렬(SORT_NO)</label>
        <input class="form-input" id="sortNo" type="number" name="sortNo"
               value="<c:out value='${vo.sortNo}'/>" />
      </div>

      <div class="form-row">
        <label class="form-label" for="activeYn">활성</label>
        <select class="form-select" id="activeYn" name="activeYn">
          <option value="Y" <c:if test="${vo.activeYn eq 'Y'}">selected</c:if>>ON</option>
          <option value="N" <c:if test="${vo.activeYn eq 'N'}">selected</c:if>>OFF</option>
        </select>
      </div>

      <div class="form-actions">
        <a class="btn btn--ghost" href="<c:url value='/admin/notice/list.do'/>">목록</a>
        <button type="submit" class="btn btn--primary">
          <c:choose>
            <c:when test="${isEdit}">수정 저장</c:when>
            <c:otherwise>등록</c:otherwise>
          </c:choose>
        </button>

        <c:if test="${isEdit}">
          <button type="button" class="btn btn--danger" id="btnDelete">삭제</button>
        </c:if>
      </div>
    </form>

    <c:if test="${isEdit}">
      <form id="deleteForm" method="post" action="<c:url value='/admin/notice/delete.do'/>">
        <input type="hidden" name="id" value="<c:out value='${vo.bannerId}'/>"/>
      </form>
    </c:if>
  </div>
</div>