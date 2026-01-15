<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="isEdit" value="${not empty isEdit and isEdit}" />
<c:set var="actionUrl" value="${empty formAction ? '/board/faq/insert.do' : formAction}" />

<section class="hr-board">
  <div class="wrap">

    <div class="board-head">
      <div class="kicker">FAQ</div>
      <c:choose>
        <c:when test="${isEdit}">
          <h2 class="h2">FAQ 수정</h2>
          <p class="p">FAQ 내용을 수정합니다.</p>
        </c:when>
        <c:otherwise>
          <h2 class="h2">FAQ 등록</h2>
          <p class="p">자주 묻는 질문을 등록합니다.</p>
        </c:otherwise>
      </c:choose>
    </div>

    <div class="board-card" style="padding:18px;">
      <form method="post" action="<c:url value='${actionUrl}'/>" class="post-form">

        <c:if test="${isEdit}">
          <input type="hidden" name="postId" value="${vo.postId}"/>
        </c:if>

        <div class="form-row">
          <label class="form-label" for="title">질문</label>
          <input class="form-input" type="text" id="title" name="title" required maxlength="200"
                 placeholder="예) 영업시간이 어떻게 되나요?"
                 value="<c:out value='${isEdit ? vo.title : ""}'/>" />
        </div>

        <div class="form-row">
          <label class="form-label" for="content">답변</label>
          <textarea class="form-input" id="content" name="content"
                    style="height:220px; padding:12px; line-height:1.6;" required
                    placeholder="답변 내용을 입력해주세요."><c:out value='${isEdit ? vo.content : ""}'/></textarea>
        </div>

        <div class="post-foot">
          <a class="btn btn--ghost" href="<c:url value='/board/faq/list.do'/>">취소</a>
          <c:choose>
            <c:when test="${isEdit}">
              <button class="btn" type="submit">수정 저장</button>
            </c:when>
            <c:otherwise>
              <button class="btn" type="submit">등록</button>
            </c:otherwise>
          </c:choose>
        </div>

      </form>
    </div>

  </div>
</section>
