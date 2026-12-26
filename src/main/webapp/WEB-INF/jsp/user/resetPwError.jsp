<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="hr-authWrap">
  <div class="hr-authCard">

    <div class="hr-authHead">
      <div class="hr-resultIcon hr-resultIcon--err" aria-hidden="true">!</div>
      <span class="hr-authKicker">링크 만료</span>
      <h2 class="hr-authTitle">재설정할 수 없습니다</h2>
      <p class="hr-authSub"><c:out value="${errorMsg}"/></p>
    </div>

    <div class="hr-btnRow">
      <a href="<c:url value='/user/findPwView.do'/>" class="hr-btnLink hr-btnLink--primary">비밀번호 찾기 다시 하기</a>
      <a href="<c:url value='/user/loginView.do'/>" class="hr-btnLink hr-btnLink--ghost">로그인으로 이동</a>
    </div>

  </div>
</div>