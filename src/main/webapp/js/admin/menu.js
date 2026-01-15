(function ($, w) {
  "use strict";

  // ----------------------------
  // 공통 POST helper
  // ----------------------------
  function post(url, data, ok, fail, $lockBtn) {
    if ($lockBtn && $lockBtn.length) $lockBtn.prop("disabled", true);

    $.ajax({
      url: (w.ctx || "") + url,
      type: "POST",
      data: data,
      dataType: "json"
    })
      .done(function (res) {
        if (ok) ok(res);
      })
      .fail(function (xhr) {
        alert("처리 실패");
        if (fail) fail(xhr);
      })
      .always(function () {
        if ($lockBtn && $lockBtn.length) $lockBtn.prop("disabled", false);
      });
  }

  // ----------------------------
  // 페이지 이동 (페이징)
  //  - form id = menuForm 기준
  //  - 기존 document.forms[0] 때문에 나던 에러 방지
  // ----------------------------
  function goPage(pageNo) {
    var $f = $("#menuForm");
    if (!$f.length) {
      console.warn("#menuForm 이 없습니다. goPage()를 사용할 수 없습니다.");
      return;
    }

    var $h = $f.find("input[name='pageIndex']");
    if (!$h.length) {
      $h = $('<input type="hidden" name="pageIndex" />').appendTo($f);
    }

    $h.val(pageNo);
    $f.trigger("submit"); // 또는 $f[0].submit();
  }

  // 필요하면 JSP에서 onclick="goPage(2)" 같은 방식으로 쓰려고 전역으로 빼기
  w.goPage = goPage;

  // ----------------------------
  // 첨부파일 유틸
  // ----------------------------
  var MAX = 5 * 1024 * 1024;
  var allowExt = ["jpg", "jpeg", "png", "webp"];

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

  function validateOne(file) {
    if (!file) return true;

    var ext = extOf(file.name);
    if ($.inArray(ext, allowExt) === -1) {
      alert("이미지는 jpg/jpeg/png/webp만 가능합니다.");
      return false;
    }

    if (file.size > MAX) {
      alert("이미지는 " + bytes(MAX) + " 이하만 업로드 가능합니다.");
      return false;
    }

    return true;
  }

  function renderEmpty($list) {
    $list.html(
      '<li class="file-uploader__empty">여기에 이미지를 끌어다 놓거나, 위에서 선택하세요</li>'
    );
  }

  function renderPreview($list, file) {
    var safeName = $("<div/>").text(file.name).html();

    var html =
      '' +
      '<li class="file-uploader__item">' +
      '  <div class="file-uploader__left" style="gap:12px;">' +
      '    <img id="menuPreviewImg" alt="미리보기" style="width:64px;height:64px;object-fit:cover;border-radius:12px;border:1px solid rgba(0,0,0,.08);" />' +
      '    <div style="display:flex;flex-direction:column;gap:4px;">' +
      '      <div class="file-uploader__name">' + safeName + "</div>" +
      '      <div class="file-uploader__meta">' + bytes(file.size) + "</div>" +
      "    </div>" +
      "  </div>" +
      '  <button type="button" class="file-uploader__remove js-menuimg-remove" title="삭제" aria-label="삭제">×</button>' +
      "</li>";

    $list.html(html);

    var reader = new FileReader();
    reader.onload = function (e) {
      $("#menuPreviewImg").attr("src", e.target.result);
    };
    reader.readAsDataURL(file);
  }

  // ----------------------------
  // DOM Ready
  // ----------------------------
  $(function () {
    // ============================
    // 메뉴 리스트 토글/정렬 (동적 생성 대비: delegated)
    // ============================
    $(document).on("click", ".js-visible", function () {
      var $tr = $(this).closest("tr");
      var id = $tr.data("id");
      var $btn = $(this);

      post("/admin/menu/toggleVisibleYn.do", { menuId: id }, function (res) {
        if (res && res.ok) $btn.text(res.visibleYn);
      });
    });

    $(document).on("click", ".js-soldout", function () {
      var $tr = $(this).closest("tr");
      var id = $tr.data("id");
      var $btn = $(this);

      post("/admin/menu/toggleSoldout.do", { menuId: id }, function (res) {
        if (res && res.ok) $btn.text(res.soldoutYn);
      });
    });

    $(document).on("click", ".js-signature", function () {
      var $tr = $(this).closest("tr");
      var id = $tr.data("id");
      var $btn = $(this);

      post(
        "/admin/menu/toggleSignature.do",
        { menuId: id },
        function (res) {
          if (res && res.ok) {
            $btn.text(res.signatureYn);
          } else if (res && res.msg) {
            alert(res.msg);
          }
        },
        null,
        $btn
      );
    });

    $(document).on("click", ".js-sort-save", function () {
      var $tr = $(this).closest("tr");
      var id = $tr.data("id");
      var sortNo = $tr.find(".js-sort").val();

      post("/admin/menu/updateSort.do", { menuId: id, sortNo: sortNo }, function (res) {
        if (res && res.ok) alert("정렬 저장 완료");
      });
    });

    // ============================
    // 첨부파일 UI
    // ============================
    var $input = $("#menuImage");
    var $list = $("#menuImageUi");

    if ($input.length && $list.length) {
      // 초기 상태(선택된 파일 없으면 빈 문구)
      // renderEmpty($list); // 필요하면 주석 해제

      // 파일 선택
      $input.on("change", function () {
        var f = this.files && this.files[0] ? this.files[0] : null;

        if (!f) {
          renderEmpty($list);
          return;
        }

        if (!validateOne(f)) {
          $input.val("");
          renderEmpty($list);
          return;
        }

        // 새로 올리면 기존이미지 삭제예약 해제
        $("#deleteMenuImg").val("N");
        $(".js-oldmenuimg").removeClass("is-delete");

        renderPreview($list, f);
      });

      // 드롭존 효과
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
        if (!validateOne(f)) return;

        // 브라우저에 따라 제한이 있을 수 있음
        try {
          var ndt = new DataTransfer();
          ndt.items.add(f);
          $input[0].files = ndt.files;
          $input.trigger("change");
        } catch (err) {
          alert('드래그&드롭이 제한되는 브라우저입니다. "이미지 선택" 버튼으로 업로드해주세요.');
        }
      });

      // 선택된 파일 삭제
      $list.on("click", ".js-menuimg-remove", function () {
        $input.val("");
        renderEmpty($list);
      });

      // 기존 이미지 삭제예약 토글(수정폼)
      $(document).on("click", ".js-menuimg-toggle", function () {
        var $item = $(this).closest(".file-uploader__item");
        var $hid = $("#deleteMenuImg");
        if (!$hid.length) return;

        if ($hid.val() === "Y") {
          $hid.val("N");
          $item.removeClass("is-delete");
        } else {
          $hid.val("Y");
          $item.addClass("is-delete");
        }
      });
    }
  });
})(jQuery, window);
(function(){
  var chk = document.getElementById('marketPriceChk');
  var yn  = document.getElementById('marketPriceYn');
  var price = document.getElementById('menuPrice');
  var text = document.getElementById('priceText');

  if(!chk || !yn || !price || !text) return;

  // 초기 상태 반영
  chk.checked = (yn.value === 'Y');
  apply();

  chk.addEventListener('change', apply);

  function apply(){
    var isMarket = chk.checked;
    yn.value = isMarket ? 'Y' : 'N';

    // 시가면 가격은 0으로 고정(현재 DB NOT NULL 이라)
    if(isMarket){
      price.value = 0;
      price.setAttribute('readonly', 'readonly');
      price.classList.add('is-readonly');
      if(!text.value) text.value = '시가';
      text.removeAttribute('readonly');
    }else{
      price.removeAttribute('readonly');
      price.classList.remove('is-readonly');
      // 시가 아니면 priceText는 비워도 됨(선택)
      // text.value = '';
      text.setAttribute('readonly','readonly');
    }
  }
})();