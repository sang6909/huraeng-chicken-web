(function () {
  var meta = document.querySelector('meta[name="ctx"]');
  window.ctx = meta ? meta.getAttribute('content') : '';
})();

$(function () {


  /* =========================
   * 1) 모바일 전체메뉴(패널/오버레이) 토글
   * - main에서만 DOM이 존재할 수 있으니 존재 체크
   * ========================= */
function hasMobileMenuDomOpen(){
  return $('.hr-mobileMenuOverlay').length && $('.hr-mobileMenuPanel').length && $('.hr-mobileMenuToggle').length;
}
function hasMobileMenuDomClose(){
  return $('.hr-mobileMenuOverlay').length && $('.hr-mobileMenuPanel').length;
}

function openMobileMenu() {
  if (!hasMobileMenuDomOpen()) return;
  $('body').addClass('hr-mobile-open');
  $('.hr-mobileMenuOverlay').addClass('is-open');
  $('.hr-mobileMenuPanel').addClass('is-open');
  $('.hr-mobileMenuToggle').attr('aria-expanded', 'true');
  setFullpageEnabled(false);
}

function closeMobileMenu() {
  if (!hasMobileMenuDomClose()) return;
  $('body').removeClass('hr-mobile-open');
  $('.hr-mobileMenuOverlay').removeClass('is-open');
  $('.hr-mobileMenuPanel').removeClass('is-open');
  $('.hr-mobileMenuToggle').attr('aria-expanded', 'false');
  setFullpageEnabled(true);
}

// 패널 클릭은 전파 방지(안전장치)
$(document).on('click', '.hr-mobileMenuPanel', function(e){
  e.stopPropagation();
});

// 열기/닫기
$(document).on('click', '.hr-mobileMenuToggle', function () {
  if ($('.hr-mobileMenuPanel').hasClass('is-open')) closeMobileMenu();
  else openMobileMenu();
});

// 닫기 (X / 오버레이)
$(document).on('click', '.hr-mobileMenuClose, .hr-mobileMenuOverlay', closeMobileMenu);

// 패널 안 링크 클릭 시 닫기(예외 포함)
$(document).on('click', '.hr-mobileMenuPanel a', function(e){
  var href = $(this).attr('href') || '';
  if (href === '#' || $(this).data('noClose')) return;
  closeMobileMenu();
});

// ESC 닫기
$(document).on('keydown', function (e) {
  if (e.key === 'Escape') closeMobileMenu();
});

// 리사이즈 시(PC로 넘어가면) 자동 닫기
$(window).on('resize', function(){
  if (window.matchMedia && window.matchMedia('(min-width: 992px)').matches) {
    closeMobileMenu();
  }
});

	// 게시판 드롭다운 aria-expanded 동기화(선택)
	$(document).on('mouseenter focusin', '.hr-navItem--dropdown', function(){
	  $(this).find('.hr-navLink').attr('aria-expanded', 'true');
	});
	$(document).on('mouseleave focusout', '.hr-navItem--dropdown', function(e){
	  if ($(this).has(e.relatedTarget).length) return; // 드롭다운 내부로 이동하면 유지
	  $(this).find('.hr-navLink').attr('aria-expanded', 'false');
	});

  /* =========================
   * 2) 메인 섹션 이동 (.js-go)
   * - fullpage 있으면 moveTo
   * - 아니면 main.do#anchor 로 이동
   * ========================= */
  function hasFullpage() {
    return window.jQuery && $.fn && $.fn.fullpage && $('#fullpage').length;
  }

  $(document).on('click', 'a.js-go', function (e) {
    var anchor = $(this).data('anchor');
    if (!anchor) return;

    // fullpage가 있으면: moveTo
    if (hasFullpage()) {
      e.preventDefault();
      closeMobileMenu();

      try {
        $.fn.fullpage.moveTo(anchor);
        // 선택: 주소 hash도 맞춰주면 새로고침 시 섹션 유지가 쉬움
        // (fullpage 설정에 따라 자동 처리되기도 함)
        if (location.hash !== '#' + anchor) {
          history.replaceState(null, '', '#' + anchor);
        }
      } catch (err) {}
      return;
    }

    // fullpage 없으면: 무조건 main.do#anchor 로
    e.preventDefault();
    closeMobileMenu();
    window.location.href = (window.ctx || '') + '/main.do#' + anchor;
  });

});


/* =========================
 * 로딩 오버레이
 * ========================= */
window.HRLoading = {
  open: function(text){
    if(text) $("#hrLoading .hr-loading__text").text(text);
    $("#hrLoading").fadeIn(120).attr('aria-hidden', 'false');
  },
  close: function(){
    $("#hrLoading").hide().attr('aria-hidden', 'true');
  }
};

// 뒤로가기 / bfcache 복원 때 로딩 남는 거 방지
$(window).on("pageshow", function(){ if(window.HRLoading) HRLoading.close(); });


/* =========================
 * 폼 submit 훅 (중복제출 방지 + 로딩)
 * - 존재하는 폼만 바인딩되게 안전 처리
 * ========================= */
$(function(){

  function bindLoadingSubmit(selector, text){
    var $f = $(selector);
    if ($f.length === 0) return;
    $f.on("submit", function(){
      HRLoading.open(text);
      $(this).find(":submit").prop("disabled", true);
    });
  }

  bindLoadingSubmit("#loginForm",   "로그인 중…");
  bindLoadingSubmit("#joinForm",    "가입 처리 중…");
  bindLoadingSubmit("#findPwForm",  "비밀번호 찾기 메일 전송중…");
  bindLoadingSubmit("#findIdForm",  "아이디 찾기 처리중…");
  bindLoadingSubmit("#qnaForm",  "QnA 등록중…");


  /* =========================
   * Footer 토글 (요소 있을 때만)
   * ========================= */
  var $toggle = $('.hr-footer__toggle');
  var $panel  = $('.hr-footer__panel');

  if ($toggle.length && $panel.length) {
    $panel.hide().attr('aria-hidden', 'true');
    $toggle.attr('aria-expanded', 'false');

    $toggle.on('click', function(){
      var expanded = $toggle.attr('aria-expanded') === 'true';

      $toggle.attr('aria-expanded', String(!expanded));
      $panel.attr('aria-hidden', String(expanded));

      $panel.stop(true,true).slideToggle(200);
    });
  }

});

function setFullpageEnabled(enabled){
  // fullpage.js v3+
  if (window.fullpage_api && typeof fullpage_api.setAllowScrolling === "function") {
    fullpage_api.setAllowScrolling(enabled);
    if (typeof fullpage_api.setKeyboardScrolling === "function") {
      fullpage_api.setKeyboardScrolling(enabled);
    }
    return;
  }

  // fullpage.js v2 (jQuery plugin 방식)
  if (window.jQuery && $.fn && $.fn.fullpage) {
    try { $.fn.fullpage.setAllowScrolling(enabled); } catch(e){}
    try { $.fn.fullpage.setKeyboardScrolling(enabled); } catch(e){}
  }
}