<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="join-complete">
  <div class="join-complete__box">

    <h2 class="join-complete__title">가입 완료</h2>

    <p class="join-complete__desc">
      <strong class="join-complete__email">
        <c:out value="${emailMasked}"/>
      </strong>
      로 인증 메일을 보냈습니다.<br>
      메일함(스팸함 포함)을 확인하고 링크를 클릭해 주세요.
    </p>

    <!-- 공용 JS용 -->
    <input type="hidden" id="email" value="<c:out value='${email}'/>"/>

    <!-- 결과 메시지 -->
    <div id="resendMsg" class="join-complete__msg join-complete__msg--ok"></div>
    <div id="resendErr" class="join-complete__msg join-complete__msg--err"></div>

    <div class="join-complete__actions">
      <button type="button"
              id="btnResendVerify"
              class="join-complete__btn join-complete__btn--resend">
        인증 메일 재발송
      </button>

      <a href="<c:url value='/user/loginView.do'/>"
         class="join-complete__btn join-complete__btn--login">
        로그인으로 이동
      </a>
    </div>

  </div>
</div>
