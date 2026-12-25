$(function () {
  "use strict";

  /* =========================
     1) 모바일 전체메뉴 닫기
  ========================= */
  function closeMobileMenu() {
    if (window.HRMobileMenu && typeof window.HRMobileMenu.close === "function") {
      window.HRMobileMenu.close();
      return;
    }
    $("body").removeClass("hr-mobile-open");
    $(".hr-mobileMenuOverlay, .hr-mobileMenuPanel").removeClass("is-open");
    $(".hr-mobileMenuToggle").attr("aria-expanded", "false");
  }

  /* =========================
     2) Quick Menu (4섹션 기준)
  ========================= */
  var QUICK_ITEMS = [
    { anchor: "home",      label: "홈" },
    { anchor: "signature", label: "대표 메뉴" },
    { anchor: "info",      label: "매장 · 배달" },
    { anchor: "location",  label: "오시는 길" }
  ];

  var FP_ANCHORS = ["home", "signature", "info", "location"];

  function renderQuickMenu() {
    if ($("#hrQuick").length) return;

    var html = "";
    html += '<nav id="hrQuick" class="hr-quick" aria-label="섹션 바로가기">';
    html += '  <button type="button" class="hr-quick__toggle" aria-expanded="true" aria-controls="hrQuickList">';
    html += '    <span class="hr-quick__dot"></span>';
    html += '    <span class="hr-quick__toggleText">바로가기</span>';
    html += "  </button>";
    html += '  <div id="hrQuickList" class="hr-quick__list">';

    for (var i = 0; i < QUICK_ITEMS.length; i++) {
      var it = QUICK_ITEMS[i];
      html += '    <a href="#' + it.anchor + '" class="hr-quick__item js-quickMove" data-anchor="' + it.anchor + '">';
      html += '      <span class="hr-quick__bullet" aria-hidden="true"></span>';
      html += '      <span class="hr-quick__label">' + it.label + "</span>";
      html += "    </a>";
    }

    html += "  </div>";
    html += "</nav>";

    $("body").append(html);
  }

  function collapseQuickOnMobile() {
    if (window.matchMedia && window.matchMedia("(max-width: 980px)").matches) {
      var $q = $("#hrQuick");
      if ($q.length) {
        $q.addClass("is-collapsed");
        $q.find(".hr-quick__toggle").attr("aria-expanded", "false");
      }
    }
  }

  function setQuickActive(anchor) {
    var $q = $("#hrQuick");
    if (!$q.length) return;

    $q.find(".hr-quick__item").removeClass("is-active");
    $q.find('.hr-quick__item[data-anchor="' + anchor + '"]').addClass("is-active");

    if (anchor === "home") $q.addClass("is-on-hero");
    else $q.removeClass("is-on-hero");
  }

  function bindQuickMenu(canUseFullpage) {
    $(document).on("click", ".hr-quick__toggle", function () {
      var $q = $("#hrQuick");
      var expanded = $(this).attr("aria-expanded") === "true";
      $(this).attr("aria-expanded", expanded ? "false" : "true");
      $q.toggleClass("is-collapsed", expanded);
    });

    $(document).on("click", ".js-quickMove", function (e) {
      var anchor = $(this).data("anchor");
      if (!anchor) return;

      if ($.fn.fullpage && canUseFullpage) {
        e.preventDefault();
        $.fn.fullpage.moveTo(anchor);
        closeMobileMenu();
        return;
      }

      var $target = $('.section[data-anchor="' + anchor + '"]');
      if ($target.length) {
        e.preventDefault();
        $("html, body").animate({ scrollTop: $target.offset().top }, 450);
        closeMobileMenu();
      }
    });
  }

  /* =========================
     3) fullPage 초기화
  ========================= */
  var hasFullpageEl = $("#fullpage").length > 0;
  var canUseFullpage = hasFullpageEl && $.fn.fullpage;

  if (canUseFullpage) {
    renderQuickMenu();
    collapseQuickOnMobile();
    bindQuickMenu(true);

    $("#fullpage").fullpage({
      navigation: false,
      scrollingSpeed: 700,
      anchors: FP_ANCHORS,
      fixedElements: ".hr-header, .hr-footer",
      normalScrollElements: ".hr-popup, .hr-searchSheet, .hr-mobileMenuPanel, .hr-sheet",
      paddingTop: "80px",
      paddingBottom: "56px",
      verticalCentered: false,

      onLeave: function () {
        closeMobileMenu();
        var dest = arguments[1];
        if (dest && dest.anchor) {
          setQuickActive(dest.anchor);
          return;
        }
        if (typeof dest === "number") {
          var nextAnchor = FP_ANCHORS[dest - 1];
          if (nextAnchor) setQuickActive(nextAnchor);
        }
      },

      afterLoad: function () {
        var a0 = arguments[0];
        var a1 = arguments[1];
        if (a1 && a1.anchor) {
          setQuickActive(a1.anchor);
          return;
        }
        if (typeof a0 === "string") {
          setQuickActive(a0);
          return;
        }
        if (typeof a1 === "number") {
          var curAnchor = FP_ANCHORS[a1 - 1];
          if (curAnchor) setQuickActive(curAnchor);
        }
      },

      afterRender: function () {
        setQuickActive("home");

        var hash = (window.location.hash || "").replace("#", "");
        if (hash && $.inArray(hash, FP_ANCHORS) > -1) {
          $.fn.fullpage.moveTo(hash);
          setQuickActive(hash);
        }

        if (history && history.replaceState) {
          history.replaceState(null, document.title, window.location.pathname + window.location.search);
        }
      }
    });
  } else {
    renderQuickMenu();
    collapseQuickOnMobile();
    bindQuickMenu(false);
  }

  /* =========================
     4) 상단 한줄 공지 닫기
  ========================= */
  $(".hr-topNotice__close").on("click", function () {
    $(this).closest(".hr-topNotice").slideUp(150);
  });

  /* =========================
     5) 대표 메뉴 Swiper (실무형 순차 자동 슬라이드)
     - 5장 이상이면 무한 루프(loop), 2~4장이면 부드러운 되감기(rewind)
     - PC에서도 다음 카드가 살짝 보이게 3.25장 구성
     - ※ 끊김 없는 마키(흐름)형을 원할 경우:
         speed: 5500, autoplay: { delay: 0, disableOnInteraction: false } 로 변경하고
         main.css의 .sig-swiper .swiper-wrapper 에 transition-timing-function: linear; 추가
  ========================= */
  var sigSwiper = null;
  var sigUserPaused = false;
  var sigEl = document.getElementById("sigSwiper");

  if (typeof window.Swiper === "function" && sigEl) {
    var sigCount = sigEl.querySelectorAll(".swiper-slide").length;

    sigSwiper = new window.Swiper(sigEl, {
      slidesPerView: 1.18,
      spaceBetween: 14,
      speed: 550,
      grabCursor: true,
      loop: sigCount >= 5,
      rewind: sigCount > 1 && sigCount < 5,
      watchOverflow: true,
      touchReleaseOnEdges: true,
      resistanceRatio: 0.65,
      autoplay: sigCount > 1 ? {
        delay: 3000,
        disableOnInteraction: false,
        pauseOnMouseEnter: true
      } : false,
      pagination: {
        el: ".sig-pagination",
        clickable: true
      },
      navigation: {
        nextEl: ".sig-navBtn--next",
        prevEl: ".sig-navBtn--prev"
      },
      breakpoints: {
        540:  { slidesPerView: 1.8,  spaceBetween: 14 },
        768:  { slidesPerView: 2.25, spaceBetween: 16 },
        1024: { slidesPerView: 2.85, spaceBetween: 16 },
        1200: { slidesPerView: 3.35, spaceBetween: 16 }
      }
    });

    // 일시정지 / 재생 토글 버튼
    $(document).on("click", ".js-sigAutoToggle", function () {
      if (!sigSwiper || !sigSwiper.autoplay) return;
      var $btn = $(this);
      sigUserPaused = !sigUserPaused;

      if (sigUserPaused) {
        sigSwiper.autoplay.stop();
        $btn.attr("aria-pressed", "true").addClass("is-paused");
        $btn.find(".sig-autoBtn__ico").text("▶");
        $btn.find(".sig-autoBtn__txt").text("재생");
      } else {
        sigSwiper.autoplay.start();
        $btn.attr("aria-pressed", "false").removeClass("is-paused");
        $btn.find(".sig-autoBtn__ico").text("⏸");
        $btn.find(".sig-autoBtn__txt").text("일시정지");
      }
    });
  }

  /* =========================
     6) 오시는 길 [약도 / 매장 외관] 탭 전환
  ========================= */
  $(document).on("click", ".js-locTab", function () {
    var $btn = $(this);
    var targetId = $btn.attr("data-target");
    if (!targetId) return;

    var $media = $btn.closest(".loc-media");
    $media.find(".js-locTab")
          .removeClass("is-active")
          .attr("aria-selected", "false");
    $btn.addClass("is-active").attr("aria-selected", "true");

    $media.find(".loc-panel").removeClass("is-active").prop("hidden", true);
    $("#" + targetId).addClass("is-active").prop("hidden", false);
  });

  /* =========================
     7) 메인 제철/이벤트 멀티 팝업
  ========================= */
  var POPUP_HIDE_KEY = "hr_main_popup_hide_date";
  var $popup = $("#hrMainPopup");
  var popupSwiper = null;

  function todayYmdKey() {
    var d = new Date();
    var m = d.getMonth() + 1;
    var day = d.getDate();
    return d.getFullYear() + "-" + (m < 10 ? "0" : "") + m + "-" + (day < 10 ? "0" : "") + day;
  }

  function isHiddenToday() {
    try {
      return localStorage.getItem(POPUP_HIDE_KEY) === todayYmdKey();
    } catch (e) {
      return false;
    }
  }

  function hideToday() {
    try {
      localStorage.setItem(POPUP_HIDE_KEY, todayYmdKey());
    } catch (e) {}
  }

  function initPopupSwiper() {
    if (popupSwiper || typeof window.Swiper !== "function") return;
    var el = document.getElementById("hrPopupSwiper");
    if (!el) return;

    var count = parseInt($popup.attr("data-count"), 10) || 0;
    popupSwiper = new window.Swiper(el, {
      slidesPerView: 1,
      loop: count > 1,
      speed: 420,
      grabCursor: count > 1,
      autoplay: count > 1 ? { delay: 4500, disableOnInteraction: true } : false,
      pagination: count > 1 ? { el: ".hr-popup__pagination", clickable: true } : false,
      navigation: count > 1 ? {
        nextEl: ".hr-popup__swiper .swiper-button-next",
        prevEl: ".hr-popup__swiper .swiper-button-prev"
      } : false
    });
  }

  function openMainPopup() {
    if (!$popup.length) return;
    closeMobileMenu();
    $popup.addClass("is-open").attr("aria-hidden", "false");
    $("html").addClass("is-modal-open");
    if (typeof window.setFullpageEnabled === "function") {
      window.setFullpageEnabled(false);
    }

    initPopupSwiper();
    if (popupSwiper) popupSwiper.update();
  }

  function closeMainPopup() {
    if (!$popup.length || !$popup.hasClass("is-open")) return;
    $popup.removeClass("is-open").attr("aria-hidden", "true");
    $("html").removeClass("is-modal-open");
    if (typeof window.setFullpageEnabled === "function") {
      window.setFullpageEnabled(true);
    }
  }

  if ($popup.length) {
    if (!isHiddenToday()) {
      setTimeout(openMainPopup, 180);
    }

    $(document).on("click", ".js-popupClose", closeMainPopup);

    $(document).on("click", ".js-popupHideToday", function () {
      hideToday();
      closeMainPopup();
    });

    $(document).on("click", ".js-openMainPopup", openMainPopup);

    $(document).on("keydown", function (e) {
      if (e.key === "Escape" && $popup.hasClass("is-open")) {
        closeMainPopup();
      }
    });
  }
});