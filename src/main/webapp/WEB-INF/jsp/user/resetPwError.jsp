<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="login-wrap">
  <div class="login-card">

    <h2 class="login-title">안내</h2>

    <div class="login-error">
      <c:out value="${errorMsg}"/>
    </div>

    <div class="login-links">
      <a href="<c:url value='/user/findPwView.do'/>">비밀번호 찾기 다시 하기</a>
      <span class="divider">|</span>
      <a href="<c:url value='/user/loginView.do'/>">로그인</a>
    </div>

  </div>
</div>
