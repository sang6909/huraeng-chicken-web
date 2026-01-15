(function ($) {
  "use strict";

  /* =========================================================
     MYPAGE.JS (jQuery)
     - 비밀번호 변경: 정책(공백X, 8~50) + 실시간 일치 + submit 방어
     - 회원 탈퇴: 2중 확인 + 입력 기본 검증(선택이지만 추천)
     ========================================================= */

  // ===== 정책 설정 =====
  var PW_MIN = 8;
  var PW_MAX = 50;

  function stripSpaces(v) {
    return (v || "").replace(/\s/g, "");
  }

  function isPwValid(v) {
    if (!v) return false;
    if (/\s/.test(v)) return false;
    return v.length >= PW_MIN && v.length <= PW_MAX;
  }

  function setHelp($out, msg, ok) {
    if (!$out || $out.length === 0) return;
    $out.text(msg || "");
    // help + (ok/bad)만 유지
    $out.removeClass("ok bad").addClass(ok === true ? "ok" : (ok === false ? "bad" : ""));
  }

  $(function () {

    /* =========================================================
       1) 비밀번호 변경 폼
       ========================================================= */
    var $pwForm = $("#pwForm");
    var $pw1 = $("#newPassword");
    var $pw2 = $("#newPassword2");
    var $out = $("#pwMatch");

    // (선택) maxlength 동기화: HTML에 이미 있으면 이건 중복이어도 무해
    if ($pw1.length) $pw1.attr("maxlength", PW_MAX);
    if ($pw2.length) $pw2.attr("maxlength", PW_MAX);

    function checkMatch(live) {
      if ($pw1.length === 0 || $pw2.length === 0 || $out.length === 0) return false;

      // 공백 즉시 제거
      var aRaw = $pw1.val() || "";
      var bRaw = $pw2.val() || "";
      var a = stripSpaces(aRaw);
      var b = stripSpaces(bRaw);

      if (a !== aRaw) $pw1.val(a);
      if (b !== bRaw) $pw2.val(b);

      // 둘 다 비었으면 메시지 제거
      if (a.length === 0 && b.length === 0) {
        setHelp($out, "", null);
        return false;
      }

      // 새 비번 정책 위반
      if (a.length > 0 && !isPwValid(a)) {
        setHelp($out, "비밀번호는 공백 없이 " + PW_MIN + "~" + PW_MAX + "자로 입력해주세요.", false);
        return false;
      }

      // 확인칸이 비었으면(입력 중 가이드)
      if (b.length === 0) {
        setHelp($out, live ? "비밀번호 확인을 입력해주세요." : "", null);
        return false;
      }

      // 일치 여부
      if (a === b) {
        setHelp($out, "비밀번호가 일치합니다.", true);
        return true;
      } else {
        setHelp($out, "비밀번호가 일치하지 않습니다.", false);
        return false;
      }
    }

    // 실시간 체크: 입력하자마자
    $pw1.on("input", function () { checkMatch(true); });
    $pw2.on("input", function () { checkMatch(true); });

    // submit 최종 방어
    $pwForm.on("submit", function (e) {
      var ok = checkMatch(false);
      if (!ok) {
        e.preventDefault();
        // 포커스 이동
        if ($pw2.val().length === 0) $pw2.focus();
        else $pw1.focus();
        return false;
      }
    });


    /* =========================================================
       2) 회원 탈퇴 폼
       - 기존 2중 확인 유지
       - 비밀번호 입력도 최소정책으로 1차 검증(선택)
       ========================================================= */
    var $wdForm = $("#withdrawForm");
    var $wdPw = $("#withdrawPw");

    if ($wdPw.length) $wdPw.attr("maxlength", PW_MAX);

    // 공백 즉시 제거(선택)
    $wdPw.on("input", function () {
      var raw = $wdPw.val() || "";
      var cleaned = stripSpaces(raw);
      if (cleaned !== raw) $wdPw.val(cleaned);
    });

    $wdForm.on("submit", function (e) {

      // (선택) 비밀번호 기본 검증
      if ($wdPw.length) {
        var v = $wdPw.val() || "";
        if (!isPwValid(v)) {
          e.preventDefault();
          alert("비밀번호는 공백 없이 " + PW_MIN + "~" + PW_MAX + "자로 입력해주세요.");
          $wdPw.focus();
          return false;
        }
      }

      // 2중 확인
      var ok = window.confirm('정말 탈퇴하시겠습니까?\n탈퇴 후에는 복구할 수 없습니다.');
      if (!ok) {
        e.preventDefault();
        return false;
      }

      var ok2 = window.prompt('탈퇴하려면 "탈퇴"를 입력하세요.');
      if (ok2 !== "탈퇴") {
        e.preventDefault();
        alert('문구가 일치하지 않아 탈퇴가 취소되었습니다.');
        return false;
      }
    });

  });

})(window.jQuery);
