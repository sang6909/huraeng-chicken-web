<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="login-wrap">
  <div class="login-card">

    <h2 class="login-title">안내</h2>

    <p class="login-info">
      ${msg}
    </p>

    <div class="login-links">
      <a href="<c:url value='/user/loginView.do'/>">로그인 페이지로 이동</a>
    </div>

  </div>
</div>
