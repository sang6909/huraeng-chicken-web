<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<div class="admin-wrap page-adminPublicHoliday">

  <div class="admin-head">
    <div class="admin-head__left">
      <div class="admin-kicker">ADMIN · PUBLIC HOLIDAY</div>
      <h2 class="admin-title">공휴일 관리</h2>
      <p class="admin-desc">연도별 공휴일/대체/임시 공휴일을 등록하고 사용 여부를 관리합니다.</p>
    </div>

    <div class="admin-head__right">
      <a class="btn btn--ghost" href="<c:url value='/admin/main.do'/>">대시보드</a>
      <a class="btn btn--primary" href="<c:url value='/main.do'/>" target="_blank" rel="noopener">사이트 보기</a>
    </div>
  </div>

  <!-- 상단 필터 + 등록 -->
  <section class="ph-card">
    <div class="ph-card__head">
      <div>
        <h3 class="admin-h3" style="margin:0;">연도 선택</h3>
        <p class="admin-p" style="margin-top:6px;">해당 연도의 공휴일을 조회/등록합니다.</p>
      </div>

      <form method="get" action="<c:url value='/admin/publicHoliday/list.do'/>" class="ph-filter">
        <label class="ph-label" for="yearSel">연도</label>
        <select id="yearSel" name="year" class="ph-select">
          <c:set var="y" value="${year}" />
          <c:forEach var="yy" begin="${y-2}" end="${y+2}">
            <option value="${yy}" <c:if test="${yy eq year}">selected</c:if>>${yy}</option>
          </c:forEach>
        </select>
        <button type="submit" class="btn btn--ghost">조회</button>
        <button type="button" class="btn btn--ghost" id="btnGenNext">
		  내년 생성
		</button>
		<button type="button" class="btn btn--primary" id="btnSyncApi">
		  API 연동
		</button>
      </form>
    </div>

    <div class="ph-card__body">
      <form id="phForm" method="post" action="<c:url value='/admin/publicHoliday/save.do'/>" class="ph-form">
        <div class="ph-row">
          <label class="form-label" for="holiDate">공휴일 날짜</label>
          <input id="holiDate" name="holiDate" type="date" class="form-input" required />
          <div class="form-help">형식: YYYY-MM-DD</div>
        </div>

        <div class="ph-row">
          <label class="form-label" for="holiName">공휴일명</label>
          <input id="holiName" name="holiName" type="text" class="form-input"
                 maxlength="50" placeholder="예: 설날, 대체공휴일, 임시공휴일" required />
          <div class="form-help">최대 50자</div>
        </div>

        <div class="ph-row">
          <label class="form-label" for="isFixedYn">고정 여부</label>
          <select id="isFixedYn" name="isFixedYn" class="form-select">
            <option value="N" selected>아님</option>
            <option value="Y">고정(매년 동일)</option>
          </select>
          <div class="form-help">고정 공휴일은 매년 동일한 날짜(예: 1/1)에 사용</div>
        </div>

        <div class="ph-actions">
          <button type="submit" class="btn btn--primary">등록</button>
          <button type="button" class="btn btn--ghost" id="phResetBtn">초기화</button>
        </div>
      </form>
    </div>
  </section>

  <!-- 리스트 -->
  <section class="ph-card" style="margin-top:14px;">
    <div class="ph-card__head">
      <div>
        <h3 class="admin-h3" style="margin:0;">공휴일 목록</h3>
        <p class="admin-p" style="margin-top:6px;">
          사용여부를 클릭하면 즉시 ON/OFF 됩니다. (삭제 대신 비활성)
        </p>
      </div>

      <div class="ph-meta">
        <span class="ph-pill">YEAR <c:out value="${year}"/></span>
        <span class="ph-pill ph-pill--muted">총 <c:out value="${fn:length(holidayList)}"/>건</span>
      </div>
    </div>

    <div class="ph-card__body">
      <c:choose>
        <c:when test="${empty holidayList}">
          <div class="notice" style="margin:0;">
            <div style="font-weight:900; margin-bottom:6px;">등록된 공휴일이 없습니다.</div>
            <div style="font-size:13px; opacity:.8; line-height:1.55;">
              위에서 날짜/이름을 입력하고 등록하세요.
            </div>
          </div>
        </c:when>
        <c:otherwise>
          <div class="ph-tableWrap">
            <table class="ph-table">
              <thead>
                <tr>
                  <th style="width:140px;">날짜</th>
                  <th>공휴일명</th>
                  <th style="width:120px;">고정</th>
                  <th style="width:140px;">사용여부</th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="h" items="${holidayList}">
                  <tr data-id="${h.holiId}">
                    <td class="ph-ymd">
                      <fmt:formatDate value="${h.holiDate}" pattern="yyyy-MM-dd" timeZone="Asia/Seoul"/>
                    </td>
                    <td class="ph-name">
                      <c:out value="${h.holiName}"/>
                    </td>
                    <td>
                      <c:choose>
                        <c:when test="${h.isFixedYn eq 'Y'}">
                          <span class="ph-tag ph-tag--fixed">고정</span>
                        </c:when>
                        <c:otherwise>
                          <span class="ph-tag">일반</span>
                        </c:otherwise>
                      </c:choose>
                    </td>
                    <td>
                      <button type="button"
                              class="ph-pillBtn js-toggle"
                              data-id="${h.holiId}"
                              data-use="${h.useYn}">
                        <c:choose>
                          <c:when test="${h.useYn eq 'Y'}">ON</c:when>
                          <c:otherwise>OFF</c:otherwise>
                        </c:choose>
                      </button>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>

          <div class="form-help" style="margin-top:10px;">
            · “고정”은 매년 동일한 날짜로 적용되는 공휴일입니다. (자동 생성 기능은 추후 추가)
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </section>

  <div class="toast" id="toast">처리 완료</div>

</div>

<script>
$(function(){
  var ctx = window.ctx || "";

  // 등록 폼 초기화
  $("#phResetBtn").on("click", function(){
    $("#holiDate").val("");
    $("#holiName").val("");
    $("#isFixedYn").val("N");
  });

  // 토스트
  var $toast = $("#toast");
  function toast(msg){
    if(!$toast.length) return;
    $toast.text(msg || "처리 완료").addClass("is-on");
    clearTimeout(window.__t2);
    window.__t2 = setTimeout(function(){ $toast.removeClass("is-on"); }, 1100);
  }

  // 사용여부 토글
  $(document).on("click", ".js-toggle", function(){
    var $btn = $(this);
    var holiId = $btn.attr("data-id");

    // 중복 클릭 방지
    if($btn.data("loading")) return;
    $btn.data("loading", true).prop("disabled", true);

    $.ajax({
      url: ctx + "/admin/publicHoliday/toggleUseYn.do",
      type: "POST",
      dataType: "json",
      data: { holiId: holiId }
    }).done(function(res){
      if(res && res.ok){
        // UI만 토글 (서버가 토글하므로 화면도 토글)
        var cur = $btn.attr("data-use");
        var next = (cur === "Y" ? "N" : "Y");
        $btn.attr("data-use", next);
        $btn.text(next === "Y" ? "ON" : "OFF");
        $btn.toggleClass("is-off", next !== "Y");
        toast("처리 완료");
      }else{
        toast("처리 실패");
      }
    }).fail(function(xhr){
      toast("처리 실패");
      console.log("toggleUseYn fail", xhr.status, xhr.responseText);
    }).always(function(){
      $btn.data("loading", false).prop("disabled", false);
    });
  });
  
  $("#btnGenNext").on("click", function(){
	  var y = parseInt($("#yearSel").val(), 10);
	  var nextY = y + 1;

	  if(!confirm(nextY + "년 공휴일을 생성할까요?\n(고정 공휴일을 기준으로, 없는 날짜만 추가됩니다.)")) return;

	  $.ajax({
	    url: ctx + "/admin/publicHoliday/generateNextYear.do",
	    type: "POST",
	    dataType: "json",
	    data: { year: y }
	  }).done(function(res){
	    if(res && res.ok){
	      toast(nextY + "년 " + (res.count || 0) + "건 생성");
	      // 생성 후 다음 해로 이동해 보여주기
	      location.href = ctx + "/admin/publicHoliday/list.do?year=" + nextY;
	    }else{
	      toast(res && res.msg ? res.msg : "처리 실패");
	    }
	  }).fail(function(xhr){
	    toast("처리 실패");
	    console.log(xhr.status, xhr.responseText);
	  });
	});
  
  $("#btnSyncApi").on("click", function(){
	  var y = parseInt($("#yearSel").val(), 10);

	  if(!confirm(y + "년 공휴일을 API로 가져올까요?\n(이미 있으면 날짜 기준으로 업데이트/스킵 처리됩니다.)")) return;

	  $.ajax({
	    url: ctx + "/admin/publicHoliday/syncApi.do",
	    type: "POST",
	    dataType: "json",
	    data: { year: y }
	  }).done(function(res){
	    if(res && res.ok){
	      alert("API 연동 완료: " + (res.count || 0) + "건 반영");
	      location.reload();
	    }else{
	      toast(res && res.msg ? res.msg : "처리 실패");
	    }
	  }).fail(function(xhr){
	    alert("처리 실패");
	    console.log(xhr.status, xhr.responseText);
	  });
	});

});
</script>
