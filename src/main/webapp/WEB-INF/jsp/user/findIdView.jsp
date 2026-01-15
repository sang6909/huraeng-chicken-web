<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="login-wrap">
  <div class="login-card">

    <h2 class="login-title">후랭크치킨</h2>
    <p class="login-sub">아이디 찾기</p>

    <c:if test="${not empty errorMsg}">
      <div class="login-error"><c:out value="${errorMsg}"/></div>
    </c:if>

    <c:if test="${not empty okMsg}">
      <div class="login-ok"><c:out value="${okMsg}"/></div>
    </c:if>

    <form method="post" id="findIdForm" action="<c:url value='/user/findId.do'/>" autocomplete="off">
      <div class="form-group">
        <label for="email">가입한 이메일</label>
        <input type="email" id="email" name="email" required />
      </div>

      <button type="submit" class="btn-login">아이디 안내 메일 보내기</button>
    </form>

    <div class="login-links">
      <a href="<c:url value='/user/loginView.do'/>">로그인으로 돌아가기</a>
      <a href="<c:url value='/user/findPwView.do'/>">비밀번호 찾기</a>
    </div>

  </div>
</div>
