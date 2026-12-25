(function () {
  var meta = document.querySelector('meta[name="ctx"]');
  window.ctx = meta ? (meta.getAttribute('content') || '') : '';
})();

$(function () {

  /* =========================
   * 1) 모바일 전체메뉴(패널/오버레이) 토글
   * - main에서만 DOM이 존재할 수 있으니 존재 체크
   * ========================= */
  function hasMobileMenuDomOpen() {
    return $('.hr-mobileMenuOverlay').length && $('.hr-mobileMenuPanel').length && $('.hr-mobileMenuToggle').length;
  }
  function hasMobileMenuDomClose() {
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
    // 검색 시트가 열려있지 않을 때만 fullpage 복구
    if (!$('#hrSearchSheet').hasClass('is-open')) {
      setFullpageEnabled(true);
    }
  }

  // 다른 모듈(검색 시트 등)에서도 호출할 수 있도록 노출
  window.HRMobileMenu = {
    open: openMobileMenu,
    close: closeMobileMenu
  };

  // 패널 클릭은 전파 방지(안전장치)
  $(document).on('click', '.hr-mobileMenuPanel', function (e) {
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
  $(document).on('click', '.hr-mobileMenuPanel a', function () {
    var href = $(this).attr('href') || '';
    if (href === '#' || $(this).data('noClose')) return;
    closeMobileMenu();
  });

  // ESC 닫기
  $(document).on('keydown', function (e) {
    if (e.key === 'Escape') closeMobileMenu();
  });

  // 리사이즈 시(PC로 넘어가면) 자동 닫기
  $(window).on('resize', function () {
    if (window.matchMedia && window.matchMedia('(min-width: 992px)').matches) {
      closeMobileMenu();
    }
  });

  // 게시판 드롭다운 aria-expanded 동기화(선택)
  $(document).on('mouseenter focusin', '.hr-navItem--dropdown', function () {
    $(this).find('.hr-navLink').attr('aria-expanded', 'true');
  });
  $(document).on('mouseleave focusout', '.hr-navItem--dropdown', function (e) {
    if ($(this).has(e.relatedTarget).length) return;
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

    if (hasFullpage()) {
      e.preventDefault();
      closeMobileMenu();

      try {
        $.fn.fullpage.moveTo(anchor);
        if (location.hash !== '#' + anchor) {
          history.replaceState(null, '', '#' + anchor);
        }
      } catch (err) {}
      return;
    }

    e.preventDefault();
    closeMobileMenu();
    window.location.href = (window.ctx || '') + '/main.do#' + anchor;
  });

});


/* =========================
 * 로딩 오버레이
 * ========================= */
window.HRLoading = {
  open: function (text) {
    if (text) $('#hrLoading .hr-loading__text').text(text);
    $('#hrLoading').fadeIn(120).attr('aria-hidden', 'false');
  },
  close: function () {
    $('#hrLoading').hide().attr('aria-hidden', 'true');
  }
};

// 뒤로가기 / bfcache 복원 때 로딩 남는 거 방지
$(window).on('pageshow', function () {
  if (window.HRLoading) HRLoading.close();
});


/* =========================
 * 폼 submit 훅 (중복제출 방지 + 로딩) + Footer 토글
 * ========================= */
$(function () {

  function bindLoadingSubmit(selector, text) {
    var $f = $(selector);
    if ($f.length === 0) return;
    $f.on('submit', function () {
      HRLoading.open(text);
      $(this).find(':submit').prop('disabled', true);
    });
  }

  bindLoadingSubmit('#loginForm',  '로그인 중…');
  bindLoadingSubmit('#joinForm',   '가입 처리 중…');
  bindLoadingSubmit('#findPwForm', '비밀번호 찾기 메일 전송중…');
  bindLoadingSubmit('#findIdForm', '아이디 찾기 처리중…');
  bindLoadingSubmit('#qnaForm',    'QnA 등록중…');

  /* Footer 토글 */
  var $toggle = $('.hr-footer__toggle');
  var $panel  = $('.hr-footer__panel');

  if ($toggle.length && $panel.length) {
    $panel.hide().attr('aria-hidden', 'true');
    $toggle.attr('aria-expanded', 'false');

    $toggle.on('click', function () {
      var expanded = $toggle.attr('aria-expanded') === 'true';
      $toggle.attr('aria-expanded', String(!expanded));
      $panel.attr('aria-hidden', String(expanded));
      $panel.stop(true, true).slideToggle(200);
    });
  }

});


function setFullpageEnabled(enabled) {
  // fullpage.js v3+
  if (window.fullpage_api && typeof fullpage_api.setAllowScrolling === 'function') {
    fullpage_api.setAllowScrolling(enabled);
    if (typeof fullpage_api.setKeyboardScrolling === 'function') {
      fullpage_api.setKeyboardScrolling(enabled);
    }
    return;
  }

  // fullpage.js v2 (jQuery plugin 방식)
  if (window.jQuery && $.fn && $.fn.fullpage) {
    try { $.fn.fullpage.setAllowScrolling(enabled); } catch (e) {}
    try { $.fn.fullpage.setKeyboardScrolling(enabled); } catch (e) {}
  }
}


/* ==================================================
 * Menu Search Sheet + Autocomplete (전역 시트 & /menu/list.do 공용)
 * - XSS/ReDoS 방어: innerHTML·정규식 미사용, textContent + createTextNode 사용
 * - 모바일 최적화: 220ms 디바운스 + AbortController 이전 요청 취소
 * ================================================== */
(function () {
  var STORAGE_KEY = 'hr_recent_menu_keywords';
  var MAX_RECENT = 6;

  function getCtx() {
    return window.ctx || '';
  }

  function cleanKeyword(raw) {
    return String(raw || '')
      .replace(/[\u0000-\u001F\u007F]/g, '')
      .replace(/\s+/g, ' ')
      .trim()
      .slice(0, 50);
  }

  function loadRecent() {
    try {
      var raw = localStorage.getItem(STORAGE_KEY);
      var list = raw ? JSON.parse(raw) : [];
      return Array.isArray(list)
        ? list.filter(function (v) { return typeof v === 'string' && v.trim(); })
        : [];
    } catch (e) {
      return [];
    }
  }

  function saveRecent(keyword) {
    var clean = cleanKeyword(keyword);
    if (!clean) return;
    try {
      var list = loadRecent().filter(function (item) { return item !== clean; });
      list.unshift(clean);
      localStorage.setItem(STORAGE_KEY, JSON.stringify(list.slice(0, MAX_RECENT)));
    } catch (e) {}
  }

  function sanitizeImageUrl(url, ctx) {
    var fallback = ctx + '/images/main/default-menu.png';
    if (typeof url !== 'string') return fallback;
    var trimmed = url.trim();
    if (!trimmed) return fallback;
    if (/^https?:\/\//i.test(trimmed)) return trimmed;
    if (trimmed.charAt(0) === '/') {
      if (ctx && trimmed.indexOf(ctx + '/') === 0) return trimmed;
      return ctx + trimmed;
    }
    return fallback;
  }

  function formatPriceText(item) {
    if (item.marketPriceYn === 'Y') {
      return item.priceText && String(item.priceText).trim()
        ? String(item.priceText).trim()
        : '시가';
    }
    var num = Number(item.menuPrice);
    return isNaN(num) ? '' : num.toLocaleString('ko-KR') + '원';
  }

  function appendHighlightedText(parent, text, keyword) {
    var str = String(text || '');
    var kw = String(keyword || '').trim();
    if (!kw) {
      parent.appendChild(document.createTextNode(str));
      return;
    }

    var lowerStr = str.toLowerCase();
    var lowerKw = kw.toLowerCase();
    var pos = 0;
    var idx = lowerStr.indexOf(lowerKw, pos);

    while (idx !== -1) {
      if (idx > pos) {
        parent.appendChild(document.createTextNode(str.slice(pos, idx)));
      }
      var mark = document.createElement('mark');
      mark.textContent = str.slice(idx, idx + kw.length);
      parent.appendChild(mark);
      pos = idx + kw.length;
      idx = lowerStr.indexOf(lowerKw, pos);
    }
    if (pos < str.length) {
      parent.appendChild(document.createTextNode(str.slice(pos)));
    }
  }

  function renderRecentChips() {
    var sec = document.getElementById('hrRecentSearchSec');
    var box = document.getElementById('hrRecentSearchChips');
    if (!sec || !box) return;

    var list = loadRecent();
    box.textContent = '';

    if (list.length === 0) {
      sec.style.display = 'none';
      return;
    }

    var ctx = getCtx();
    list.forEach(function (kw) {
      var a = document.createElement('a');
      a.className = 'hr-searchChip';
      a.href = ctx + '/menu/list.do?keyword=' + encodeURIComponent(kw);
      a.textContent = kw;
      box.appendChild(a);
    });
    sec.style.display = 'block';
  }

  /**
   * 공용 자동완성 바인더 (헤더 검색 시트 + /menu/list.do 페이지 검색창 둘 다 사용)
   */
  function bindMenuAutocomplete(opts) {
    var input = opts.input;
    var container = opts.container;
    var listEl = opts.listEl;
    var defaultSec = opts.defaultSec || null;
    var wrapperEl = opts.wrapperEl || null;

    if (!input || !container || !listEl) return null;

    var debounceTimer = null;
    var activeAbort = null;
    var activeIndex = -1;

    function hideSuggest() {
      container.style.display = 'none';
      listEl.textContent = '';
      activeIndex = -1;
      if (defaultSec) defaultSec.style.display = 'block';
    }

    function renderItems(items, keyword) {
      var ctx = getCtx();
      var fallbackImg = ctx + '/images/main/default-menu.png';

      listEl.textContent = '';
      activeIndex = -1;
      if (defaultSec) defaultSec.style.display = 'none';
      container.style.display = 'block';

      if (!Array.isArray(items) || items.length === 0) {
        var empty = document.createElement('div');
        empty.className = 'hr-suggestEmpty';
        empty.textContent = '"' + keyword + '"와 일치하는 메뉴가 없습니다.';
        listEl.appendChild(empty);
        return;
      }

      items.forEach(function (item) {
        if (!item || !/^\d+$/.test(String(item.menuId))) return;

        var a = document.createElement('a');
        a.className = 'hr-suggestItem';
        a.setAttribute('role', 'option');
        a.href = ctx + '/menu/list.do?focusMenuId=' + encodeURIComponent(String(item.menuId));
        a.addEventListener('click', function () {
          saveRecent(item.menuName || keyword);
        });

        var img = document.createElement('img');
        img.className = 'hr-suggestItem__thumb';
        img.alt = String(item.menuName || '');
        img.loading = 'lazy';
        img.src = sanitizeImageUrl(item.imgViewUrl, ctx);
        img.onerror = function () {
          this.onerror = null;
          this.src = fallbackImg;
        };

        var info = document.createElement('div');
        info.className = 'hr-suggestItem__info';

        var top = document.createElement('div');
        top.className = 'hr-suggestItem__top';

        var nameEl = document.createElement('span');
        nameEl.className = 'hr-suggestItem__name';
        appendHighlightedText(nameEl, item.menuName, keyword);
        top.appendChild(nameEl);

        if (item.soldoutYn === 'Y') {
          var badge = document.createElement('span');
          badge.className = 'hr-suggestItem__soldout';
          badge.textContent = '품절';
          top.appendChild(badge);
        }

        var sub = document.createElement('div');
        sub.className = 'hr-suggestItem__sub';

        var catEl = document.createElement('span');
        catEl.textContent = String(item.categoryName || '');

        var dot = document.createElement('span');
        dot.textContent = '·';

        var priceEl = document.createElement('span');
        priceEl.className = 'hr-suggestItem__price';
        priceEl.textContent = formatPriceText(item);

        sub.appendChild(catEl);
        sub.appendChild(dot);
        sub.appendChild(priceEl);

        info.appendChild(top);
        info.appendChild(sub);

        a.appendChild(img);
        a.appendChild(info);
        listEl.appendChild(a);
      });

      var allLink = document.createElement('a');
      allLink.className = 'hr-suggestAll';
      allLink.href = ctx + '/menu/list.do?keyword=' + encodeURIComponent(keyword);
      allLink.textContent = '"' + keyword + '" 전체 검색 결과 보기 →';
      allLink.addEventListener('click', function () {
        saveRecent(keyword);
      });
      listEl.appendChild(allLink);
    }

    function fetchSuggest(keyword) {
      if (activeAbort) {
        activeAbort.abort();
        activeAbort = null;
      }

      var ctx = getCtx();
      var url = ctx + '/menu/suggest.do?keyword=' + encodeURIComponent(keyword);
      var fetchOpts = {
        method: 'GET',
        headers: {
          'Accept': 'application/json',
          'X-Requested-With': 'XMLHttpRequest'
        },
        credentials: 'same-origin'
      };

      if (typeof AbortController !== 'undefined') {
        activeAbort = new AbortController();
        fetchOpts.signal = activeAbort.signal;
      }

      fetch(url, fetchOpts)
        .then(function (res) {
          if (!res.ok) throw new Error('HTTP ' + res.status);
          return res.json();
        })
        .then(function (data) {
          renderItems(data, keyword);
        })
        .catch(function (err) {
          if (err && err.name === 'AbortError') return;
          hideSuggest();
        });
    }

    function trigger() {
      var kw = cleanKeyword(input.value);
      if (debounceTimer) clearTimeout(debounceTimer);

      if (!kw) {
        if (activeAbort) {
          activeAbort.abort();
          activeAbort = null;
        }
        hideSuggest();
        return;
      }

      debounceTimer = setTimeout(function () {
        fetchSuggest(kw);
      }, 220);
    }

    input.addEventListener('input', trigger);

    // 페이지 드롭다운 모드일 때: 포커스 시 입력값 있으면 자동완성 다시 열기
    if (wrapperEl) {
      input.addEventListener('focus', function () {
        var kw = cleanKeyword(input.value);
        if (kw) fetchSuggest(kw);
      });

      document.addEventListener('click', function (e) {
        if (!wrapperEl.contains(e.target)) {
          hideSuggest();
        }
      });
    }

    // 키보드 ↑/↓/Enter/Escape 제어
    input.addEventListener('keydown', function (e) {
      if (e.key === 'Escape' && wrapperEl && container.style.display !== 'none') {
        e.preventDefault();
        hideSuggest();
        return;
      }

      if (container.style.display === 'none') return;
      var links = listEl.querySelectorAll('a.hr-suggestItem, a.hr-suggestAll');
      if (!links.length) return;

      if (e.key === 'ArrowDown') {
        e.preventDefault();
        activeIndex = (activeIndex + 1) % links.length;
      } else if (e.key === 'ArrowUp') {
        e.preventDefault();
        activeIndex = (activeIndex - 1 + links.length) % links.length;
      } else if (e.key === 'Enter' && activeIndex >= 0) {
        e.preventDefault();
        links[activeIndex].click();
        return;
      } else {
        return;
      }

      Array.prototype.forEach.call(links, function (el, i) {
        el.classList.toggle('is-active', i === activeIndex);
      });
    });

    return {
      hide: hideSuggest,
      triggerNow: function () {
        var kw = cleanKeyword(input.value);
        if (kw) fetchSuggest(kw);
        else hideSuggest();
      }
    };
  }

  document.addEventListener('DOMContentLoaded', function () {
    /* 1) 전역 헤더 검색 시트 + 자동완성 */
    var sheet = document.getElementById('hrSearchSheet');
    var globalInput = document.getElementById('hrGlobalSearchInput');
    var openBtns = document.querySelectorAll('.js-openMenuSearch');
    var closeBtns = document.querySelectorAll('.js-closeMenuSearch');
    var clearAllBtn = document.getElementById('hrClearRecentSearch');

    if (sheet) {
      var sheetSuggest = bindMenuAutocomplete({
        input: globalInput,
        container: document.getElementById('hrSuggestSec'),
        listEl: document.getElementById('hrSuggestList'),
        defaultSec: document.getElementById('hrSearchDefaultSec')
      });

      function openSheet() {
        if (window.HRMobileMenu) window.HRMobileMenu.close();
        renderRecentChips();
        if (sheetSuggest) sheetSuggest.triggerNow();

        sheet.classList.add('is-open');
        sheet.setAttribute('aria-hidden', 'false');
        document.documentElement.classList.add('is-modal-open');
        setFullpageEnabled(false);

        Array.prototype.forEach.call(openBtns, function (b) {
          b.setAttribute('aria-expanded', 'true');
        });

        if (globalInput) {
          setTimeout(function () { globalInput.focus(); }, 60);
        }
      }

      function closeSheet() {
        sheet.classList.remove('is-open');
        sheet.setAttribute('aria-hidden', 'true');
        document.documentElement.classList.remove('is-modal-open');
        setFullpageEnabled(true);

        Array.prototype.forEach.call(openBtns, function (b) {
          b.setAttribute('aria-expanded', 'false');
        });
      }

      Array.prototype.forEach.call(openBtns, function (btn) {
        btn.addEventListener('click', openSheet);
      });

      Array.prototype.forEach.call(closeBtns, function (btn) {
        btn.addEventListener('click', closeSheet);
      });

      document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape' && sheet.classList.contains('is-open')) {
          closeSheet();
        }
      });

      if (clearAllBtn) {
        clearAllBtn.addEventListener('click', function () {
          try { localStorage.removeItem(STORAGE_KEY); } catch (e) {}
          renderRecentChips();
        });
      }
    }

    /* 2) /menu/list.do 본문 검색창 자동완성 */
    var pageInput = document.getElementById('menuPageSearchInput');
    if (pageInput) {
      bindMenuAutocomplete({
        input: pageInput,
        container: document.getElementById('menuPageSuggest'),
        listEl: document.getElementById('menuPageSuggestList'),
        wrapperEl: document.getElementById('menuPageSearchForm')
      });
    }

    /* 3) 모든 메뉴 검색 폼 제출 시 최근 검색어 저장 */
    var forms = document.querySelectorAll('form');
    Array.prototype.forEach.call(forms, function (form) {
      var action = form.getAttribute('action') || '';
      if (action.indexOf('/menu/list.do') === -1) return;
      form.addEventListener('submit', function () {
        var field = form.querySelector('input[name="keyword"]');
        if (field && field.value) {
          saveRecent(field.value);
        }
      });
    });
  });
})();

/* ==================================================
 * 공용 Toast + 주소 복사 + 모바일 배달안내 바텀시트
 * ================================================== */
(function () {
  var toastTimer = null;

  function showToast(msg) {
    var el = document.getElementById("hrGlobalToast");
    if (!el) {
      el = document.createElement("div");
      el.id = "hrGlobalToast";
      el.className = "hr-toast";
      el.setAttribute("role", "status");
      el.setAttribute("aria-live", "polite");
      document.body.appendChild(el);
    }
    el.textContent = msg || "완료되었습니다.";
    el.classList.add("is-show");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(function () {
      el.classList.remove("is-show");
    }, 1800);
  }

  window.HRToast = { show: showToast };

  function copyToClipboard(text) {
    if (!text) return;
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(text)
        .then(function () { showToast("주소가 복사되었습니다."); })
        .catch(function () { fallbackCopy(text); });
      return;
    }
    fallbackCopy(text);
  }

  function fallbackCopy(text) {
    var ta = document.createElement("textarea");
    ta.value = text;
    ta.style.position = "fixed";
    ta.style.left = "-9999px";
    document.body.appendChild(ta);
    ta.focus();
    ta.select();
    try {
      document.execCommand("copy");
      showToast("주소가 복사되었습니다.");
    } catch (e) {
      alert("복사할 주소: " + text);
    }
    document.body.removeChild(ta);
  }

  document.addEventListener("click", function (e) {
    var btn = e.target.closest ? e.target.closest(".js-copyText") : null;
    if (!btn) return;
    e.preventDefault();
    copyToClipboard(btn.getAttribute("data-copy") || "");
  });

  document.addEventListener("DOMContentLoaded", function () {
    var sheet = document.getElementById("hrDeliverySheet");
    if (!sheet) return;

    function openSheet() {
      if (window.HRMobileMenu) window.HRMobileMenu.close();
      sheet.classList.add("is-open");
      sheet.setAttribute("aria-hidden", "false");
      document.documentElement.classList.add("is-modal-open");
      if (typeof window.setFullpageEnabled === "function") {
        window.setFullpageEnabled(false);
      }
      var triggers = document.querySelectorAll(".js-openDeliverySheet");
      Array.prototype.forEach.call(triggers, function (b) {
        b.setAttribute("aria-expanded", "true");
      });
    }

    function closeSheet() {
      if (!sheet.classList.contains("is-open")) return;
      sheet.classList.remove("is-open");
      sheet.setAttribute("aria-hidden", "true");
      document.documentElement.classList.remove("is-modal-open");
      if (typeof window.setFullpageEnabled === "function") {
        window.setFullpageEnabled(true);
      }
      var triggers = document.querySelectorAll(".js-openDeliverySheet");
      Array.prototype.forEach.call(triggers, function (b) {
        b.setAttribute("aria-expanded", "false");
      });
    }

    document.addEventListener("click", function (e) {
      if (e.target.closest && e.target.closest(".js-openDeliverySheet")) {
        e.preventDefault();
        openSheet();
      } else if (e.target.closest && e.target.closest(".js-closeDeliverySheet")) {
        e.preventDefault();
        closeSheet();
      }
    });

    document.addEventListener("keydown", function (e) {
      if (e.key === "Escape" && sheet.classList.contains("is-open")) {
        closeSheet();
      }
    });
  });
})();