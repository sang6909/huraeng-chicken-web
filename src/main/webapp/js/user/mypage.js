(function ($) {
  "use strict";

  var PW_MIN = 8;
  var PW_MAX = 50;
  var baseCtx = window.ctx || "";

  function stripSpaces(v) {
    return (v || "").replace(/\s/g, "");
  }

  function isPwValid(v) {
    if (!v) return false;
    if (/\s/.test(v)) return false;
    return v.length >= PW_MIN && v.length <= PW_MAX;
  }

  function setHelp($out, msg, ok) {
    if (!$out || !$out.length) return;
    $out.text(msg || "").removeClass("ok bad");
    if (ok === true) $out.addClass("ok");
    else if (ok === false) $out.addClass("bad");
  }

  function startCooldown($btn, sec) {
    var remain = parseInt(sec, 10) || 60;
    var originalText = $btn.data("origText") || $btn.text();
    $btn.data("origText", originalText);
    $btn.prop("disabled", true).text("다시 보내기 (" + remain + "초)");

    var old = $btn.data("timer");
    if (old) clearInterval(old);

    var t = setInterval(function () {
      remain--;
      if (remain <= 0) {
        clearInterval(t);
        $btn.removeData("timer").prop("disabled", false).text(originalText);
      } else {
        $btn.text("다시 보내기 (" + remain + "초)");
      }
    }, 1000);
    $btn.data("timer", t);
  }

  $(function () {
    // 비밀번호 보기/숨김 토글
    $(document).on("click", ".js-pwToggle", function () {
      var targetSel = $(this).attr("data-target");
      var $input = targetSel ? $(targetSel) : $();
      if (!$input.length) return;
      var isPw = $input.attr("type") === "password";
      $input.attr("type", isPw ? "text" : "password");
      $(this).text(isPw ? "숨김" : "보기");
    });

    // 마이페이지에서 인증 메일 직접 재발송
    $(document).on("click", "#btnResendVerifyMyPage", function () {
      var $btn = $(this).prop("disabled", true);
      var $msg = $("#mypVerifyMsg");
      $msg.removeClass("ok bad").text("");

      $.ajax({
        url: baseCtx + "/user/resendVerifyPending.do",
        type: "POST",
        dataType: "json"
      })
        .done(function (res) {
          if (res && res.ok) {
            $msg.addClass("ok").text(res.msg || "인증 메일을 발송했습니다. 메일함(스팸함 포함)을 확인해주세요.");
            startCooldown($btn, 60);
            return;
          }
          var errText = (res && res.errorMsg) ? res.errorMsg : "요청을 처리할 수 없습니다.";
          $msg.addClass("bad").text(errText);
          if (res && res.errorSec) startCooldown($btn, res.errorSec);
          else $btn.prop("disabled", false);
        })
        .fail(function () {
          $msg.addClass("bad").text("발송에 실패했습니다. 잠시 후 다시 시도해주세요.");
          $btn.prop("disabled", false);
        });
    });

    // 1) 비밀번호 변경 폼 (일반 회원만 DOM 존재)
    var $pwForm = $("#pwForm");
    var $pw1 = $("#newPassword");
    var $pw2 = $("#newPassword2");
    var $out = $("#pwMatch");

    function checkMatch(live) {
      if (!$pw1.length || !$pw2.length || !$out.length) return false;

      var aRaw = $pw1.val() || "";
      var bRaw = $pw2.val() || "";
      var a = stripSpaces(aRaw);
      var b = stripSpaces(bRaw);
      if (a !== aRaw) $pw1.val(a);
      if (b !== bRaw) $pw2.val(b);

      if (a.length === 0 && b.length === 0) {
        setHelp($out, "", null);
        return false;
      }
      if (a.length > 0 && !isPwValid(a)) {
        setHelp($out, "비밀번호는 공백 없이 " + PW_MIN + "~" + PW_MAX + "자로 입력해주세요.", false);
        return false;
      }
      if (b.length === 0) {
        setHelp($out, live ? "비밀번호 확인을 입력해주세요." : "새 비밀번호 확인을 입력해주세요.", live ? null : false);
        return false;
      }
      if (a === b) {
        setHelp($out, "비밀번호가 일치합니다.", true);
        return true;
      }
      setHelp($out, "비밀번호가 일치하지 않습니다.", false);
      return false;
    }

    if ($pwForm.length) {
      $pw1.on("input", function () { checkMatch(true); });
      $pw2.on("input", function () { checkMatch(true); });

      $pwForm.on("submit", function (e) {
        if (!checkMatch(false)) {
          e.preventDefault();
          if (($pw2.val() || "").length === 0) $pw2.focus();
          else $pw1.focus();
          return false;
        }
        return true;
      });
    }

    // 2) 회원 탈퇴 폼 (소셜 회원은 비밀번호 검증 생략)
    var $wdForm = $("#withdrawForm");
    var $wdPw = $("#withdrawPw");

    if ($wdPw.length) {
      $wdPw.on("input", function () {
        var raw = $wdPw.val() || "";
        var cleaned = stripSpaces(raw);
        if (cleaned !== raw) $wdPw.val(cleaned);
      });
    }

    $wdForm.on("submit", function (e) {
      var isSocial = ($wdForm.attr("data-social") === "Y");

      if (!isSocial && $wdPw.length && !isPwValid($wdPw.val() || "")) {
        e.preventDefault();
        alert("비밀번호는 공백 없이 " + PW_MIN + "~" + PW_MAX + "자로 입력해주세요.");
        $wdPw.focus();
        return false;
      }
      if (!window.confirm("정말 탈퇴하시겠습니까?\n탈퇴 후에는 복구할 수 없습니다.")) {
        e.preventDefault();
        return false;
      }
      if (window.prompt('탈퇴하려면 "탈퇴"를 입력하세요.') !== "탈퇴") {
        e.preventDefault();
        alert("문구가 일치하지 않아 탈퇴가 취소되었습니다.");
        return false;
      }
      return true;
    });
  });
})(window.jQuery);