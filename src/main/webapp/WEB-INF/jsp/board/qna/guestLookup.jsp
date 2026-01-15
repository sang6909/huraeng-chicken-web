<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<section class="section hr-board">
  <div class="wrap">
    <div class="board-head">
      <div class="kicker">CUSTOMER</div>
      <h2 class="h2">비회원 문의 조회</h2>
      <p class="p">문의번호와 작성 시 비밀번호를 입력해주세요.</p>
    </div>

    <div class="board-card" style="padding:16px;">
		<form class="post-form" method="post" action="<c:url value='/board/qna/checkPw.do'/>" autocomplete="off">
		  <input type="hidden" name="boardCode" value="QNA"/>
		
		  <div class="form-row">
		    <label class="form-label" for="postId">문의번호</label>
		    <input class="form-input" type="number" id="postId" name="postId"
		           placeholder="예) 12" required />
		  </div>
		
		  <div class="form-row">
		    <label class="form-label" for="password">비밀번호</label>
		    <input class="form-input" type="password" id="password" name="password"
		           placeholder="작성 시 입력한 비밀번호" required />
		  </div>
		
		  <div class="post-foot" style="padding:0; margin-top:12px; display:flex; gap:10px; justify-content:flex-end;">
		    <a class="btn btn--ghost" href="<c:url value='/board/qna/list.do'/>">목록</a>
		    <button type="submit" class="btn">조회</button>
		  </div>
		</form>

      <c:if test="${not empty errorMsg}">
        <div class="board-alert" style="margin-top:12px;">
          <div class="board-alert__desc"><c:out value="${errorMsg}"/></div>
        </div>
      </c:if>
    </div>
  </div>
</section>
