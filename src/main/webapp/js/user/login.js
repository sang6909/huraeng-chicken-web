$(function () {
  "use strict";

  var baseCtx = window.ctx || "";

  // 비밀번호 보기/숨김 토글
  $(document).on("click", ".js-pwToggle", function () {
    var targetSel = $(this).attr("data-target");
    var $input = targetSel ? $(targetSel) : $();
    if (!$input.length) return;
    var isPw = $input.attr("type") === "password";
    $input.attr("type", isPw ? "text" : "password");
    $(this).text(isPw ? "숨김" : "보기");
  });

  function startCooldown($btn, sec) {
    var remain = parseInt(sec, 10) || 60;
    var originalText = $btn.data("origText") || $btn.text();
    $btn.data("origText", originalText);
    $btn.prop("disabled", true);
    $btn.text("다시 보내기 (" + remain + "초)");

    var timer = setInterval(function () {
      remain--;
      if (remain <= 0) {
        clearInterval(timer);
        $btn.prop("disabled", false).text(originalText);
      } else {
        $btn.text("다시 보내기 (" + remain + "초)");
      }
    }, 1000);
  }

  // 기존 대기 세션용 재발송 호환
  $(document).on("click", "#btnResendVerify", function () {
    var $btn = $(this).prop("disabled", true);
    $.ajax({
      url: baseCtx + "/user/resendVerifyPending.do",
      type: "POST",
      dataType: "json"
    })
      .done(function (res) {
        if (res && res.ok) {
          alert(res.msg || "인증 메일을 다시 발송했습니다. 이메일을 확인해주세요.");
          startCooldown($btn, 60);
          return;
        }
        if (res && res.errorSec) {
          alert(res.errorMsg || (res.errorSec + "초 후에 다시 시도해주세요."));
          startCooldown($btn, parseInt(res.errorSec, 10));
          return;
        }
        alert((res && res.errorMsg) ? res.errorMsg : "요청을 처리할 수 없습니다.");
        $btn.prop("disabled", false);
      })
      .fail(function () {
        alert("재발송에 실패했습니다. 잠시 후 다시 시도해주세요.");
        $btn.prop("disabled", false);
      });
  });

  function validEmail(v) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v || "");
  }

  // 아이디 찾기 / 비밀번호 찾기 이메일 형식 검증
  function bindEmailForm(selector) {
    var $form = $(selector);
    if (!$form.length) return;
    var $email = $form.find("#email");
    var $err = $form.find(".js-inlineErr");

    function showErr(t) {
      if ($err.length) $err.text(t).show();
      else alert(t);
    }

    function clearErr() {
      if ($err.length) $err.hide().text("");
    }

    $email.on("input", clearErr);

    $form.on("submit", function (e) {
      var v = $.trim($email.val() || "");
      $email.val(v);
      if (!validEmail(v)) {
        e.preventDefault();
        showErr("올바른 이메일 주소를 입력해주세요.");
        $email.focus();
        return false;
      }
      clearErr();
      return true;
    });
  }

  bindEmailForm("#findIdForm");
  bindEmailForm("#findPwForm");

  // 비밀번호 재설정 검증
  var $resetForm = $("#resetPwForm");
  if ($resetForm.length) {
    var $pw1 = $resetForm.find("#password");
    var $pw2 = $resetForm.find("#password2");
    var $err = $resetForm.find(".js-inlineErr");

    function showResetErr(t) {
      if ($err.length) $err.text(t).show();
      else alert(t);
    }

    function clearResetErr() {
      if ($err.length) $err.hide().text("");
    }

    function validateReset() {
      var v1 = ($pw1.val() || "").replace(/\s/g, "");
      var v2 = ($pw2.val() || "").replace(/\s/g, "");
      $pw1.val(v1);
      $pw2.val(v2);

      if (v1.length < 8 || v1.length > 50) {
        showResetErr("비밀번호는 공백 없이 8~50자로 입력해주세요.");
        return false;
      }
      if (v2.length > 0 && v1 !== v2) {
        showResetErr("비밀번호가 일치하지 않습니다.");
        return false;
      }
      if (v2.length === 0) {
        clearResetErr();
        return false;
      }
      clearResetErr();
      return true;
    }

    $pw1.on("input blur", validateReset);
    $pw2.on("input blur", validateReset);

    $resetForm.on("submit", function (e) {
      if (!validateReset()) {
        e.preventDefault();
        var v1 = $pw1.val() || "";
        if (v1.length < 8 || v1.length > 50) $pw1.focus();
        else $pw2.focus();
        return false;
      }
      return true;
    });
  }
});