(function (w, $) {
  "use strict";

  function trimText($el) {
    return $.trim($el.text());
  }

  function setPill($tr, useYn) {
    // td-use 안에 pill이 있으면 갱신, 없으면 텍스트만 갱신
    var $td = $tr.find(".td-use");
    var $pill = $td.find(".admin-pill");

    if ($pill.length) {
      $pill
        .text(useYn)
        .removeClass("is-on is-off")
        .addClass(useYn === "Y" ? "is-on" : "is-off");
    } else {
      $td.text(useYn);
    }
  }

  function getUseYn($tr) {
    // pill이 있으면 pill 텍스트, 아니면 td text
    var $pill = $tr.find(".td-use .admin-pill");
    if ($pill.length) return $.trim($pill.text());
    return $.trim($tr.find(".td-use").text());
  }

  function ctxPath() {
    // 프로젝트에서 ctx 전역을 쓰면 우선 사용
    if (w.ctx) return w.ctx;
    // 아니면 빈값(루트 배포 가정)
    return "";
  }

  var Category = {
    init: function () {
      var $body = $("body");
      if (!$body.hasClass("page-adminCategory")) return;

      var $root = $(".admin-wrap");
      if ($root.length === 0) return;

      // reset
      $root.on("click", "#btnReset", function () {
        Category.resetForm();
      });

      // edit
      $root.on("click", ".btnEdit", function () {
        var $tr = $(this).closest("tr");
        Category.fillFormFromRow($tr);
      });

      // toggle use
      $root.on("click", ".btnToggle", function () {
        var $tr = $(this).closest("tr");
        Category.toggleUse($tr, $(this));
      });
    },

    resetForm: function () {
      $("#categoryId").val("");
      $("#categoryName").val("");
      $("#sortNo").val("0");
      $("#useYn").val("Y");

      // row highlight 제거
      $(".admin-table tr").removeClass("is-editing");
    },

    fillFormFromRow: function ($tr) {
      var id = $tr.data("id");
      var name = trimText($tr.find(".td-name"));
      var sort = trimText($tr.find(".td-sort"));
      var useYn = getUseYn($tr);

      $("#categoryId").val(id);
      $("#categoryName").val(name);
      $("#sortNo").val(sort || "0");
      $("#useYn").val(useYn === "N" ? "N" : "Y");

      $(".admin-table tr").removeClass("is-editing");
      $tr.addClass("is-editing");

      // 상단으로
      w.scrollTo(0, 0);
    },

    toggleUse: function ($tr, $btn) {
      var id = $tr.data("id");
      var cur = getUseYn($tr);
      var next = (cur === "Y") ? "N" : "Y";

      // 중복 클릭 방지
      if ($btn.data("loading")) return;
      $btn.data("loading", true);

      $.ajax({
        type: "POST",
        url: ctxPath() + "/admin/category/toggleUse.do",
        data: { categoryId: id, useYn: next },
        dataType: "json"
      })
        .done(function (res) {
          if (res && res.ok) {
            // 화면 갱신 (리로드 없이)
            setPill($tr, next);

            // 버튼 텍스트도 맞춰주기
            // cur=Y면 버튼은 "미사용", cur=N이면 "사용"
            $btn.text(next === "Y" ? "미사용" : "사용");
          } else {
            alert("처리 실패");
          }
        })
        .fail(function () {
          alert("서버 오류");
        })
        .always(function () {
          $btn.data("loading", false);
        });
    }
  };


  // expose (선택)
  w.Admin = w.Admin || {};
  w.Admin.category = Category;

  $(Category.init);
})(window, jQuery);
