$(document).on("click", "#btnResendVerify", function () {
  var $btn = $(this).prop("disabled", true);

  $.ajax({
    url: ctx + "/user/resendVerifyPending.do",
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
    $btn.prop("disabled", false) 
  });
});

	function startCooldown($btn, sec) {
	  var remain = sec;
	
	  $btn.prop("disabled", true);
	  var originalText = $btn.text();
	
	  $btn.text("다시 보내기 (" + remain + "초)");
	
	  var timer = setInterval(function () {
	    remain--;
	
	    if (remain <= 0) {
	      clearInterval(timer);
	      $btn.prop("disabled", false);
	      $btn.text(originalText);
	    } else {
	      $btn.text("다시 보내기 (" + remain + "초)");
	    }
	  }, 1000);
	}	
	
$(function () {

  var $wrap = $(".login-card.reset");
  if ($wrap.length === 0) return; // 다른 페이지 영향 없음

  var $form = $wrap.find("form[action$='resetPw.do']");
  var $pw1  = $wrap.find("#password");
  var $pw2  = $wrap.find("#password2");

  var $msg = $wrap.find(".login-error.js");
  if ($msg.length === 0) {
    $msg = $("<div class='login-error js' style='display:none'></div>");
    $pw2.closest(".form-group").after($msg);
  }

  function showError(text) {
    $msg.text(text).show();
  }

  function clearError() {
    $msg.hide().text("");
  }

  function validate() {
    var v1 = $.trim($pw1.val());
    var v2 = $.trim($pw2.val());

    if (v1.length < 8 || v1.length > 50) {
      showError("비밀번호는 8자 이상 50자 이하로 입력해주세요.");
      return false;
    }

    if (v1 !== v2) {
      showError("비밀번호가 일치하지 않습니다.");
      return false;
    }

    clearError();
    return true;
  }

  $pw1.on("keyup blur", validate);
  $pw2.on("keyup blur", validate);

  $form.on("submit", function (e) {
    if (!validate()) {
      e.preventDefault();
      $pw1.focus();
    }
  });

});
$(function () {
  var $wrap = $(".login-card"); // 공통 카드
  var $form = $("form[action$='findId.do']");
  if ($form.length === 0) return; // 아이디찾기 페이지 아니면 종료

  var $email = $("#email");
  var $msg = $wrap.find(".login-error.js");
  if ($msg.length === 0) {
    $msg = $("<div class='login-error js' style='display:none'></div>");
    $email.closest(".form-group").after($msg);
  }

  function showError(t){ $msg.text(t).show(); }
  function clearError(){ $msg.hide().text(""); }

  function validEmail(v){
    // 너무 빡세게 말고 기본만
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v);
  }

  $form.on("submit", function(e){
    var v = $.trim($email.val());
    if (!validEmail(v)) {
      e.preventDefault();
      showError("이메일 형식을 확인해주세요.");
      $email.focus();
      return;
    }
    clearError();
  });
});
