(function(){
  // model에 담았으면 이게 우선, 아니면 param 사용
  var id = "${focusMenuId != null ? focusMenuId : param.focusMenuId}";
  if(!id) return;

  var el = document.getElementById("menu-" + id);
  if(!el) return;

  el.classList.add("is-focus");
  el.scrollIntoView({ behavior: "smooth", block: "center" });
})();

(function ($) {
  if (!$) return;

  var $modal = $("#menuModal");
  if ($modal.length === 0) return;

  var $img = $("#menuModalImg");
  var $title = $("#menuModalTitle");
  var $price = $("#menuModalPrice");
  var $desc = $("#menuModalDesc");
  var $cat = $("#menuModalCat");
  var $soldout = $("#menuModalSoldout");
  var $mid = $("#menuModalId");

  var lastFocusEl = null;

  function openModal($card) {
    lastFocusEl = document.activeElement;

    var name = $card.data("name") || "";
    var p  = $card.data("price");
    var mp = (($card.data("market-price") || "N") + "").toUpperCase();
    var pt = $card.data("price-text") || "";
    var d  = $card.data("desc") || "";
    var c  = $card.data("cat") || "";
    var im = $card.data("img") || "";
    var so = (($card.data("soldout") || "N") + "").toUpperCase();
    var id = $card.data("menu-id") || "";

    $title.text(name);
    $cat.text(c);
    $desc.text(d);
    $mid.text("#" + id);

    // ✅ 가격 처리(시가/문구/숫자)
    if (mp === "Y") {
      $price.text(pt ? pt : "시가");
    } else {
      var n = parseInt(p, 10);
      $price.text(isNaN(n) ? "" : (n.toLocaleString() + "원"));
    }

    $img.attr({ src: im, alt: name });

    // 이미지 에러 처리
    $img.off("error").on("error", function () {
      $(this).off("error");
      var ctx = window.ctx || "";
      $(this).attr("src", ctx + "/images/main/default-menu.png");
    });

    $soldout.toggle(so === "Y");

    $modal.addClass("is-open").attr("aria-hidden", "false");
    $("html").addClass("is-modal-open");

    // ✅ 실제 포커스 이동은 trigger 말고 focus()
    var closeBtn = $modal.find("[data-close='1']").filter("button,a,[tabindex]").first()[0];
    if (closeBtn) closeBtn.focus();
  }

  function closeModal() {
    $modal.removeClass("is-open").attr("aria-hidden", "true");
    $("html").removeClass("is-modal-open");

    if (lastFocusEl && lastFocusEl.focus) lastFocusEl.focus();
  }

  // ✅ 포커스 트랩: 모달 열렸을 때 Tab이 모달 밖으로 못 나가게
  function trapFocus(e) {
    if (!$modal.hasClass("is-open")) return;
    if (e.key !== "Tab") return;

    var $focusable = $modal.find(
      'a[href], button:not([disabled]), textarea, input, select, [tabindex]:not([tabindex="-1"])'
    ).filter(":visible");

    if ($focusable.length === 0) {
      e.preventDefault();
      return;
    }

    var first = $focusable[0];
    var last  = $focusable[$focusable.length - 1];
    var active = document.activeElement;

    // ✅ 포커스가 모달 밖이면(가끔 body/html에 남아있음) 첫 요소로 강제 진입
    if (!$modal[0].contains(active)) {
      e.preventDefault();
      first.focus();
      return;
    }

    if (e.shiftKey) {
      if (active === first) {
        e.preventDefault();
        last.focus();
      }
    } else {
      if (active === last) {
        e.preventDefault();
        first.focus();
      }
    }
  }

  // 카드 클릭 => 열기
  $(document).on("click", ".menu-card", function () {
    openModal($(this));
  });

  // 닫기(배경/닫기버튼)
  $(document).on("click", "#menuModal [data-close='1']", function () {
    closeModal();
  });

  // 키보드: ESC 닫기 + Tab 트랩
  $(document).on("keydown", function (e) {
    if (e.key === "Escape" && $modal.hasClass("is-open")) {
      e.preventDefault();
      closeModal();
      return;
    }
    trapFocus(e);
  });

  // 엔터/스페이스로 열기(접근성)
  $(document).on("keydown", ".menu-card", function (e) {
    if (e.key === "Enter" || e.key === " ") {
      e.preventDefault();
      openModal($(this));
    }
  });

})(window.jQuery);
