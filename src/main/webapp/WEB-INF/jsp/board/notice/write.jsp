<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="isEdit" value="${not empty vo and vo.postId ne null}"/>
<c:set var="formAction" value="${isEdit ? '/board/notice/update.do' : '/board/notice/insert.do'}"/>

<section class="section hr-board">
  <div class="wrap">
    <div class="board-head">
      <div class="kicker">BOARD</div>

      <h2 class="h2">
        <c:choose>
          <c:when test="${isEdit}">공지사항 수정</c:when>
          <c:otherwise>공지사항 등록</c:otherwise>
        </c:choose>
      </h2>

      <p class="p">
        <c:choose>
          <c:when test="${isEdit}">공지 내용을 수정합니다.</c:when>
          <c:otherwise>새 공지를 등록합니다.</c:otherwise>
        </c:choose>
      </p>
    </div>

    <div class="board-card" style="padding:18px;">
      <form id="postForm" method="post"
            action="<c:url value='${formAction}'/>"
            class="post-form"
            enctype="multipart/form-data">

        <!-- 수정일 때 postId 전달 -->
        <c:if test="${isEdit}">
          <input type="hidden" name="postId" value="${vo.postId}"/>
        </c:if>

        <!-- 토큰 / honeypot -->
        <input type="hidden" name="formToken" value="${formToken}"/>
        <div style="position:absolute; left:-9999px;">
          <input type="text" name="hp_email" autocomplete="off"/>
        </div>

        <div class="form-row">
          <label class="form-label" for="title">제목</label>
          <input type="text" id="title" name="title" class="form-input"
                 placeholder="제목을 입력하세요"
                 value="<c:out value='${vo.title}'/>"
                 required maxlength="200" />
        </div>

        <div class="form-row">
          <label class="form-label" for="editor">내용</label>

          <!-- Toast UI Editor -->
          <div id="editor"></div>

          <!-- 서버로 보낼 실제 content -->
          <input type="hidden" name="content" id="contentHidden" />

          <!-- 수정 초기값(HTML 깨짐 방지용) -->
          <div id="initialContent" style="display:none;">
            <c:out value="${vo.content}" escapeXml="false"/>
          </div>
        </div>

        <!-- 수정일 때: 기존 첨부파일 + 삭제 체크 -->
		<c:if test="${isEdit and not empty fileList}">
		  <div class="form-row">
		    <label class="form-label" for="files">기존 첨부파일</label>
		
		    <!-- 삭제 대상 hidden input이 붙는 곳 -->
		    <div id="deleteFileIdsWrap"></div>
		
		    <ul class="file-uploader__list" style="margin:0;">
		      <c:forEach var="f" items="${fileList}">
		        <li class="file-uploader__item js-oldfile" data-file-id="${f.fileId}">
		          <div class="file-uploader__left">
		            <span class="file-uploader__name"><c:out value="${f.origFileName}"/></span>
		            <span class="file-uploader__meta"><c:out value="${f.fileSize}"/> bytes</span>
		          </div>
		
		          <!-- X 버튼(삭제 예약/취소 토글) -->
		          <button type="button"
		                  class="file-uploader__remove js-oldfile-toggle"
		                  title="삭제 예약"
		                  aria-label="삭제 예약">×</button>
		        </li>
		      </c:forEach>
		    </ul>
		
		    <div class="form-help">×를 누르면 “삭제 예정” 표시가 됩니다. 저장 시 반영돼요.</div>
		  </div>
		</c:if>

        <div class="form-row">
          <label class="form-label" for="files">첨부파일</label>

          <div class="file-uploader">
            <input type="file"
                   id="files"
                   name="files"
                   class="file-uploader__input"
                   multiple
                   accept=".jpg,.jpeg,.png,.webp,.pdf" />

            <div class="file-uploader__top">
              <label for="files" class="file-uploader__btn">파일 선택</label>
              <div class="file-uploader__hint">jpg/png/webp/pdf · 파일당 5MB 이하 · 개인정보 포함 금지</div>
            </div>

            <ul id="fileListUi" class="file-uploader__list is-dropzone">
              <li class="file-uploader__empty">여기에 파일을 끌어다 놓거나, 위에서 파일을 선택하세요</li>
            </ul>
          </div>
        </div>

        <div class="form-actions">
          <a class="btn btn--ghost" href="<c:url value='/board/notice/list.do'/>">취소</a>

          <button type="submit" class="btn">
            <c:choose>
              <c:when test="${isEdit}">수정</c:when>
              <c:otherwise>등록</c:otherwise>
            </c:choose>
          </button>
        </div>
      </form>
    </div>
  </div>
</section>

<!-- Toast UI Editor (MIT) -->
<link rel="stylesheet" href="https://uicdn.toast.com/editor/latest/toastui-editor.min.css" />
<script src="https://uicdn.toast.com/editor/latest/toastui-editor-all.min.js"></script>

<script>
  const boardType = 'notice';

  const editor = new toastui.Editor({
    el: document.querySelector('#editor'),
    height: '380px',
    initialEditType: 'wysiwyg',
    previewStyle: 'vertical',
    hooks: {
      addImageBlobHook: function (blob, callback) {
        const formData = new FormData();
        formData.append('image', blob);
        formData.append('boardType', boardType);

        fetch('<c:url value="/board/file/uploadImage.do"/>', {
          method: 'POST',
          body: formData
        })
        .then(r => r.json())
        .then(res => {
          if (res && res.ok && res.url) callback(res.url, 'image');
          else alert((res && res.msg) ? res.msg : '이미지 업로드 실패');
        })
        .catch(() => alert('이미지 업로드 실패'));
      }
    }
  });

  // ✅ 수정 화면이면 초기 HTML 주입
  (function(){
    var initEl = document.getElementById('initialContent');
    if (!initEl) return;
    var html = (initEl.innerHTML || '').trim();
    if (html) editor.setHTML(html);
  })();

  // ✅ submit 전에 content 채우기
  document.getElementById('postForm').addEventListener('submit', function(e){
    const html = editor.getHTML().trim();
    if (!html || html === '<p><br></p>' || html === '<p></p>') {
      e.preventDefault();
      alert('내용을 입력해주세요.');
      return;
    }
    document.getElementById('contentHidden').value = html;
  });
</script>
