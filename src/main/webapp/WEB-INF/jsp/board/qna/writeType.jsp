<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<section class="hr-board">
  <div class="wrap">

    <div class="board-head">
      <div class="kicker">Q&amp;A</div>
      <h2 class="h2">문의하기</h2>
      <p class="p">회원/비회원 중 선택해서 문의를 남겨주세요.</p>
    </div>

    <div class="board-card" style="padding:18px;">
      <div style="display:flex; gap:10px; flex-wrap:wrap;">
		<c:choose>
		  <c:when test="${not empty sessionScope.loginUser}">
		    <a class="btn" href="<c:url value='/board/qna/write.do?mode=member'/>">문의하기</a>
		  </c:when>
		  <c:otherwise>
			<c:url var="memberLoginUrl" value="/user/loginView.do">
			  <c:param name="returnUrl" value="/board/qna/write.do?mode=member" />
			</c:url>
			<a class="btn btn--ghost" href="${memberLoginUrl}">회원으로 문의하기</a>
		    <a class="btn" href="<c:url value='/board/qna/write.do?mode=guest'/>">비회원으로 문의하기</a>
		  </c:otherwise>
		</c:choose>
      </div>

      <div class="board-alert" style="margin-top:14px;">
        <div class="board-alert__title">안내</div>
        <div class="board-alert__desc">
          회원 문의는 마이페이지에서 내 문의를 확인할 수 있고, 답변 등록 시 이메일 알림을 받을 수 있습니다.<br/>
          비회원 문의는 이메일 알림이 제공되지 않으며, 작성 시 입력한 비밀번호로 조회/수정할 수 있습니다.
        </div>
      </div>
    </div>

  </div>
</section>
