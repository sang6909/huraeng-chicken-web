$(function () {
  "use strict";

  var baseCtx = window.ctx || "";
  var idRegex = /^[a-z0-9]{4,20}$/;
  var emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  var pwRegex = /^[\S]{8,50}$/;

  var userIdOk = false;
  var emailOk = false;
  var checkedUserId = "";
  var checkedEmail = "";
  var idTimer = null;
  var emailTimer = null;
  var allowSubmit = false;

  function isEmpty(v) {
    return !v || $.trim(v) === "";
  }

  function setMsg($el, msg, status) {
    if (!$el || !$el.length) return;
    $el.text(msg || "").removeClass("ok bad is-info");
    if (status === true) $el.addClass("ok");
    else if (status === false) $el.addClass("bad");
    else if (status === "info") $el.addClass("is-info");
  }

  // 비밀번호 보기/숨김 토글
  $(document).on("click", ".js-pwToggle", function () {
    var targetSel = $(this).attr("data-target");
    var $input = targetSel ? $(targetSel) : $();
    if (!$input.length) return;
    var isPw = $input.attr("type") === "password";
    $input.attr("type", isPw ? "text" : "password");
    $(this).text(isPw ? "숨김" : "보기");
  });

  // 쿨다운 타이머
  function startCooldown($btn, sec) {
    var remain = parseInt(sec, 10) || 60;
    var originalText = $btn.data("origText") || $btn.text();
    $btn.data("origText", originalText);
    $btn.prop("disabled", true);
    $btn.text("다시 보내기 (" + remain + "초)");

    var oldTimer = $btn.data("cooldownTimer");
    if (oldTimer) clearInterval(oldTimer);

    var timer = setInterval(function () {
      remain--;
      if (remain <= 0) {
        clearInterval(timer);
        $btn.removeData("cooldownTimer");
        $btn.prop("disabled", false).text(originalText);
      } else {
        $btn.text("다시 보내기 (" + remain + "초)");
      }
    }, 1000);
    $btn.data("cooldownTimer", timer);
  }

  // 인증 메일 재발송 (join.jsp 미인증 안내 박스 & joinSuccess.jsp 공용)
  $(document).on("click", "#btnResendVerify", function () {
    var email = $.trim($("#email").val() || "");
    if (isEmpty(email)) return;

    var $btn = $(this).prop("disabled", true);
    var $okBox = $("#resendMsg");
    var $errBox = $("#resendErr");

    if ($okBox.length) $okBox.hide().text("");
    if ($errBox.length) $errBox.hide().text("");

    $.ajax({
      url: baseCtx + "/user/resendVerifyByEmail.do",
      type: "POST",
      dataType: "json",
      data: { email: email }
    })
      .done(function (res) {
        if (res && res.ok) {
          var okText = res.msg || "인증 메일을 다시 발송했습니다. 메일함(스팸함 포함)을 확인해주세요.";
          if ($okBox.length) $okBox.text(okText).show();
          else alert(okText);
          startCooldown($btn, 60);
          return;
        }

        var errText = (res && res.errorMsg) ? res.errorMsg : "요청을 처리할 수 없습니다.";
        if ($errBox.length) $errBox.text(errText).show();
        else alert(errText);

        var sec = (res && res.errorSec) ? parseInt(res.errorSec, 10) : 0;
        if (!sec && errText.indexOf("초") > -1) {
          var match = errText.match(/(\d+)초/);
          if (match) sec = parseInt(match[1], 10);
        }

        if (sec > 0) startCooldown($btn, sec);
        else $btn.prop("disabled", false);
      })
      .fail(function () {
        var failText = "재발송에 실패했습니다. 잠시 후 다시 시도해주세요.";
        if ($errBox.length) $errBox.text(failText).show();
        else alert(failText);
        $btn.prop("disabled", false);
      });
  });

  // 아래는 join.jsp 전용
  var $form = $("#joinForm");
  if (!$form.length) return;

  // 약관 전체 동의 & 개별 동의 & 아코디언 보기
  var $agreeAll = $("#agreeAll");
  var $agreeChks = $(".js-agreeChk");

  function syncAgreeAll() {
    var allChecked = $agreeChks.length > 0 && $agreeChks.filter(":checked").length === $agreeChks.length;
    $agreeAll.prop("checked", allChecked);
  }

  $agreeAll.on("change", function () {
    $agreeChks.prop("checked", this.checked);
  });

  $agreeChks.on("change", syncAgreeAll);
  syncAgreeAll();

  $(document).on("click", ".js-agreeToggle", function () {
    var $btn = $(this);
    var $box = $($btn.attr("data-target"));
    if (!$box.length) return;
    var willOpen = $box.prop("hidden");
    $box.prop("hidden", !willOpen);
    $btn.attr("aria-expanded", willOpen ? "true" : "false").text(willOpen ? "닫기" : "보기");
  });

  // 아이디 중복 체크
  function checkUserId(cb) {
    var raw = $("#userId").val() || "";
    var uid = $.trim(raw).toLowerCase();
    if (uid !== raw) $("#userId").val(uid);

    if (!uid) {
      userIdOk = false;
      checkedUserId = "";
      setMsg($("#userIdMsg"), "아이디를 입력해주세요.", false);
      if (cb) cb(false);
      return;
    }

    if (!idRegex.test(uid)) {
      userIdOk = false;
      checkedUserId = uid;
      setMsg($("#userIdMsg"), "영문 소문자와 숫자 4~20자로 입력해주세요.", false);
      if (cb) cb(false);
      return;
    }

    if (checkedUserId === uid && userIdOk) {
      if (cb) cb(true);
      return;
    }

    setMsg($("#userIdMsg"), "아이디 확인 중...", "info");
    $.getJSON(baseCtx + "/user/checkUserId.do", { userId: uid })
      .done(function (res) {
        if ($.trim($("#userId").val()).toLowerCase() !== uid) return;
        checkedUserId = uid;
        if (res && res.available === true) {
          userIdOk = true;
          setMsg($("#userIdMsg"), res.status === "WITHDRAWN" ? "재가입 가능한 아이디입니다." : "사용 가능한 아이디입니다.", true);
        } else {
          userIdOk = false;
          setMsg($("#userIdMsg"), (res && res.message) ? res.message : "이미 사용 중인 아이디입니다.", false);
        }
        if (cb) cb(userIdOk);
      })
      .fail(function () {
        userIdOk = false;
        checkedUserId = "";
        setMsg($("#userIdMsg"), "중복 확인에 실패했습니다. 잠시 후 다시 시도해주세요.", false);
        if (cb) cb(false);
      });
  }

  // 이메일 중복 체크
  function checkEmail(cb) {
    var email = $.trim($("#email").val() || "").toLowerCase();
    $("#email").val(email);

    if (!email) {
      emailOk = false;
      checkedEmail = "";
      $("#resendBox").hide();
      setMsg($("#emailMsg"), "이메일을 입력해주세요.", false);
      if (cb) cb(false);
      return;
    }

    if (!emailRegex.test(email)) {
      emailOk = false;
      checkedEmail = email;
      $("#resendBox").hide();
      setMsg($("#emailMsg"), "올바른 이메일 형식을 입력해주세요.", false);
      if (cb) cb(false);
      return;
    }

    if (checkedEmail === email && emailOk) {
      if (cb) cb(true);
      return;
    }

    setMsg($("#emailMsg"), "이메일 확인 중...", "info");
    $("#resendBox").hide();

    $.getJSON(baseCtx + "/user/checkEmail.do", { email: email })
      .done(function (res) {
        if ($.trim($("#email").val()).toLowerCase() !== email) return;
        checkedEmail = email;
        if (res && res.available === true) {
          emailOk = true;
          setMsg($("#emailMsg"), "사용 가능한 이메일입니다.", true);
          $("#resendBox").hide();
        } else {
          emailOk = false;
          if (res && res.reason === "UNVERIFIED") {
            setMsg($("#emailMsg"), "이미 가입된 이메일입니다(미인증). 로그인 후 마이페이지에서 인증하거나 아래 버튼으로 재발송하세요.", false);
            $("#resendBox").show();
          } else {
            setMsg($("#emailMsg"), "이미 가입된 이메일입니다. 로그인 또는 아이디/비밀번호 찾기를 이용해주세요.", false);
            $("#resendBox").hide();
          }
        }
        if (cb) cb(emailOk);
      })
      .fail(function () {
        emailOk = false;
        checkedEmail = "";
        $("#resendBox").hide();
        setMsg($("#emailMsg"), "이메일 확인에 실패했습니다. 잠시 후 다시 시도해주세요.", false);
        if (cb) cb(false);
      });
  }

  function validatePw() {
    var $pw = $("#password");
    var raw = $pw.val() || "";
    var clean = raw.replace(/\s/g, "");
    if (clean !== raw) $pw.val(clean);

    if (!clean) {
      setMsg($("#pwMsg"), "비밀번호를 입력해주세요.", false);
      return false;
    }
    if (!pwRegex.test(clean)) {
      setMsg($("#pwMsg"), "공백 없이 8~50자로 입력해주세요.", false);
      return false;
    }
    setMsg($("#pwMsg"), "사용 가능한 비밀번호입니다.", true);
    return true;
  }

  function validatePwConfirm() {
    var pw = $("#password").val() || "";
    var pw2 = ($("#passwordConfirm").val() || "").replace(/\s/g, "");
    $("#passwordConfirm").val(pw2);

    if (!pw2) {
      setMsg($("#pwConfirmMsg"), "비밀번호 확인을 입력해주세요.", false);
      return false;
    }
    if (pw !== pw2) {
      setMsg($("#pwConfirmMsg"), "비밀번호가 일치하지 않습니다.", false);
      return false;
    }
    setMsg($("#pwConfirmMsg"), "비밀번호가 일치합니다.", true);
    return true;
  }

  // 입력 + blur 실시간 체크 (모바일에서도 바로 반응)
  $("#userId").on("input", function () {
    var cleaned = (this.value || "").toLowerCase().replace(/\s/g, "");
    if (this.value !== cleaned) this.value = cleaned;
    userIdOk = false;
    checkedUserId = "";
    clearTimeout(idTimer);
    if (cleaned.length >= 4) {
      idTimer = setTimeout(function () { checkUserId(); }, 350);
    } else if (cleaned.length === 0) {
      setMsg($("#userIdMsg"), "", null);
    }
  }).on("blur", function () {
    clearTimeout(idTimer);
    if (!isEmpty(this.value)) checkUserId();
  });

  $("#email").on("input", function () {
    emailOk = false;
    checkedEmail = "";
    $("#resendBox").hide();
    clearTimeout(emailTimer);
    var v = $.trim(this.value || "");
    if (emailRegex.test(v)) {
      emailTimer = setTimeout(function () { checkEmail(); }, 350);
    } else if (v.length === 0) {
      setMsg($("#emailMsg"), "", null);
    }
  }).on("blur", function () {
    clearTimeout(emailTimer);
    if (!isEmpty(this.value)) checkEmail();
  });

  $("#password").on("input", function () {
    var ok = validatePw();
    if (!isEmpty($("#passwordConfirm").val())) {
      validatePwConfirm();
    }
    return ok;
  });

  $("#passwordConfirm").on("input", validatePwConfirm);

  // 서버 에러로 돌아와 값이 채워진 경우 자동 재검증
  if (!isEmpty($("#userId").val())) checkUserId();
  if (!isEmpty($("#email").val())) checkEmail();

  // 최종 제출 검증 (버튼은 항상 클릭 가능 → 미확인 시 즉시 확인 후 진행)
  $form.on("submit", function (e) {
    if (allowSubmit) return true;

    var userName = $.trim($("#userName").val() || "");
    if (!userName || userName.length > 20) {
      e.preventDefault();
      alert("이름(또는 닉네임)을 1~20자로 입력해주세요.");
      $("#userName").focus();
      return false;
    }

    if (!validatePw()) {
      e.preventDefault();
      $("#password").focus();
      return false;
    }

    if (!validatePwConfirm()) {
      e.preventDefault();
      $("#passwordConfirm").focus();
      return false;
    }

    var allAgreed = $agreeChks.length > 0 && $agreeChks.filter(":checked").length === $agreeChks.length;
    if (!allAgreed) {
      e.preventDefault();
      alert("필수 약관에 모두 동의해주세요.");
      $agreeAll.focus();
      return false;
    }

    var curUid = $.trim($("#userId").val() || "").toLowerCase();
    var curEmail = $.trim($("#email").val() || "").toLowerCase();
    var needIdCheck = !(checkedUserId === curUid && userIdOk);
    var needEmailCheck = !(checkedEmail === curEmail && emailOk);

    if (needIdCheck || needEmailCheck) {
      e.preventDefault();
      checkUserId(function (idValid) {
        if (!idValid) {
          $("#userId").focus();
          return;
        }
        checkEmail(function (emailValid) {
          if (!emailValid) {
            $("#email").focus();
            return;
          }
          allowSubmit = true;
          if (window.HRLoading) window.HRLoading.open("가입 처리 중…");
          $("#joinSubmit").prop("disabled", true);
          $form[0].submit();
        });
      });
      return false;
    }

    return true;
  });
});