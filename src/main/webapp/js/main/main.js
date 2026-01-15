$(function () {

  /* =========================
     모바일 전체메뉴 닫기 (공통과 동일 방식)
  ========================= */
  function closeMobileMenu() {
    $('body').removeClass('hr-mobile-open');
    $('.hr-mobileMenuOverlay').removeClass('is-open');
    $('.hr-mobileMenuPanel').removeClass('is-open');
    $('.hr-mobileMenuToggle').attr('aria-expanded', 'false');
  }

  /* =========================
     Quick Menu (메인 전용)
  ========================= */
  var QUICK_ITEMS = [
    { anchor: 'home',       label: '홈' },
    { anchor: 'story',      label: '스토리' },
    { anchor: 'signature',  label: '메뉴' },
    { anchor: 'atmosphere', label: '매장' },
    { anchor: 'location',   label: '오시는 길' }
  ];

  // ✅ fullpage anchors와 동일하게 유지(여기만 바꾸면 전체 연동됨)
  var FP_ANCHORS = ['home', 'story', 'signature', 'atmosphere', 'location'];

  function renderQuickMenu() {
    if ($('#hrQuick').length) return;

    var html = '';
    html += '<nav id="hrQuick" class="hr-quick" aria-label="섹션 바로가기">';
    html += '  <button type="button" class="hr-quick__toggle" aria-expanded="true" aria-controls="hrQuickList">';
    html += '    <span class="hr-quick__dot"></span>';
    html += '    <span class="hr-quick__toggleText">바로가기</span>';
    html += '  </button>';
    html += '  <div id="hrQuickList" class="hr-quick__list">';

    for (var i = 0; i < QUICK_ITEMS.length; i++) {
      var it = QUICK_ITEMS[i];
      html += '    <a href="#' + it.anchor + '" class="hr-quick__item js-quickMove" data-anchor="' + it.anchor + '">';
      html += '      <span class="hr-quick__bullet" aria-hidden="true"></span>';
      html += '      <span class="hr-quick__label">' + it.label + '</span>';
      html += '    </a>';
    }

    html += '  </div>';
    html += '</nav>';

    $('body').append(html);
  }

	function collapseQuickOnMobile() {
	  if (window.matchMedia('(max-width: 640px)').matches) {
	    var $q = $('#hrQuick');
	    if ($q.length) {
	      $q.addClass('is-collapsed');
	      $q.find('.hr-quick__toggle').attr('aria-expanded', 'false');
	    }
	  }
	}

  function setQuickActive(anchor) {
    var $q = $('#hrQuick');
    if (!$q.length) return;

    $q.find('.hr-quick__item').removeClass('is-active');
    $q.find('.hr-quick__item[data-anchor="' + anchor + '"]').addClass('is-active');

    // 첫 섹션은 살짝 은은하게(히어로에 방해 덜)
    if (anchor === 'home') $q.addClass('is-on-hero');
    else $q.removeClass('is-on-hero');

    // (선택) 토글 텍스트에 현재 위치 표시하고 싶으면 주석 해제
    // var curLabel = $q.find('.hr-quick__item.is-active .hr-quick__label').text();
    // if (curLabel) $q.find('.hr-quick__toggleText').text('지금: ' + curLabel);
  }

  function bindQuickMenu(canUseFullpage) {
    // 토글(모바일/작은 화면에서 접기)
    $(document).on('click', '.hr-quick__toggle', function () {
      var $q = $('#hrQuick');
      var expanded = $(this).attr('aria-expanded') === 'true';
      $(this).attr('aria-expanded', expanded ? 'false' : 'true');
      $q.toggleClass('is-collapsed', expanded);
    });

    // 클릭 이동
    $(document).on('click', '.js-quickMove', function (e) {
      var anchor = $(this).data('anchor');
      if (!anchor) return;

      if ($.fn.fullpage && canUseFullpage) {
        e.preventDefault();
        $.fn.fullpage.moveTo(anchor);
        closeMobileMenu();
        return;
      }

      // fullpage 없으면 일반 스크롤
      var $target = $('#' + anchor);
      if ($target.length) {
        e.preventDefault();
        $('html, body').animate({ scrollTop: $target.offset().top }, 450);
        closeMobileMenu();
      }
    });
  }

  /* =========================
     fullpage 초기화 (메인 전용)
     - #fullpage 없으면 실행 안 함
  ========================= */
  var hasFullpageEl = $('#fullpage').length > 0;
  var canUseFullpage = hasFullpageEl && $.fn.fullpage;

  if (canUseFullpage) {
    // ✅ 퀵메뉴 생성/바인딩
    renderQuickMenu();
	collapseQuickOnMobile();
    bindQuickMenu(true);

    $('#fullpage').fullpage({
      navigation: false, // ✅ 기본 도트 네비 OFF
      scrollingSpeed: 700,

      anchors: FP_ANCHORS,

      fixedElements: '.hr-header, .hr-footer',
      paddingTop: '80px',
      paddingBottom: '56px',
      verticalCentered: false,

      /* ==================================================
         ✅ 핵심: fullpage v2/v3 호환 active 동기화
         - v3: onLeave(origin, destination, direction)
         - v2: onLeave(index, nextIndex, direction)
      ================================================== */
      onLeave: function () {
        closeMobileMenu();

        // v3: arguments[1] = destination (object)
        // v2: arguments[1] = nextIndex (number)
        var dest = arguments[1];

        // v3+
        if (dest && dest.anchor) {
          setQuickActive(dest.anchor);
          return;
        }

        // v2
        if (typeof dest === 'number') {
          var nextAnchor = FP_ANCHORS[dest - 1];
          if (nextAnchor) setQuickActive(nextAnchor);
        }
      },

      /* ==================================================
         afterLoad
         - v3: afterLoad(origin, destination, direction)
         - v2: afterLoad(anchorLink, index)
      ================================================== */
      afterLoad: function () {
        var a0 = arguments[0];
        var a1 = arguments[1];

        // v3+
        if (a1 && a1.anchor) {
          setQuickActive(a1.anchor);
          return;
        }

        // v2
        if (typeof a0 === 'string') {
          setQuickActive(a0); // anchorLink
          return;
        }
        if (typeof a1 === 'number') {
          var curAnchor = FP_ANCHORS[a1 - 1];
          if (curAnchor) setQuickActive(curAnchor);
        }
      },

      afterRender: function () {
        // ✅ 첫 로딩 active (우선 home)
        setQuickActive('home');

        // ✅ /main.do#signature 로 들어오면 로딩 후 해당 섹션으로 이동
        var hash = (window.location.hash || '').replace('#', '');
        if (hash && $.inArray(hash, FP_ANCHORS) > -1) {
          $.fn.fullpage.moveTo(hash);
          setQuickActive(hash);
        }

        // 주소창 hash 제거(원하면 유지해도 됨)
        if (history && history.replaceState) {
          history.replaceState(null, document.title, window.location.pathname + window.location.search);
        }
      }
    });

  } else {
    // fullpage 미적용 환경에서도 퀵메뉴는 동작하게
    renderQuickMenu();
	collapseQuickOnMobile();
    bindQuickMenu(false);

    // 스크롤 기반 active(간단 버전) - id가 있을 때만 동작
    $(window).on('scroll', function () {
      var ids = FP_ANCHORS.slice(); // ['home', ...]
      var y = $(this).scrollTop() + 120;
      var cur = ids[0];

      for (var i = 0; i < ids.length; i++) {
        var $s = $('#' + ids[i]);
        if ($s.length && $s.offset().top <= y) cur = ids[i];
      }
      setQuickActive(cur);
    }).trigger('scroll');
  }

  /* =========================
     메인 섹션 이동 (js-move)
     - fullpage 있으면 moveTo
     - 없으면 일반 앵커 스크롤
  ========================= */
  $(document).on('click', '.js-move', function (e) {
    var anchor = $(this).data('anchor'); // ex) "signature"
    if (!anchor) return;

    if ($.fn.fullpage && canUseFullpage) {
      e.preventDefault();
      $.fn.fullpage.moveTo(anchor);
      closeMobileMenu();
      return;
    }

    var $target = $('#' + anchor);
    if ($target.length) {
      e.preventDefault();
      $('html, body').animate({ scrollTop: $target.offset().top }, 450);
      closeMobileMenu();
    }
  });

  var startX = 0, startY = 0, dragging = false;

  // 터치 시작
  $(document).on('touchstart', '.s-signature .sig-grid a', function(e){
    var t = e.originalEvent.touches[0];
    startX = t.clientX;
    startY = t.clientY;
    dragging = false;
  });

  // 터치 이동: 일정 거리 이상이면 드래그로 판단
  $(document).on('touchmove', '.s-signature .sig-grid a', function(e){
    var t = e.originalEvent.touches[0];
    var dx = Math.abs(t.clientX - startX);
    var dy = Math.abs(t.clientY - startY);

    // 가로 이동이 조금이라도 발생하면(또는 임계치 8~12px 추천)
    if (dx > 8 && dx > dy) dragging = true;
  });

  // 클릭: 드래그 상태면 링크 이동 막기
  $(document).on('click', '.s-signature .sig-grid a', function(e){
    if (dragging) {
      e.preventDefault();
      e.stopPropagation();
      dragging = false;
    }
  });
  function findSigGrid($btn){
    // 같은 sig-wrap 안의 grid
    return $btn.closest('.sig-wrap').find('.sig-grid');
  }

  function cardStep($grid){
    // 카드 1장의 이동 폭(링크 a가 감싸는 구조라 .sig-link 기준)
    var $card = $grid.find('.sig-link').first();
    var w = $card.outerWidth(true);
    return w || 280;
  }

  function updateSigArrows($wrap, $grid){
    var left = $grid.scrollLeft();
    var max = $grid[0].scrollWidth - $grid[0].clientWidth;

    // 약간의 오차 보정
    var atStart = left <= 2;
    var atEnd = left >= (max - 2);

    $wrap.find('.sig-nav--prev').css('visibility', atStart ? 'hidden' : 'visible');
    $wrap.find('.sig-nav--next').css('visibility', atEnd ? 'hidden' : 'visible');
  }

  // 클릭 이동
  $(document).on('click', '.s-signature .sig-nav--next', function(){
    var $wrap = $(this).closest('.sig-wrap');
    var $grid = findSigGrid($(this));
    var step = cardStep($grid);

    $grid.stop().animate({ scrollLeft: $grid.scrollLeft() + step }, 220, function(){
      updateSigArrows($wrap, $grid);
    });
  });

  $(document).on('click', '.s-signature .sig-nav--prev', function(){
    var $wrap = $(this).closest('.sig-wrap');
    var $grid = findSigGrid($(this));
    var step = cardStep($grid);

    $grid.stop().animate({ scrollLeft: $grid.scrollLeft() - step }, 220, function(){
      updateSigArrows($wrap, $grid);
    });
  });

  // 스와이프/스크롤로 움직여도 버튼 상태 갱신
  $(document).on('scroll', '.s-signature .sig-grid', function(){
    var $grid = $(this);
    var $wrap = $grid.closest('.sig-wrap');
    updateSigArrows($wrap, $grid);
  });

  // 최초 1회 세팅 + 리사이즈 대응
  $(window).on('load resize', function(){
    $('.s-signature .sig-grid').each(function(){
      var $grid = $(this);
      var $wrap = $grid.closest('.sig-wrap');
      updateSigArrows($wrap, $grid);
    });
  });

  $(".hr-topNotice__close").on("click", function () {
    $(this).closest(".hr-topNotice").slideUp(150);
  });

});
