<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%-- 
  write.jsp (insert/edit 공용)
  Controller에서 내려주는 값:
  - mode: "member" | "guest"
  - isEdit: true/false
  - formAction: "/board/qna/insert.do" or "/board/qna/update.do" (없으면 insert로)
  - hidePassword: true/false (edit 시 guest 비번 입력 숨김용)
  - vo: (edit일 때) BoardPostVO
--%>

<c:set var="isEdit" value="${not empty isEdit and isEdit}" />
<c:set var="actionUrl" value="${empty formAction ? '/board/qna/insert.do' : formAction}" />

<section class="hr-board">
  <div class="wrap">

    <div class="board-head">
    <c:if test="${param.rate eq '1'}">
	  <div class="hr-alert" style="margin:12px 0; padding:12px 14px; border:1px solid #eee; border-radius:12px;">
	    요청이 많아 잠시 후 다시 시도해주세요.
	  </div>
	</c:if>
	
	<c:if test="${not empty param.spam}">
	  <div class="hr-alert" style="margin:12px 0; padding:12px 14px; border:1px solid #eee; border-radius:12px;">
	    <c:choose>
	      <c:when test="${param.spam eq 'link'}">링크가 포함된 내용은 제한됩니다. (최대 1개)</c:when>
	      <c:when test="${param.spam eq 'word'}">광고/스팸으로 의심되는 표현이 포함되어 등록이 제한되었습니다.</c:when>
	      <c:when test="${param.spam eq 'len'}">입력 내용이 너무 깁니다. 길이를 줄여 다시 시도해주세요.</c:when>
	      <c:otherwise>등록이 제한되었습니다. 내용을 확인 후 다시 시도해주세요.</c:otherwise>
	    </c:choose>
	  </div>
	</c:if>	
	
      <div class="kicker">Q&amp;A</div>

      <c:choose>
        <c:when test="${isEdit}">
          <h2 class="h2">문의 수정</h2>
          <p class="p">문의 내용은 기본 비공개로 등록됩니다.</p>
        </c:when>
        <c:otherwise>
          <h2 class="h2">문의 작성</h2>
          <p class="p">문의 내용은 기본 비공개로 등록됩니다.</p>
        </c:otherwise>
      </c:choose>
    </div>

    <div class="board-card" style="padding:18px;">
      <form method="post" action="<c:url value='${actionUrl}'/>" class="post-form" id="qnaForm">
        <input type="hidden" name="mode" value="${mode}"/>
        
          <!-- ✅ 1회용 토큰 -->
  		  <input type="hidden" name="formToken" value="${formToken}"/>
        
          <!-- honeypot (봇 전용) -->
		  <div style="position:absolute; left:-9999px;">
		    <input type="text" name="hp_email" autocomplete="off"/>
		  </div>

        <c:if test="${isEdit}">
          <input type="hidden" name="postId" value="${vo.postId}"/>
        </c:if>

        <div class="form-row">
          <label class="form-label" for="title">제목</label>
          <input class="form-input" type="text" id="title" name="title" required maxlength="200"
                 placeholder="예) 영업시간 문의드립니다"
                 value="<c:out value='${isEdit ? vo.title : ""}'/>" />
        </div>

        <c:if test="${mode eq 'guest'}">
          <div class="form-row">
            <label class="form-label" for="writerName">작성자명</label>
            <input class="form-input" type="text" id="writerName" name="writerName" required maxlength="50"
                   placeholder="이름 또는 닉네임"
                   value="<c:out value='${isEdit ? vo.writerName : ""}'/>" />
          </div>

          <%-- edit에서는 비회원 비번 재입력 받지 않음(이미 세션 인증된 상태로 edit 진입) --%>
          <c:if test="${empty hidePassword}">
            <div class="form-row">
              <label class="form-label" for="password">비밀번호</label>
              <input class="form-input" type="password" id="password" name="password" required maxlength="200"
                     placeholder="비회원 문의 조회용 비밀번호" />
            </div>
          </c:if>
        </c:if>

		<input type="hidden" name="secretYn" value="Y"/>

        <div class="form-row">
          <label class="form-label" for="content">내용</label>
          <textarea class="form-input" id="content" name="content"
                    style="height:220px; padding:12px; line-height:1.6;" required
                    placeholder="문의 내용을 입력해주세요."><c:out value='${isEdit ? vo.content : ""}'/></textarea>
        </div>

        <div class="post-foot">
          <c:choose>
            <c:when test="${isEdit}">
              <a class="btn btn--ghost" href="<c:url value='/board/qna/detail.do'><c:param name='postId' value='${vo.postId}'/></c:url>">취소</a>
              <button class="btn" type="submit">수정 저장</button>
            </c:when>
            <c:otherwise>
              <a class="btn btn--ghost" href="<c:url value='/board/qna/list.do?tab=qna'/>">취소</a>
              <button class="btn" type="submit">등록</button>
            </c:otherwise>
          </c:choose>
        </div>
      </form>
    </div>

  </div>
</section>

