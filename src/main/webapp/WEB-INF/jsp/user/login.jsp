<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="login-wrap">
  <div class="login-card">

    <h2 class="login-title">후랭크치킨</h2>
    <p class="login-sub">로그인</p>

	<c:if test="${not empty errorMsg}">
	  <div class="login-error">
	    <c:out value="${errorMsg}"/>
	  </div>
	
	  <c:if test="${errorMsg eq '이메일 인증이 완료되지 않았습니다. 인증 후 로그인해주세요.'}">
	    <button type="button"
	            id="btnResendVerify"
	            class="btn-resend">
	      인증 메일 재발송
	    </button>
	  </c:if>
	</c:if>

    <form id="loginForm" method="post" action="<c:url value='/user/login.do'/>" autocomplete="off">
    <input type="hidden" name="returnUrl" value="<c:out value='${param.returnUrl}'/>"/>
      <div class="form-group">
        <label for="userId">아이디</label>
        <input type="text" id="userId" name="userId"
               value="<c:out value='${userId}'/>"
               required maxlength="20"/>
      </div>

      <div class="form-group">
        <label for="password">비밀번호</label>
        <input type="password" id="password" name="password" required maxlength="64"/>
      </div>

      <button type="submit" class="btn-login">로그인</button>
    </form>

    <div class="login-links">
      <a href="<c:url value='/user/joinAgree.do'/>">회원가입</a>
	  <span class="divider">|</span>
	
	  <a href="<c:url value='/user/findIdView.do'/>">아이디 찾기</a>
	  <span class="divider">|</span>
	  <a href="<c:url value='/user/findPwView.do'/>">비밀번호 찾기</a>      
    </div>

  </div>
</div>