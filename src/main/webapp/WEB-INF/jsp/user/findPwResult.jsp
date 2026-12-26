<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="hr-authWrap">
  <div class="hr-authCard">

    <div class="hr-authHead">
      <div class="hr-resultIcon hr-resultIcon--ok" aria-hidden="true">✓</div>
      <span class="hr-authKicker">메일 발송 안내</span>
      <h2 class="hr-authTitle">이메일을 확인해주세요</h2>
      <p class="hr-authSub"><c:out value="${msg}"/></p>
    </div>

    <p class="hr-authHint">
      링크는 30분 동안 유효합니다.<br/>
      메일이 안 보이면 스팸함도 확인해주세요.
    </p>

    <div class="hr-btnRow" style="margin-top:20px;">
      <a href="<c:url value='/user/loginView.do'/>" class="hr-btnLink hr-btnLink--primary">로그인으로 이동</a>
      <a href="<c:url value='/user/findPwView.do'/>" class="hr-btnLink hr-btnLink--ghost">다시 입력하기</a>
    </div>

  </div>
</div>