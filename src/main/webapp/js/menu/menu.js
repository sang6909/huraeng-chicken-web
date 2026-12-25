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

  var lastFocusEl = null;

  function openModal($card) {
    lastFocusEl = document.activeElement;

    var name = $card.data("name") || "";
    var p  = $card.data("price");
    var mp = (($card.data("market-price") || "N") + "").toUpperCase();
    var pt = $card.data("price-text") || "";
    var d  = $.trim($card.data("desc") || "");
    var c  = $card.data("cat") || "";
    var im = $card.data("img") || "";
    var so = (($card.data("soldout") || "N") + "").toUpperCase();

    $title.text(name);
    $cat.text(c);

    if (d) {
      $desc.text(d).show();
    } else {
      $desc.text("").hide();
    }

    if (mp === "Y") {
      $price.text(pt ? pt : "시가");
    } else {
      var n = parseInt(p, 10);
      $price.text(isNaN(n) ? "" : (n.toLocaleString("ko-KR") + "원"));
    }

    $img.attr({ src: im, alt: name });

    $img.off("error").on("error", function () {
      $(this).off("error");
      var ctx = window.ctx || "";
      $(this).attr("src", ctx + "/images/main/default-menu.png");
    });

    $soldout.toggle(so === "Y");

    $modal.addClass("is-open").attr("aria-hidden", "false");
    $("html").addClass("is-modal-open");

    var closeBtn = $modal.find("[data-close='1']").filter("button,a,[tabindex]").first()[0];
    if (closeBtn) closeBtn.focus();
  }

  function closeModal() {
    $modal.removeClass("is-open").attr("aria-hidden", "true");
    $("html").removeClass("is-modal-open");

    if (lastFocusEl && lastFocusEl.focus) lastFocusEl.focus();
  }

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

  $(document).on("click", ".menu-card", function () {
    openModal($(this));
  });

  $(document).on("click", "#menuModal [data-close='1']", function () {
    closeModal();
  });

  $(document).on("keydown", function (e) {
    if (e.key === "Escape" && $modal.hasClass("is-open")) {
      e.preventDefault();
      closeModal();
      return;
    }
    trapFocus(e);
  });

  $(document).on("keydown", ".menu-card", function (e) {
    if (e.key === "Enter" || e.key === " ") {
      e.preventDefault();
      openModal($(this));
    }
  });
})(window.jQuery);