<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="login-wrap">
  <div class="login-card">

    <h2 class="login-title">완료</h2>

    <div class="login-info">
      <c:out value="${msg}"/>
    </div>

    <div class="login-links">
      <a href="<c:url value='/user/loginView.do'/>">로그인 페이지로 이동</a>
    </div>

  </div>
</div>
