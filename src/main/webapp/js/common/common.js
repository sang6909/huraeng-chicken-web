(function () {
  var metaCtx = document.querySelector('meta[name="ctx"]');
  window.ctx = metaCtx ? (metaCtx.getAttribute('content') || '') : '';

  var metaCsrf = document.querySelector('meta[name="_csrf"]');
  window.HR_CSRF_TOKEN = metaCsrf ? (metaCsrf.getAttribute('content') || '') : '';

  function isSameOriginUrl(url) {
    if (!url || typeof url !== 'string') return true;
    var trimmed = url.trim();
    if (trimmed.charAt(0) === '/' && trimmed.indexOf('//') !== 0) return true;
    if (!/^[a-zA-Z][a-zA-Z0-9+.-]*:/.test(trimmed) && trimmed.indexOf('//') !== 0) return true;
    try {
      return new URL(trimmed, window.location.origin).origin === window.location.origin;
    } catch (e) {
      return false;
    }
  }

  function isSafeMethod(method) {
    var m = String(method || 'GET').toUpperCase();
    return m === 'GET' || m === 'HEAD' || m === 'OPTIONS' || m === 'TRACE';
  }

  function injectCsrfInput(form) {
    if (!form || !window.HR_CSRF_TOKEN) return;
    var method = String(form.getAttribute('method') || '').toUpperCase();
    if (method !== 'POST') return;
    var action = form.getAttribute('action') || '';
    if (action && !isSameOriginUrl(action)) return;

    var existing = form.querySelector('input[name="_csrf"]');
    if (!existing) {
      existing = document.createElement('input');
      existing.type = 'hidden';
      existing.name = '_csrf';
      form.appendChild(existing);
    }
    existing.value = window.HR_CSRF_TOKEN;
  }

  // 1) jQuery AJAX 전역 CSRF 헤더 자동 부착
  if (window.jQuery && $.ajaxPrefilter) {
    $.ajaxPrefilter(function (options, originalOptions, jqXHR) {
      if (!window.HR_CSRF_TOKEN) return;
      if (isSafeMethod(options.type)) return;
      if (options.crossDomain) return;
      if (!isSameOriginUrl(options.url)) return;
      jqXHR.setRequestHeader('X-CSRF-TOKEN', window.HR_CSRF_TOKEN);
    });
  }

  // 2) window.fetch 전역 CSRF 헤더 자동 부착 (Toast UI 이미지 업로드, 아케이드 게임 등)
  if (typeof window.fetch === 'function' && !window.__HR_FETCH_WRAPPED__) {
    window.__HR_FETCH_WRAPPED__ = true;
    var origFetch = window.fetch.bind(window);
    window.fetch = function (input, init) {
      if (window.HR_CSRF_TOKEN) {
        var url = (typeof input === 'string') ? input : (input && input.url ? input.url : '');
        var method = (init && init.method) ? init.method : (input && input.method ? input.method : 'GET');
        if (!isSafeMethod(method) && isSameOriginUrl(url)) {
          var nextInit = init ? Object.assign({}, init) : {};
          var headers = new Headers(nextInit.headers || (input && input.headers ? input.headers : undefined));
          if (!headers.has('X-CSRF-TOKEN')) {
            headers.set('X-CSRF-TOKEN', window.HR_CSRF_TOKEN);
          }
          nextInit.headers = headers;
          return origFetch(input, nextInit);
        }
      }
      return origFetch(input, init);
    };
  }

  // 3) 모든 POST 폼에 _csrf 자동 삽입 (페이지 로드 시 + submit 직전)
  document.addEventListener('DOMContentLoaded', function () {
    var forms = document.querySelectorAll('form');
    Array.prototype.forEach.call(forms, injectCsrfInput);
  });

  document.addEventListener('submit', function (e) {
    if (e.target && e.target.tagName === 'FORM') {
      injectCsrfInput(e.target);
    }
  }, true);
})();

$(function () {

  /* =========================
   * 1) 모바일 전체메뉴(패널/오버레이) 토글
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
    if (!$('#hrSearchSheet').hasClass('is-open')) {
      setFullpageEnabled(true);
    }
  }

  window.HRMobileMenu = {
    open: openMobileMenu,
    close: closeMobileMenu
  };

  $(document).on('click', '.hr-mobileMenuPanel', function (e) {
    e.stopPropagation();
  });

  $(document).on('click', '.hr-mobileMenuToggle', function () {
    if ($('.hr-mobileMenuPanel').hasClass('is-open')) closeMobileMenu();
    else openMobileMenu();
  });

  $(document).on('click', '.hr-mobileMenuClose, .hr-mobileMenuOverlay', closeMobileMenu);

  $(document).on('click', '.hr-mobileMenuPanel a', function () {
    var href = $(this).attr('href') || '';
    if (href === '#' || $(this).data('noClose')) return;
    closeMobileMenu();
  });

  $(document).on('keydown', function (e) {
    if (e.key === 'Escape') closeMobileMenu();
  });

  $(window).on('resize', function () {
    if (window.matchMedia && window.matchMedia('(min-width: 992px)').matches) {
      closeMobileMenu();
    }
  });

  $(document).on('mouseenter focusin', '.hr-navItem--dropdown', function () {
    $(this).find('.hr-navLink').attr('aria-expanded', 'true');
  });
  $(document).on('mouseleave focusout', '.hr-navItem--dropdown', function (e) {
    if ($(this).has(e.relatedTarget).length) return;
    $(this).find('.hr-navLink').attr('aria-expanded', 'false');
  });

  /* =========================
   * 2) 메인 섹션 이동 (.js-go)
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
    $('#hrLoading').addClass('is-open').attr('aria-hidden', 'false');
  },
  close: function () {
    $('#hrLoading').removeClass('is-open').attr('aria-hidden', 'true');
  }
};

$(window).on('pageshow', function () {
  if (window.HRLoading) HRLoading.close();
  $('form[data-hr-loading="true"]').each(function () {
    $(this).data('submitting', false).find(':submit').prop('disabled', false);
  });
});


/* =========================
 * 폼 submit 훅 (중복제출 방지 + 로딩) + Footer 토글
 * ========================= */
$(function () {

  function bindLoadingSubmit(selector, text) {
    var $f = $(selector);
    if ($f.length === 0) return;
    $f.attr('data-hr-loading', 'true');
    $f.on('submit', function (e) {
      var $form = $(this);
      setTimeout(function () {
        if (e.isDefaultPrevented() || $form.data('submitting')) return;
        $form.data('submitting', true);
        HRLoading.open(text);
        $form.find(':submit').prop('disabled', true);
      }, 0);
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
  if (window.fullpage_api && typeof fullpage_api.setAllowScrolling === 'function') {
    fullpage_api.setAllowScrolling(enabled);
    if (typeof fullpage_api.setKeyboardScrolling === 'function') {
      fullpage_api.setKeyboardScrolling(enabled);
    }
    return;
  }

  if (window.jQuery && $.fn && $.fn.fullpage) {
    try { $.fn.fullpage.setAllowScrolling(enabled); } catch (e) {}
    try { $.fn.fullpage.setKeyboardScrolling(enabled); } catch (e) {}
  }
}


/* ==================================================
 * Menu Search Sheet + Autocomplete (전역 시트 & /menu/list.do 공용)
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

    var pageInput = document.getElementById('menuPageSearchInput');
    if (pageInput) {
      bindMenuAutocomplete({
        input: pageInput,
        container: document.getElementById('menuPageSuggest'),
        listEl: document.getElementById('menuPageSuggestList'),
        wrapperEl: document.getElementById('menuPageSearchForm')
      });
    }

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