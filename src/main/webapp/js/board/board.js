// board.js (jQuery)
// - New file uploader: drag&drop + list + remove
// - Limits: per-file size + max count + total size
// - Old attachments: X toggle -> deleteFileIds hidden inputs
(function ($) {
  var MAX = 5 * 1024 * 1024;       // 파일당 5MB
  var MAX_COUNT = 5;               // ✅ 최대 파일 개수
  var MAX_TOTAL = 15 * 1024 * 1024; // ✅ 총합 용량(예: 15MB)
  var allowExt = ['jpg', 'jpeg', 'png', 'webp', 'pdf'];

  function bytes(n) {
    n = Number(n) || 0;
    if (n < 1024) return n + ' B';
    if (n < 1024 * 1024) return (n / 1024).toFixed(1) + ' KB';
    return (n / (1024 * 1024)).toFixed(1) + ' MB';
  }

  function extOf(name) {
    if (!name) return '';
    var i = name.lastIndexOf('.');
    return i >= 0 ? name.substring(i + 1).toLowerCase() : '';
  }

  function escapeHtml(str) {
    return String(str || '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function makeDataTransfer() {
    try { return new DataTransfer(); }
    catch (e) { return null; }
  }

  function totalSize(files) {
    var sum = 0;
    for (var i = 0; i < files.length; i++) sum += (files[i].size || 0);
    return sum;
  }

  // ✅ 공통 검증(확장자/개별용량/개수/총합)
  function validateFiles(files) {
    // 개수 제한
    if (files.length > MAX_COUNT) {
      alert('첨부파일은 최대 ' + MAX_COUNT + '개까지 가능합니다.');
      return false;
    }

    // 확장자/개별용량
    for (var i = 0; i < files.length; i++) {
      var f = files[i];
      var ext = extOf(f.name);
      if ($.inArray(ext, allowExt) === -1) {
        alert('업로드 불가 확장자입니다: ' + f.name);
        return false;
      }
      if (f.size > MAX) {
        alert('파일당 ' + bytes(MAX) + ' 이하만 업로드 가능합니다: ' + f.name);
        return false;
      }
    }

    // 총합 용량
    var sum = totalSize(files);
    if (sum > MAX_TOTAL) {
      alert('첨부파일 총합은 ' + bytes(MAX_TOTAL) + ' 이하만 가능합니다. (현재: ' + bytes(sum) + ')');
      return false;
    }

    return true;
  }

  function renderList($list, files) {
    if (!files || !files.length) {
      $list.html('<li class="file-uploader__empty">여기에 파일을 끌어다 놓거나, 위에서 파일을 선택하세요</li>');
      return;
    }

    var html = '';
    for (var i = 0; i < files.length; i++) {
      var f = files[i];
      html += ''
        + '<li class="file-uploader__item" data-idx="' + i + '">'
        +   '<div class="file-uploader__left">'
        +     '<span class="file-uploader__name">' + escapeHtml(f.name) + '</span>'
        +     '<span class="file-uploader__meta">' + bytes(f.size) + '</span>'
        +   '</div>'
        +   '<button type="button" class="file-uploader__remove" title="삭제" aria-label="삭제">×</button>'
        + '</li>';
    }
    $list.html(html);
  }

  function setFilesToInput($input, $list, filesArr) {
    if (!filesArr) filesArr = [];

    if (!filesArr.length) {
      $input.val('');
      renderList($list, []);
      return;
    }

    // ✅ 최종 검증(개수/총합 포함)
    if (!validateFiles(filesArr)) {
      return;
    }

    var dt = makeDataTransfer();
    if (!dt) {
      alert('현재 브라우저에서는 파일 목록 편집(삭제)이 제한될 수 있습니다. 크롬/엣지를 권장합니다.');
      renderList($list, filesArr);
      return;
    }

    for (var i = 0; i < filesArr.length; i++) dt.items.add(filesArr[i]);
    $input[0].files = dt.files;
    renderList($list, Array.prototype.slice.call($input[0].files));
  }

  // ✅ 중복 제거 (이름+사이즈 기준)
  function uniqFiles(filesArr) {
    var seen = {};
    var out = [];
    for (var i = 0; i < filesArr.length; i++) {
      var key = filesArr[i].name + '|' + filesArr[i].size;
      if (seen[key]) continue;
      seen[key] = true;
      out.push(filesArr[i]);
    }
    return out;
  }

  // ✅ 기존 첨부파일 X 토글(삭제예약/취소)
  function ensureDeleteWrap($form) {
    var $wrap = $('#deleteFileIdsWrap');
    if (!$wrap.length) {
      $wrap = $('<div id="deleteFileIdsWrap"></div>').prependTo($form);
    }
    return $wrap;
  }

  $(function () {
    var $fileInput = $('#files');
    var $fileList  = $('#fileListUi');
    var $form      = $('#postForm');

    // ---------- 새 파일 업로더 ----------
    if ($fileInput.length && $fileList.length) {
      renderList($fileList, ($fileInput[0].files ? Array.prototype.slice.call($fileInput[0].files) : []));

      // 파일 선택 변경
      $fileInput.on('change', function () {
        var files = this.files ? Array.prototype.slice.call(this.files) : [];
        if (!files.length) {
          renderList($fileList, []);
          return;
        }

        // ✅ 선택만으로도 개수/총합 제한 적용
        if (!validateFiles(files)) {
          $(this).val('');
          renderList($fileList, []);
          return;
        }

        renderList($fileList, files);
      });

      // 드래그&드롭
      $fileList.on('dragenter dragover', function (e) {
        e.preventDefault(); e.stopPropagation();
        $fileList.addClass('is-over');
      });
      $fileList.on('dragleave', function (e) {
        e.preventDefault(); e.stopPropagation();
        $fileList.removeClass('is-over');
      });
      $fileList.on('drop', function (e) {
        e.preventDefault(); e.stopPropagation();
        $fileList.removeClass('is-over');

        var dt = e.originalEvent.dataTransfer;
        if (!dt || !dt.files || !dt.files.length) return;

        var dropped = Array.prototype.slice.call(dt.files);

        // 현재 + dropped 합치기
        var current = $fileInput[0].files ? Array.prototype.slice.call($fileInput[0].files) : [];
        var merged = uniqFiles(current.concat(dropped));

        // ✅ 개수 초과면 자르기(UX 좋게: 앞에서부터 유지)
        if (merged.length > MAX_COUNT) {
          alert('첨부파일은 최대 ' + MAX_COUNT + '개까지 가능합니다.');
          merged = merged.slice(0, MAX_COUNT);
        }

        // ✅ 검증 후 세팅
        if (!validateFiles(merged)) return;
        setFilesToInput($fileInput, $fileList, merged);
      });

      // 개별 삭제(X)
      $fileList.on('click', '.file-uploader__remove', function () {
        var idx = parseInt($(this).closest('.file-uploader__item').attr('data-idx'), 10);
        var current = $fileInput[0].files ? Array.prototype.slice.call($fileInput[0].files) : [];
        if (isNaN(idx) || idx < 0 || idx >= current.length) return;

        current.splice(idx, 1);
        setFilesToInput($fileInput, $fileList, current);
      });
    }

    // ---------- 기존 첨부파일 삭제예약(X 토글) ----------
    // write.jsp에서 li에: class="file-uploader__item js-oldfile" data-file-id="..."
    // 버튼에: class="file-uploader__remove js-oldfile-toggle"
    $(document).on('click', '.js-oldfile-toggle', function () {
      var $item = $(this).closest('.js-oldfile');
      var fileId = $item.data('file-id');
      if (!fileId) return;

      var $wrap = ensureDeleteWrap($form);
      var hidId = 'delFileId_' + fileId;
      var $hid = $('#' + hidId);

      if ($hid.length) {
        // 취소
        $hid.remove();
        $item.removeClass('is-delete');
        $(this).attr('title', '삭제 예약').attr('aria-label', '삭제 예약');
      } else {
        // 삭제 예약
        $('<input/>', { type:'hidden', id: hidId, name:'deleteFileIds', value: fileId }).appendTo($wrap);
        $item.addClass('is-delete');
        $(this).attr('title', '삭제 취소').attr('aria-label', '삭제 취소');
      }
    });
  });

  //QNA게시판 시작
  $(".js-faq").on("click", function () {
    $(this).find(".file-uploader__hint").slideToggle(120);
  });
  $("#openYn").on("change", function(){
    $("#secretYn").val(this.checked ? "N" : "Y");
  });

  //FQA게시판 시작
  $(document).on("click", ".js-faqToggle", function(){
    var $btn = $(this);
    var $item = $btn.closest(".faq-item");
    var $ans  = $item.find(".faq-a").first();

    var isOpen = $item.hasClass("is-open");

    // 다른 열려있는 것 닫기
    $item.siblings(".faq-item.is-open").each(function(){
      var $it = $(this);
      $it.removeClass("is-open");
      $it.find(".js-faqToggle").attr("aria-expanded", "false");
      $it.find(".faq-a").stop(true, true).slideUp(180);
    });

    if(isOpen){
      $item.removeClass("is-open");
      $btn.attr("aria-expanded", "false");
      $ans.stop(true, true).slideUp(180);
    }else{
      $item.addClass("is-open");
      $btn.attr("aria-expanded", "true");
      $ans.stop(true, true).slideDown(180);
    }
  });
})(jQuery);
