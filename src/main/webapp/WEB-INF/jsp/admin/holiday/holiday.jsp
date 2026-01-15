<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<div class="admin-wrap page-adminHoliday">

  <div class="admin-head">
    <div class="admin-head__left">
      <div class="admin-kicker">ADMIN · HOLIDAY</div>
      <h2 class="admin-title">휴무 관리</h2>
      <p class="admin-desc">달력에서 날짜를 눌러 휴무를 등록/해제합니다.</p>
    </div>

    <div class="admin-head__right">
      <a class="btn btn--ghost" href="<c:url value='/admin/main.do'/>">대시보드</a>
      <a class="btn btn--primary" href="<c:url value='/main.do'/>" target="_blank" rel="noopener">사이트 보기</a>
    </div>
  </div>

  <div class="holiday-wrap">
    <!-- LEFT: Calendar -->
    <section class="holiday-card">
      <div class="holiday-card__head">
        <div>
          <h3 class="holiday-title">달력</h3>
          <p class="holiday-sub">휴무는 기본 제목 “휴무”로 저장됩니다. (메모는 추후 확장 가능)</p>
        </div>

        <div class="holiday-nav">
          <a class="btn btn--ghost" href="<c:url value='/admin/holiday/view.do'><c:param name='ym' value='${prevYm}'/></c:url>">← 이전</a>
          <span class="ym-pill"><c:out value="${ym}"/></span>
          <a class="btn btn--ghost" href="<c:url value='/admin/holiday/view.do'><c:param name='ym' value='${nextYm}'/></c:url>">다음 →</a>
        </div>
      </div>

      <div class="holiday-body">
        <!-- DOW -->
        <div class="cal-grid" style="margin-bottom:6px;">
          <div class="cal-dow">일</div>
          <div class="cal-dow">월</div>
          <div class="cal-dow">화</div>
          <div class="cal-dow">수</div>
          <div class="cal-dow">목</div>
          <div class="cal-dow">금</div>
          <div class="cal-dow">토</div>
        </div>

        <!-- Calendar cells (JS 렌더) -->
        <div id="calGrid" class="cal-grid"></div>

        <div class="form-help" style="margin-top:10px;">
          · 클릭 시 즉시 반영됩니다. 문제가 있으면 새로고침 후 다시 시도하세요.
        </div>
      </div>
    </section>

    <!-- RIGHT: List -->
    <aside class="holiday-card">
      <div class="holiday-card__head">
        <div>
          <h3 class="holiday-title">이번 달 휴무</h3>
          <p class="holiday-sub">등록된 휴무 목록입니다.</p>
        </div>
      </div>

      <div class="holiday-body">
        <c:choose>
          <c:when test="${empty holidayList}">
            <div class="notice" style="margin:0;">
              <div style="font-weight:900; margin-bottom:6px;">등록된 휴무가 없습니다.</div>
              <div style="font-size:13px; opacity:.8; line-height:1.55;">
                달력에서 날짜를 클릭하여 휴무를 등록하세요.
              </div>
            </div>
          </c:when>
          <c:otherwise>
            <ul class="list">
				<c:forEach var="h" items="${holidayList}">
				  <fmt:formatDate value="${h.holidayDate}" pattern="yyyy-MM-dd" timeZone="Asia/Seoul" var="hYmd"/>
				
				  <li class="item" data-ymd="${hYmd}">
				    <div class="item__top">
				      <div class="item__ymd">${hYmd}</div>
				      <div class="item__btns">
				        <button type="button" class="btn-mini js-toggle" data-ymd="${hYmd}">해제</button>
				      </div>
				    </div>
				    <div class="item__meta">
				      <span class="tag tag-closed">휴무</span>
				      <c:if test="${not empty h.memo}">
				        <span class="dot">·</span>
				        <c:out value="${h.memo}"/>
				      </c:if>
				    </div>
				  </li>
				</c:forEach>
            </ul>
          </c:otherwise>
        </c:choose>
      </div>
    </aside>
  </div>

  <div class="toast" id="toast">처리 완료</div>

</div>

<script>
  // subLayout에서 window.ctx 이미 만든다고 했으니, 여기서는 데이터만
  window.HOLIDAY_DATA = {
    ym: "<c:out value='${ym}'/>",
    year: ${year},
    month: ${month},
    closedYmdList: [
      <c:forEach var="d" items="${closedYmdList}" varStatus="s">
        "<c:out value='${d}'/>"<c:if test="${!s.last}">,</c:if>
      </c:forEach>
    ]
  };
</script>
