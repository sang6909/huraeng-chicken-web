$(function () {
  function isEmpty(v){ return !v || $.trim(v) === ""; }

  var userIdOk = false;
  var emailOk = false;
  var pwOk = false;
  var pwConfirmOk = false;
	
  var lastUserId = null;
  var lastEmail = null;

  function setMsg($el, msg, ok){
    $el.text(msg || "");
    $el.removeClass("ok bad").addClass(ok ? "ok" : "bad");
  }

  function updateSubmit(){
    $("#joinSubmit").prop("disabled", !(userIdOk && emailOk && pwOk && pwConfirmOk));
  }

  // 초기 상태
  $("#resendBox").hide();
  setMsg($("#userIdMsg"), "", true);
  setMsg($("#emailMsg"), "", true);
  setMsg($("#password"), "", true);
  setMsg($("#passwordConfirm"), "", true);
  updateSubmit();

	// -------------------------
	// 아이디 중복 체크
	// -------------------------
	$("#userId").on("blur", function () {
	  var userId = $.trim($(this).val());
	  var idRegex = /^[a-z0-9]{4,20}$/;
	
	  if (userId.length === 0) {
	    setMsg($("#userIdMsg"), "아이디를 입력해주세요.", false);
	    userIdOk = false;
	    updateSubmit();
	    return;
	  }
	
	  if (!idRegex.test(userId)) {
	    setMsg($("#userIdMsg"), "아이디는 영문 소문자와 숫자만 4~20자로 입력해주세요.", false);
	    userIdOk = false;
	    updateSubmit();
	    return;
	  }
	
	  // 여기까지 왔으면 형식 OK → 중복체크
	  setMsg($("#userIdMsg"), "확인 중...", true);
	
	  $.getJSON(ctx + "/user/checkUserId.do", { userId: userId })
	    .done(function (res) {
	      if (res.available === true) {
	        userIdOk = true;
	        setMsg($("#userIdMsg"), "사용 가능한 아이디입니다.", true);
	      } else {
	        userIdOk = false;
	        setMsg($("#userIdMsg"), "이미 사용 중인 아이디입니다.", false);
	      }
	      updateSubmit();
	    });
	});

	var pwRegex = /^[\S]{8,50}$/;
	
	$("#password").on("input", function () {
	  this.value = this.value.replace(/\s/g, "");
	});
	
	$("#password").on("blur", function () {
	  var pw = $(this).val();
	
	  if (!pw) {
	    pwOk = false;
	    setMsg($("#pwMsg"), "비밀번호를 입력해주세요.", false);
	  } else if (!pwRegex.test(pw)) {
	    pwOk = false;
	    setMsg($("#pwMsg"), "비밀번호는 공백 없이 8~50자로 입력해주세요.", false);
	  } else {
	    pwOk = true;
	    setMsg($("#pwMsg"), "사용 가능한 비밀번호입니다.", true);
	  }
	
	  // 비밀번호가 바뀌면 확인은 무조건 다시 검사
	  pwConfirmOk = false;
	  setMsg($("#pwConfirmMsg"), "", true);
	
	  updateSubmit();
	});

	$("#passwordConfirm").on("input", function () {
	  var pw = $("#password").val();
	  var pw2 = $(this).val();
	
	  if (!pw2) {
	    pwConfirmOk = false;
	    setMsg($("#pwConfirmMsg"), "비밀번호를 다시 입력해주세요.", false);
	  } else if (pw !== pw2) {
	    pwConfirmOk = false;
	    setMsg($("#pwConfirmMsg"), "비밀번호가 일치하지 않습니다.", false);
	  } else {
	    pwConfirmOk = true;
	    setMsg($("#pwConfirmMsg"), "비밀번호가 일치합니다.", true);
	  }
	
	  updateSubmit();
	});

  // -------------------------
  // 이메일 중복/상태 체크 + (미인증) 재전송 버튼
  // -------------------------
  $("#email").on("blur", function () {
    var email = $.trim($(this).val());
    if (isEmpty(email)) {
      emailOk = false;
      $("#resendBox").hide();
      setMsg($("#emailMsg"), "이메일을 입력해주세요.", false);
      updateSubmit();
      return;
    }

    if (email === lastEmail) {
      updateSubmit();
      return;
    }
    lastEmail = email;

    setMsg($("#emailMsg"), "확인 중...", true);
    $("#resendBox").hide();

    $.getJSON(ctx + "/user/checkEmail.do", { email: email })
      .done(function (res) {
        if (res && res.available === true) {
          emailOk = true;
          setMsg($("#emailMsg"), "사용 가능한 이메일입니다.", true);
          $("#resendBox").hide();
        } else {
          // 이메일 UNIQUE라서 둘 다 가입은 막는 게 맞음
          emailOk = false;

          if (res && res.reason === "UNVERIFIED") {
            setMsg($("#emailMsg"), "이미 가입 요청된 이메일입니다(미인증). 인증 메일을 다시 보내세요.", false);
            $("#resendBox").show();
          } else {
            setMsg($("#emailMsg"), "이미 사용 중인 이메일입니다. 아이디/비밀번호 찾기를 이용하세요.", false);
            $("#resendBox").hide();
          }
        }
        updateSubmit();
      })
      .fail(function () {
        emailOk = false;
        $("#resendBox").hide();
        setMsg($("#emailMsg"), "이메일 중복확인에 실패했습니다. 잠시 후 다시 시도해주세요.", false);
        updateSubmit();
      });
  });

	// 재전송 버튼 클릭
	$("#btnResendVerify").on("click", function () {
	  var email = $.trim($("#email").val());
	  if (isEmpty(email)) return;
	
	  var $btn = $(this);
	  $btn.prop("disabled", true);
	
	  $.ajax({
	    url: ctx + "/user/resendVerifyByEmail.do",
	    type: "POST",
	    dataType: "json",
	    data: { email: email }
	  })
	  .done(function (res) {
	    if (res.ok) {
	      alert(res.msg || "인증 메일을 다시 발송했습니다. 이메일을 확인해주세요.");
	      startCooldown($btn, 60); // 성공 시에도 1분 쿨타임
	    } else {
	      if (res.errorMsg && res.errorMsg.indexOf("초 후") > -1) {
	        // 메시지에서 숫자 추출
	        var match = res.errorMsg.match(/(\d+)초/);
	        if (match) {
	          var sec = parseInt(match[1], 10);
	          alert(res.errorMsg);
	          startCooldown($btn, sec);
	          return;
	        }
	      }
	      alert(res.errorMsg || "요청을 처리할 수 없습니다.");
	      $btn.prop("disabled", false);
	    }
	  })
	  .fail(function () {
	    alert("재발송에 실패했습니다. 잠시 후 다시 시도해주세요.");
	    $btn.prop("disabled", false);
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

  // -------------------------
  // 제출 시 최종 검증
  // -------------------------
  $("#joinForm").on("submit", function (e) {
    var pw = $("#password").val();
    var pw2 = $("#passwordConfirm").val();
    if (pw !== pw2) {
      e.preventDefault();
      alert("비밀번호가 일치하지 않습니다.");
      return false;
    }

    if (!(userIdOk && emailOk)) {
      e.preventDefault();
      alert("아이디/이메일 중복 확인을 완료해주세요.");
      return false;
    }
  });
});

$(function () {

  // 1) 키 입력 차단 (숫자 + 필수 제어키만 허용)
  $('#phone').on('keydown', function (e) {
    var key = e.keyCode || e.which;

    // 허용 키:
    // 숫자(0~9), 백스페이스, 탭, 방향키, 삭제
    if (
      (key >= 48 && key <= 57) ||     // 상단 숫자
      (key >= 96 && key <= 105) ||    // 키패드 숫자
      key === 8  ||                   // backspace
      key === 9  ||                   // tab
      key === 37 || key === 39 ||     // left/right
      key === 46                     // delete
    ) {
      return;
    }

    // 그 외 전부 차단
    e.preventDefault();
  });

  // 2) 붙여넣기/모바일 입력 대비 (숫자만 남김)
  $('#phone').on('input', function () {
    this.value = this.value.replace(/[^0-9]/g, '');
  });

});
