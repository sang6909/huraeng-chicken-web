(function ($, w) {
  "use strict";

  var MAX = 5 * 1024 * 1024;
  var allowExt = ["jpg", "jpeg", "png", "webp"];

  function trim(v) { return $.trim(v || ""); }

  function extOf(name) {
    var i = (name || "").lastIndexOf(".");
    return i >= 0 ? name.substring(i + 1).toLowerCase() : "";
  }

  function bytes(n) {
    n = Number(n) || 0;
    if (n < 1024) return n + " B";
    if (n < 1024 * 1024) return (n / 1024).toFixed(1) + " KB";
    return (n / (1024 * 1024)).toFixed(1) + " MB";
  }

  function showToast(msg) {
    var $t = $("#toast");
    if (!$t.length) return;
    $t.text(msg || "처리 완료").addClass("is-on");
    clearTimeout(w.__popupToastTimer);
    w.__popupToastTimer = setTimeout(function () {
      $t.removeClass("is-on");
    }, 1200);
  }

  function validateFile(file) {
    if (!file) return true;
    var ext = extOf(file.name);
    if ($.inArray(ext, allowExt) === -1) {
      alert("이미지는 jpg, jpeg, png, webp만 업로드 가능합니다.");
      return false;
    }
    if (file.size > MAX) {
      alert("이미지는 " + bytes(MAX) + " 이하만 업로드 가능합니다.");
      return false;
    }
    return true;
  }

  function renderPreview($list, file) {
    var safeName = $("<div/>").text(file.name).html();
    var html =
      '<li class="file-uploader__item">' +
        '<div class="file-uploader__left" style="gap:12px;">' +
          '<img id="popupPreviewImg" alt="미리보기" style="width:72px;height:72px;object-fit:cover;border-radius:10px;border:1px solid rgba(0,0,0,.08);" />' +
          '<div style="display:flex;flex-direction:column;gap:4px;min-width:0;">' +
            '<div class="file-uploader__name">' + safeName + '</div>' +
            '<div class="file-uploader__meta">' + bytes(file.size) + '</div>' +
          '</div>' +
        '</div>' +
        '<button type="button" class="file-uploader__remove js-popupimg-clear" title="선택 취소" aria-label="선택 취소">×</button>' +
      '</li>';
    $list.html(html);

    var reader = new FileReader();
    reader.onload = function (e) {
      $("#popupPreviewImg").attr("src", e.target.result);
    };
    reader.readAsDataURL(file);
  }

  $(function () {
    // 1) 목록: 활성 ON/OFF 즉시 토글
    $(document).on("click", ".js-popup-toggle", function () {
      var $btn = $(this);
      var id = $btn.data("id");
      if (!id || $btn.data("loading")) return;

      $btn.data("loading", true).prop("disabled", true);
      $.ajax({
        url: (w.ctx || "") + "/admin/popup/toggleActive.do",
        type: "POST",
        dataType: "json",
        data: { popupId: id }
      }).done(function (res) {
        if (res && res.ok) {
          var isOn = res.activeYn === "Y";
          $btn.text(isOn ? "ON" : "OFF")
              .removeClass("pill--on pill--off")
              .addClass(isOn ? "pill--on" : "pill--off");
          showToast(isOn ? "팝업 활성화됨" : "팝업 숨김 처리됨");
        } else {
          alert((res && res.msg) ? res.msg : "처리 실패");
        }
      }).fail(function () {
        alert("요청 실패(서버 오류)");
      }).always(function () {
        $btn.data("loading", false).prop("disabled", false);
      });
    });

    // 2) 목록: 삭제
    $(document).on("click", ".js-popup-del", function () {
      var id = $(this).data("id");
      var title = $(this).data("title") || "";
      if (!id) return;
      if (!confirm("이 팝업을 삭제할까요?\n\n" + title)) return;
      $("#popupDelId").val(id);
      $("#popupDelForm").submit();
    });

    // 3) 등록/수정 폼
    var $form = $("#popupForm");
    if (!$form.length) return;

    var $input = $("#popupImage");
    var $list = $("#popupImageUi");
    var initialHtml = $list.html();

    $input.on("change", function () {
      var f = this.files && this.files[0] ? this.files[0] : null;
      if (!f) {
        $list.html(initialHtml);
        return;
      }
      if (!validateFile(f)) {
        $input.val("");
        $list.html(initialHtml);
        return;
      }
      renderPreview($list, f);
    });

    $list.on("dragenter dragover", function (e) {
      e.preventDefault();
      e.stopPropagation();
      $list.addClass("is-over");
    });

    $list.on("dragleave", function (e) {
      e.preventDefault();
      e.stopPropagation();
      $list.removeClass("is-over");
    });

    $list.on("drop", function (e) {
      e.preventDefault();
      e.stopPropagation();
      $list.removeClass("is-over");

      var dt = e.originalEvent && e.originalEvent.dataTransfer;
      if (!dt || !dt.files || !dt.files.length) return;
      var f = dt.files[0];
      if (!validateFile(f)) return;

      try {
        var ndt = new DataTransfer();
        ndt.items.add(f);
        $input[0].files = ndt.files;
        $input.trigger("change");
      } catch (err) {
        alert('드래그&드롭이 제한되는 브라우저입니다. "이미지 선택" 버튼으로 업로드해주세요.');
      }
    });

    $list.on("click", ".js-popupimg-clear", function () {
      $input.val("");
      $list.html(initialHtml);
    });

    // URL 보정: 내부 경로(/...)는 유지, 외부 도메인은 https:// 자동 보완
    var $linkUrl = $("#linkUrl");
    var $linkTarget = $("#linkTarget");
    function normalizeUrl() {
      var v = trim($linkUrl.val());
      if (!v) {
        $linkUrl.val("");
        $linkTarget.val("SELF");
        return "";
      }
      if (v.charAt(0) === "/") {
        $linkUrl.val(v);
        return v;
      }
      if (!/^https?:\/\//i.test(v)) {
        v = "https://" + v;
      }
      $linkUrl.val(v);
      return v;
    }

    $linkUrl.on("blur", normalizeUrl);

    $form.on("submit", function (e) {
      normalizeUrl();
      var s = trim($("#startAt").val());
      var t = trim($("#endAt").val());
      if (s && t && s > t) {
        alert("노출 시작일이 종료일보다 늦을 수 없습니다.");
        $("#endAt").focus();
        e.preventDefault();
        return false;
      }
    });

    $(document).on("click", "#btnPopupDelete", function () {
      if (confirm("이 팝업을 삭제할까요?")) {
        $("#popupDeleteForm").submit();
      }
    });
  });
})(jQuery, window);