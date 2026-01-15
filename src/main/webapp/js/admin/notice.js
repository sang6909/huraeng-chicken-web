(function($){
  $(function(){

    // =========================
    // list/edit 공통: 삭제(.js-del) - list.jsp에서 주로 사용
    // =========================
    $(document).on("click", ".js-del", function(){
      var id  = $(this).data("id");
      var msg = $(this).data("msg") || "";
      if(!id) return;

      if(!confirm("삭제할까요?  (복구 불가)\n\n" + msg)) return;

      $("#delId").val(id);
      $("#delForm").submit();
    });

    // =========================
    // write.jsp 전용: 배너 폼 (#bannerForm) 있을 때만
    // =========================
    var $form = $("#bannerForm");
    if($form.length){

      var $linkUrl    = $form.find("input[name='linkUrl']");
      var $linkTarget = $("#linkTarget");
      var $startAt    = $("#startAt");
      var $endAt      = $("#endAt");

      function trim(v){ return $.trim(v || ""); }

      // (1) URL 빈값 허용 + 스킴 없으면 https:// 자동 추가
      function normalizeUrl(){
        if(!$linkUrl.length) return "";
        var url = trim($linkUrl.val());

        if(!url){
          $linkUrl.val("");
          return "";
        }
        if(!/^(https?:)?\/\//i.test(url)){
          url = "https://" + url;
        }
        $linkUrl.val(url);
        return url;
      }

      // (2) 링크 없으면 target SELF
      function normalizeLinkTarget(){
        if(!$linkTarget.length) return;
        var url = normalizeUrl();
        if(!url){
          $linkTarget.val("SELF");
        }
      }

      // 입력 중에는 링크가 비면 target SELF
      if($linkUrl.length){
        $linkUrl.on("input", function(){
          if(!$linkTarget.length) return;
          if(!trim($linkUrl.val())){
            $linkTarget.val("SELF");
          }
        });

        // 포커스 아웃 시 URL 보정 + target 보정
        $linkUrl.on("blur", normalizeLinkTarget);
      }

      // (3) 기간 유효성 체크 + submit 직전 URL 보정
      $form.on("submit", function(e){
        normalizeLinkTarget();

        var s = $startAt.length ? trim($startAt.val()) : "";
        var t = $endAt.length   ? trim($endAt.val())   : "";

        if(s && t && s > t){
          alert("기간이 올바르지 않습니다.\n시작일이 종료일보다 늦을 수 없어요.");
          if($endAt.length) $endAt.focus();
          e.preventDefault();
          return false;
        }
      });

      // (4) date 입력: 타이핑 막고 클릭 시 picker 열기(지원 브라우저)
      function bindDatePicker($el){
        if(!$el || !$el.length) return;

        $el.on("keydown", function(e){ e.preventDefault(); });

        $el.on("click", function(){
          if(typeof this.showPicker === "function"){
            this.showPicker();
          }
        });
      }

      bindDatePicker($startAt);
      bindDatePicker($endAt);

      // =========================
      // write.jsp "삭제" 버튼 (#btnDelete) - edit 화면에서만 존재
      // (기존 인라인 스크립트 C 대체)
      // =========================
      $(document).on("click", "#btnDelete", function(){
        if(confirm("삭제할까요? (복구 불가)")){
          $("#deleteForm").submit();
        }
      });
    }

  });
})(jQuery);
