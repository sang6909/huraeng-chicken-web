(function($){

  function pad2(n){
    return (n < 10 ? "0" : "") + n;
  }

  function todayYmd(){
    var d = new Date();
    return d.getFullYear() + "-" + pad2(d.getMonth()+1) + "-" + pad2(d.getDate());
  }

  // ✅ “모바일 UI” 판정 (터치 판정보다 안정적)
  function isMobileUi(){
    // 화면이 작거나(<=640) 포인터가 굵은(coarse) 환경이면 모바일로 취급
    try{
      if(window.matchMedia && window.matchMedia("(max-width: 640px)").matches) return true;
      if(window.matchMedia && window.matchMedia("(pointer: coarse)").matches) return true;
    }catch(e){}
    return false;
  }

  // ===== Toast =====
  function ensureToast($root){
    var $t = $root.find(".hr-toast");
    if(!$t.length){
      $t = $('<div class="hr-toast" role="status" aria-live="polite"></div>');
      $root.append($t);
    }
    return $t;
  }

  function showToast($root, msg){
    var $t = ensureToast($root);
    $t.stop(true, true).text(msg).addClass("is-show");

    clearTimeout($t.data("timer"));
    $t.data("timer", setTimeout(function(){
      $t.removeClass("is-show");
    }, 1800));
  }

  // ===== Tooltip (PC hover) =====
  function ensureTooltip(){
    var $tip = $(".hr-tooltip");
    if(!$tip.length){
      $tip = $('<div class="hr-tooltip" role="tooltip" aria-hidden="true"></div>');
      $("body").append($tip);
    }
    return $tip;
  }

  function buildMessage($cell){
    var ymd = $cell.data("ymd");

    var isPublic = ($cell.data("public") === "Y");
    var isClosed = ($cell.data("closed") === "Y");

    // JSP의 data-public-name / data-closed-name 대응(둘 다 읽음)
    var publicName = $cell.data("publicName") || $cell.data("public-name") || "공휴일";
    var closedName = $cell.data("closedName") || $cell.data("closed-name") || "휴무";

    if(!isPublic && !isClosed) return null;

    var parts = [];
    if(isPublic) parts.push(publicName);
    if(isClosed) parts.push(closedName);

    return { ymd: ymd, text: parts.join(" · ") };
  }

  function positionTooltip($tip, anchorRect){
    var x = anchorRect.left + anchorRect.width / 2;
    var y = anchorRect.top;

    $tip.css({
      left: Math.round(x) + "px",
      top:  Math.round(y) + "px"
    });
  }

function showTooltipForCell($cell){
    var msg = buildMessage($cell);
    if(!msg) return;

    var $tip = ensureTooltip();
    $tip.empty()
      .append($('<div class="hr-tooltip__ymd"></div>').text(msg.ymd))
      .append($('<div class="hr-tooltip__txt"></div>').text(msg.text));

    var rect = $cell[0].getBoundingClientRect();
    positionTooltip($tip, rect);

    $tip.attr("aria-hidden", "false").addClass("is-show");
  }

  function hideTooltip(){
    var $tip = $(".hr-tooltip");
    if($tip.length){
      $tip.attr("aria-hidden", "true").removeClass("is-show");
    }
  }

  function initHolidayCalendar(){
    var $root = $(".hr-holiday");
    if(!$root.length) return;

    var t = todayYmd();
    var mobileUi = isMobileUi();

    // 오늘 표시
    $root.find(".hr-calCell[data-ymd]").each(function(){
      var $cell = $(this);
      if($cell.data("ymd") === t){
        $cell.addClass("is-today");
      }
    });

    // ===== PC: hover tooltip =====
    if(!mobileUi){
      $root.on("mouseenter", ".hr-calCell[data-ymd]", function(){
        var $cell = $(this);
        if($cell.hasClass("is-empty")) return;
        if(($cell.data("public") !== "Y") && ($cell.data("closed") !== "Y")) return;
        showTooltipForCell($cell);
      });

      $root.on("mouseleave", ".hr-calCell[data-ymd]", function(){
        hideTooltip();
      });

      $(window).on("scroll resize", function(){
        hideTooltip();
      });
    }

    // ===== Mobile: tap toast =====
    $root.on("click", ".hr-calCell[data-ymd]", function(){
      var $cell = $(this);
      if($cell.hasClass("is-empty")) return;

      var msg = buildMessage($cell);
      if(!msg) return;

      // ✅ 모바일 UI에서는 항상 토스트
      if(mobileUi){
        showToast($root, msg.ymd + " · " + msg.text);
      }
    });
  }

  $(initHolidayCalendar);

})(jQuery);
