<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="isEdit" value="${not empty vo.popupId}" />

<div class="admin-wrap page-adminPopup">

  <div class="admin-head">
    <div class="admin-head__left">
      <div class="admin-kicker">ADMIN · POPUP</div>
      <h2 class="admin-title">${isEdit ? '팝업 수정' : '새 팝업 등록'}</h2>
      <p class="admin-desc">권장 이미지 비율: 1:1 정사각형 또는 4:5 세로형 (jpg/png/webp · 5MB 이하)</p>
    </div>

    <div class="admin-head__right">
      <a class="btn btn--ghost" href="<c:url value='/admin/popup/list.do'/>">목록</a>
    </div>
  </div>

  <c:if test="${not empty errorMsg}">
    <div class="notice" style="margin-bottom:14px; border-color:rgba(220,0,0,.22); background:#fff5f5; color:#c40000; font-weight:800;">
      <c:out value="${errorMsg}"/>
    </div>
  </c:if>

  <div class="admin-card">
    <form id="popupForm"
          method="post"
          action="<c:url value='/admin/popup/save.do'/>"
          enctype="multipart/form-data"
          autocomplete="off">

      <c:if test="${isEdit}">
        <input type="hidden" name="popupId" value="${vo.popupId}" />
      </c:if>

      <div class="form-row">
        <label class="form-label" for="popupTitle">팝업 제목(필수)</label>
        <input class="form-input" id="popupTitle" type="text" name="title"
               value="<c:out value='${vo.title}'/>"
               maxlength="150" placeholder="예: 제철 과메기 개시!" required />
        <div class="form-help">팝업 상단/접근성 대체 텍스트 및 관리 목록에 표시됩니다.</div>
      </div>

      <div class="form-row">
        <label class="form-label" for="badgeText">상단 배지(선택)</label>
        <input class="form-input" id="badgeText" type="text" name="badgeText"
               value="<c:out value='${vo.badgeText}'/>"
               maxlength="30" placeholder="예: 제철 한정 / 신메뉴 / 안내" />
      </div>

      <div class="form-row">
        <span class="form-label">팝업 이미지(${isEdit ? '변경 시에만 선택' : '필수'})</span>

        <div class="file-uploader">
          <input type="file"
                 id="popupImage"
                 name="popupImage"
                 class="file-uploader__input"
                 accept=".jpg,.jpeg,.png,.webp"
                 <c:if test="${not isEdit}">required</c:if> />

          <div class="file-uploader__top">
            <label for="popupImage" class="file-uploader__btn">이미지 선택</label>
            <div class="file-uploader__hint">jpg/png/webp · 5MB 이하 · 1장</div>
          </div>

          <ul id="popupImageUi" class="file-uploader__list is-dropzone">
            <c:choose>
              <c:when test="${isEdit and not empty vo.imgViewUrl}">
                <li class="file-uploader__item">
                  <div class="file-uploader__left" style="gap:12px;">
                    <img src="<c:url value='${vo.imgViewUrl}'/>"
                         alt="현재 팝업 이미지"
                         style="width:72px; height:72px; object-fit:cover; border-radius:10px; border:1px solid rgba(0,0,0,.08);" />
                    <div style="display:flex; flex-direction:column; gap:4px; min-width:0;">
                      <div class="file-uploader__name">현재 등록된 이미지</div>
                      <div class="file-uploader__meta">
                        <c:out value="${empty vo.origFileName ? vo.imgPath : vo.origFileName}"/>
                      </div>
                    </div>
                  </div>
                </li>
              </c:when>
              <c:otherwise>
                <li class="file-uploader__empty">여기에 이미지를 끌어다 놓거나, 위에서 선택하세요</li>
              </c:otherwise>
            </c:choose>
          </ul>
        </div>
      </div>

      <div class="form-row">
        <label class="form-label" for="linkUrl">클릭 시 이동 URL(선택)</label>
        <input class="form-input" id="linkUrl" type="text" name="linkUrl"
               value="<c:out value='${vo.linkUrl}'/>"
               maxlength="500" placeholder="예: /menu/list.do 또는 /menu/list.do?focusMenuId=15" />
        <div class="form-help">사이트 내부 이동은 <code>/menu/list.do</code>처럼 슬래시(/)로 시작해서 입력하세요.</div>
      </div>

      <div class="form-row">
        <label class="form-label" for="linkTarget">링크 열기 방식</label>
        <select class="form-select" name="linkTarget" id="linkTarget">
          <option value="SELF"  <c:if test="${empty vo.linkTarget or vo.linkTarget eq 'SELF'}">selected</c:if>>같은 창</option>
          <option value="BLANK" <c:if test="${vo.linkTarget eq 'BLANK'}">selected</c:if>>새 창</option>
        </select>
      </div>

      <div class="form-row">
        <span class="form-label">노출 기간(선택 · 비워두면 상시 노출)</span>
        <div class="form-inline">
          <input class="form-input" type="date" name="startAt" id="startAt"
                 value="<c:out value='${vo.startAt}'/>" />
          <span class="dash">~</span>
          <input class="form-input" type="date" name="endAt" id="endAt"
                 value="<c:out value='${vo.endAt}'/>" />
        </div>
      </div>

      <div class="form-row">
        <label class="form-label" for="sortNo">정렬 순서(낮을수록 먼저 노출)</label>
        <input class="form-input" id="sortNo" type="number" name="sortNo"
               value="${empty vo.sortNo ? 0 : vo.sortNo}" />
      </div>

      <div class="form-row">
        <label class="form-label" for="activeYn">활성 여부</label>
        <select class="form-select" id="activeYn" name="activeYn">
          <option value="Y" <c:if test="${empty vo.activeYn or vo.activeYn eq 'Y'}">selected</c:if>>ON (노출)</option>
          <option value="N" <c:if test="${vo.activeYn eq 'N'}">selected</c:if>>OFF (숨김)</option>
        </select>
      </div>

      <div class="form-actions">
        <a class="btn btn--ghost" href="<c:url value='/admin/popup/list.do'/>">목록</a>
        <button type="submit" class="btn btn--primary">
          ${isEdit ? '수정 저장' : '등록'}
        </button>
        <c:if test="${isEdit}">
          <button type="button" class="btn btn--danger" id="btnPopupDelete">삭제</button>
        </c:if>
      </div>
    </form>

    <c:if test="${isEdit}">
      <form id="popupDeleteForm" method="post" action="<c:url value='/admin/popup/delete.do'/>">
        <input type="hidden" name="id" value="${vo.popupId}" />
      </form>
    </c:if>
  </div>
</div>