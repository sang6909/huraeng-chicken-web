<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<section class="hr-board">
  <div class="wrap">

    <div class="board-head">
      <div class="kicker">Q&amp;A</div>
      <h2 class="h2">비밀번호 확인</h2>
      <p class="p">비공개 문의입니다. 작성 시 입력한 비밀번호를 입력해주세요.</p>
    </div>

    <c:if test="${not empty errorMsg}">
      <div class="board-alert board-alert--error">
        <div class="board-alert__title">확인 실패</div>
        <div class="board-alert__desc"><c:out value="${errorMsg}"/></div>
      </div>
    </c:if>

    <div class="board-card" style="padding:18px;">
      <form method="post" action="<c:url value='/board/qna/checkPw.do'/>" class="post-form">
        <input type="hidden" name="postId" value="<c:out value='${postId}'/>"/>
        <c:if test="${not empty next}">
          <input type="hidden" name="next" value="<c:out value='${next}'/>" />
        </c:if>

        <div class="form-row">
          <label class="form-label" for="password">비밀번호</label>
          <input class="form-input" type="password" id="password" name="password" required />
        </div>

        <div class="post-foot" style="padding:0; margin-top:12px;">
          <a class="btn btn--ghost" href="<c:url value='/board/qna/list.do?tab=qna'/>">목록</a>
          <button class="btn" type="submit">확인</button>
        </div>
      </form>
    </div>

  </div>
</section>