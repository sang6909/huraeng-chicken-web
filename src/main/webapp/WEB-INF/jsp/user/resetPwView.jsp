<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="login-wrap">
  <div class="login-card reset">

    <h2 class="login-title">후랭크치킨</h2>
    <p class="login-sub">비밀번호 재설정</p>

    <c:if test="${not empty errorMsg}">
      <div class="login-error"><c:out value="${errorMsg}"/></div>
    </c:if>

    <form method="post" action="<c:url value='/user/resetPw.do'/>" autocomplete="off">
      <!-- 토큰 원문은 hidden으로 다시 전달 -->
      <input type="hidden" name="token" value="<c:out value='${token}'/>"/>

      <div class="form-group">
        <label for="password">새 비밀번호</label>
        <input type="password" id="password" name="password" required />
      </div>

      <div class="form-group">
        <label for="password2">새 비밀번호 확인</label>
        <input type="password" id="password2" name="password2" required />
      </div>

      <button type="submit" class="btn-login">비밀번호 변경</button>
    </form>

    <div class="login-links">
      <a href="<c:url value='/user/loginView.do'/>">로그인으로 돌아가기</a>
    </div>

  </div>
</div>
