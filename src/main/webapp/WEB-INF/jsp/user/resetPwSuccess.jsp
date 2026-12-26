<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="hr-authWrap">
  <div class="hr-authCard">

    <div class="hr-authHead">
      <div class="hr-resultIcon hr-resultIcon--ok" aria-hidden="true">✓</div>
      <span class="hr-authKicker">변경 완료</span>
      <h2 class="hr-authTitle">비밀번호가 변경되었습니다</h2>
      <p class="hr-authSub"><c:out value="${msg}"/></p>
    </div>

    <div class="hr-btnRow">
      <a href="<c:url value='/user/loginView.do'/>" class="hr-btnLink hr-btnLink--primary">로그인 페이지로 이동</a>
    </div>

  </div>
</div>