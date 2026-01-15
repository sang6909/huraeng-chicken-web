$(function(){

  function post(url, data, okMsg){
    return $.ajax({
      url: url,
      type: "POST",
      dataType: "json",
      data: data
    }).done(function(res){
      if(res && res.ok){
        alert(okMsg || "처리 완료");
      }else{
        alert((res && res.msg) ? res.msg : "처리 실패");
      }
    }).fail(function(){
      alert("요청 실패(서버 오류)");
    });
  }

  // 권한 저장
  $(document).on("click", ".jsSaveRole", function(){
    var $tr = $(this).closest("tr");
    var userId = $tr.data("userid");
    var role = $tr.find(".jsRole").val();
    post(ctx + "/admin/user/updateRole.do", { userId: userId, role: role }, "권한이 변경되었습니다.");
  });

  // 상태 저장
  $(document).on("click", ".jsSaveUseYn", function(){
    var $tr = $(this).closest("tr");
    var userId = $tr.data("userid");
    var useYn = $tr.find(".jsUseYn").val();
    post(ctx + "/admin/user/updateUseYn.do", { userId: userId, useYn: useYn }, "상태가 변경되었습니다.");
  });

  // 잠금 해제
  $(document).on("click", ".jsUnlock", function(){
    if(!confirm("로그인 잠금을 해제할까요?")) return;
    var $tr = $(this).closest("tr");
    var userId = $tr.data("userid");
    post(ctx + "/admin/user/unlock.do", { userId: userId }, "잠금이 해제되었습니다.");
  });

});
