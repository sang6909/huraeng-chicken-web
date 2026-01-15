<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="verify-result">
  <div class="verify-result__box">

    <c:choose>
      <c:when test="${verified eq 'Y'}">
        <div class="verify-result__badge verify-result__badge--ok">✅ 인증 완료</div>
        <h2 class="verify-result__title">이메일 인증이 완료되었습니다.</h2>
        <p class="verify-result__desc">이제 로그인할 수 있습니다.</p>

        <div class="verify-result__actions">
          <a href="<c:url value='/user/loginView.do'/>"
             class="verify-result__btn verify-result__btn--primary">로그인</a>
          <a href="<c:url value='/main.do'/>"
             class="verify-result__btn verify-result__btn--ghost">메인으로</a>
        </div>
      </c:when>

      <c:otherwise>
        <div class="verify-result__badge verify-result__badge--err">❌ 인증 실패</div>
        <h2 class="verify-result__title">인증 링크가 만료되었거나 유효하지 않습니다.</h2>
        <p class="verify-result__desc">
          가입 화면에서 인증메일을 다시 보내주세요.<br>
          (메일함/스팸함도 함께 확인)
        </p>

        <div class="verify-result__actions">
          <a href="<c:url value='/user/joinAgree.do'/>"
             class="verify-result__btn verify-result__btn--primary">가입/재발송 화면</a>
          <a href="<c:url value='/user/loginView.do'/>"
             class="verify-result__btn verify-result__btn--ghost">로그인</a>
        </div>
      </c:otherwise>
    </c:choose>

  </div>
</div>
