<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="admin-wrap page-adminPopup">

  <div class="admin-head">
    <div class="admin-head__left">
      <div class="admin-kicker">ADMIN · POPUP</div>
      <h2 class="admin-title">메인 팝업 관리</h2>
      <p class="admin-desc">제철 메뉴·이벤트 이미지 팝업을 관리합니다. (활성+기간 일치 시 최대 5장 슬라이드 노출)</p>
    </div>

    <div class="admin-head__right">
      <a class="btn btn--ghost" href="<c:url value='/admin/main.do'/>">대시보드</a>
      <a class="btn btn--primary" href="<c:url value='/admin/popup/write.do'/>">+ 새 팝업 등록</a>
    </div>
  </div>

  <c:if test="${not empty errorMsg}">
    <div class="notice" style="margin-bottom:14px; border-color:rgba(220,0,0,.22); background:#fff5f5; color:#c40000; font-weight:800;">
      <c:out value="${errorMsg}"/>
    </div>
  </c:if>

  <div class="admin-card">
    <div class="admin-tableWrap">
      <table class="admin-table">
        <thead>
          <tr>
            <th style="width:80px; text-align:center;">상태</th>
            <th style="width:92px;">이미지</th>
            <th>제목 / 배지</th>
            <th style="width:200px;">노출 기간</th>
            <th style="width:76px; text-align:center;">정렬</th>
            <th style="width:120px;">링크</th>
            <th style="width:140px; text-align:center;">관리</th>
          </tr>
        </thead>
        <tbody>
          <c:choose>
            <c:when test="${empty list}">
              <tr>
                <td colspan="7" style="text-align:center; padding:28px 12px; opacity:.65;">
                  등록된 팝업이 없습니다. 우측 상단에서 새 팝업을 등록해보세요.
                </td>
              </tr>
            </c:when>

            <c:otherwise>
              <c:forEach var="row" items="${list}">
                <tr>
                  <td style="text-align:center;">
                    <button type="button"
                            class="pill ${row.activeYn eq 'Y' ? 'pill--on' : 'pill--off'} js-popup-toggle"
                            data-id="${row.popupId}"
                            style="cursor:pointer;">
                      ${row.activeYn eq 'Y' ? 'ON' : 'OFF'}
                    </button>
                  </td>

                  <td>
                    <c:if test="${not empty row.imgViewUrl}">
                      <img src="<c:url value='${row.imgViewUrl}'/>"
                           alt="<c:out value='${row.title}'/>"
                           style="width:64px; height:64px; object-fit:cover; border-radius:10px; border:1px solid rgba(0,0,0,.08); display:block;" />
                    </c:if>
                  </td>

                  <td>
                    <c:if test="${not empty row.badgeText}">
                      <span class="pill pill--on" style="height:20px; font-size:11px; margin-bottom:4px;">
                        <c:out value="${row.badgeText}"/>
                      </span>
                      <br/>
                    </c:if>
                    <strong><c:out value="${row.title}"/></strong>
                  </td>

                  <td class="muted">
                    <c:choose>
                      <c:when test="${empty row.startAt and empty row.endAt}">상시 노출</c:when>
                      <c:otherwise>
                        <c:out value="${empty row.startAt ? '즉시' : row.startAt}"/> ~ <c:out value="${empty row.endAt ? '무제한' : row.endAt}"/>
                      </c:otherwise>
                    </c:choose>
                  </td>

                  <td style="text-align:center;" class="muted">
                    <c:out value="${row.sortNo}"/>
                  </td>

                  <td class="muted">
                    <c:choose>
                      <c:when test="${not empty row.linkUrl}">
                        <span style="font-weight:800; color:#111;">연결됨</span>
                        <span class="dot">·</span>
                        ${row.linkTarget eq 'BLANK' ? '새창' : '같은창'}
                      </c:when>
                      <c:otherwise>없음</c:otherwise>
                    </c:choose>
                  </td>

                  <td style="text-align:center; white-space:nowrap;">
                    <a class="btn btn--ghost" style="min-height:32px; padding:5px 10px; font-size:12px;"
                       href="<c:url value='/admin/popup/edit.do'><c:param name='id' value='${row.popupId}'/></c:url>">
                      수정
                    </a>
                    <button type="button"
                            class="btn btn--danger js-popup-del"
                            style="min-height:32px; padding:5px 10px; font-size:12px;"
                            data-id="${row.popupId}"
                            data-title="<c:out value='${row.title}'/>">
                      삭제
                    </button>
                  </td>
                </tr>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </tbody>
      </table>
    </div>
  </div>

  <form id="popupDelForm" method="post" action="<c:url value='/admin/popup/delete.do'/>">
    <input type="hidden" name="id" id="popupDelId" value="" />
  </form>

  <div class="toast" id="toast">처리 완료</div>
</div>