$(function(){

  var ctx = window.ctx || "";
  var D = window.HOLIDAY_DATA || {};

  var year = parseInt(D.year, 10);
  var month = parseInt(D.month, 10);

  function pad2(n){ return (n < 10 ? "0" : "") + n; }
  function ymdStr(y,m,d){ return y + "-" + pad2(m) + "-" + pad2(d); }

  // closedYmdList -> Set
  var closedSet = {};
  if (D.closedYmdList && D.closedYmdList.length){
    $.each(D.closedYmdList, function(_, d){
      closedSet[d] = true;
    });
  }

  // toast
  var $toast = $("#toast");
  function toast(msg){
    if(!$toast.length) return;
    $toast.text(msg || "처리 완료").addClass("is-on");
    clearTimeout(window.__t);
    window.__t = setTimeout(function(){ $toast.removeClass("is-on"); }, 1100);
  }

  // AJAX toggle
  function postToggle(ymd, done){
    $.ajax({
      url: ctx + "/admin/holiday/toggle.do",
      type: "POST",
      dataType: "json",
      data: {
        ymd: ymd,
        title: "휴무"
      }
    }).done(function(res){
      if(res && res.ok){
        done(res.closed === "Y");
      } else {
        // 서버가 INVALID_YMD 같은 msg를 주면 여기서 확인 가능
        toast("처리 실패");
        if(res && res.msg) console.log("toggle msg:", res.msg, "ymd:", res.ymd);
      }
    }).fail(function(xhr){
      toast("처리 실패");
      console.log("toggle fail", xhr.status, xhr.responseText);
    });
  }

  // 오른쪽 리스트 DOM 즉시 업데이트
  function ensureListWrap(){
    // 너 JSP에서 리스트 영역에 id를 안 줬으면, 하나 주는 걸 추천:
    // <div class="holiday-body" id="holidayListWrap">...</div>
    // 여기서는 없을 경우 현재 구조에서 찾도록 최대한 대응
    var $wrap = $("#holidayListWrap");
    if($wrap.length) return $wrap;

    // fallback: 오른쪽 카드의 .holiday-body 중 두 번째를 잡음(구조 바뀌면 id 주는게 제일 안전)
    var $bodies = $(".page-adminHoliday .holiday-wrap .holiday-card .holiday-body");
    return $bodies.eq(1);
  }

  function renderEmptyList(){
    var $wrap = ensureListWrap();
    // 빈 상태 UI를 간단히 생성 (너가 이미 notice 박스 쓰는 스타일이 있어서 그걸 재사용)
    $wrap.html(
      '<div class="notice" style="margin:0;">' +
        '<div style="font-weight:900; margin-bottom:6px;">등록된 휴무가 없습니다.</div>' +
        '<div style="font-size:13px; opacity:.8; line-height:1.55;">달력에서 날짜를 클릭하여 휴무를 등록하세요.</div>' +
      '</div>'
    );
  }

  function ensureListUl(){
    var $wrap = ensureListWrap();
    var $ul = $wrap.find("ul.list");
    if($ul.length) return $ul;

    // empty 상태면 ul이 없을 수 있으니 새로 만들어 줌
    $wrap.html('<ul class="list"></ul>');
    return $wrap.find("ul.list");
  }

  function addListItem(ymd){
    var $ul = ensureListUl();
    // 이미 있으면 중복 방지
    if($ul.find('li.item[data-ymd="'+ymd+'"]').length) return;

    var html = ''
      + '<li class="item" data-ymd="'+ymd+'">'
      + '  <div class="item__top">'
      + '    <div class="item__ymd">'+ymd+'</div>'
      + '    <div class="item__btns">'
      + '      <button type="button" class="btn-mini js-toggle" data-ymd="'+ymd+'">해제</button>'
      + '    </div>'
      + '  </div>'
      + '  <div class="item__meta">'
      + '    <span class="tag tag-closed">휴무</span>'
      + '  </div>'
      + '</li>';

    // 최신이 위로
    $ul.prepend(html);
  }

  function removeListItem(ymd){
    var $wrap = ensureListWrap();
    var $li = $wrap.find('li.item[data-ymd="'+ymd+'"]');
    $li.remove();

    // 남은 리스트가 없으면 empty UI
    if($wrap.find("li.item").length === 0){
      renderEmptyList();
    }
  }

  // 달력 렌더
  function buildCalendar(){
    var $grid = $("#calGrid");
    if(!$grid.length) return;

    $grid.empty();

    var first = new Date(year, month-1, 1);
    var firstDow = first.getDay();
    var lastDay = new Date(year, month, 0).getDate();

    var now = new Date();
    var todayYmd = ymdStr(now.getFullYear(), now.getMonth()+1, now.getDate());

    for(var i=0;i<firstDow;i++){
      $grid.append($("<div/>").addClass("cal-cell is-empty"));
    }

    for(var d=1; d<=lastDay; d++){
      var ymd = ymdStr(year, month, d);

      var $cell = $("<div/>")
        .addClass("cal-cell")
        .attr("data-ymd", ymd);

      if(closedSet[ymd]) $cell.addClass("is-closed");
      if(ymd === todayYmd) $cell.addClass("is-today");

      var $day = $("<div/>").addClass("cal-day").text(d);

      var $badges = $("<div/>").addClass("cal-badges");
      var $tagClosed = $("<span/>").addClass("tag tag-closed").text("휴무");
      if(!closedSet[ymd]) $tagClosed.hide();

      $badges.append($tagClosed);
      $cell.append($day).append($badges);
      $grid.append($cell);
    }
  }

  buildCalendar();

  // 달력 클릭 → 토글
  $("#calGrid").on("click", ".cal-cell:not(.is-empty)", function(){
    var $cell = $(this);
    var ymd = $cell.attr("data-ymd"); // ✅ attr로 안전하게

    if($cell.data("loading")) return;
    $cell.data("loading", true).css("pointer-events","none");

    postToggle(ymd, function(isClosed){
      if(isClosed){
        closedSet[ymd] = true;
        $cell.addClass("is-closed");
        $cell.find(".tag-closed").show();

        addListItem(ymd);            // ✅ 오른쪽 리스트 즉시 반영
        toast(ymd + " 휴무 등록");
      } else {
        delete closedSet[ymd];
        $cell.removeClass("is-closed");
        $cell.find(".tag-closed").hide();

        removeListItem(ymd);         // ✅ 오른쪽 리스트 즉시 반영
        toast(ymd + " 휴무 해제");
      }

      $cell.data("loading", false).css("pointer-events","");
    });
  });

  // 우측 리스트 버튼(해제)도 토글로 연결
  $(document).on("click", ".js-toggle", function(e){
    e.preventDefault();
    e.stopPropagation();

    var ymd = $(this).attr("data-ymd");
    postToggle(ymd, function(isClosed){
      // 토글 결과에 맞춰 리스트/달력 반영
      var $cell = $('#calGrid .cal-cell[data-ymd="'+ymd+'"]');

      if(isClosed){
        closedSet[ymd] = true;
        $cell.addClass("is-closed").find(".tag-closed").show();
        addListItem(ymd);
        toast(ymd + " 휴무 등록");
      } else {
        delete closedSet[ymd];
        $cell.removeClass("is-closed").find(".tag-closed").hide();
        removeListItem(ymd);
        toast(ymd + " 휴무 해제");
      }
    });
  });

});
