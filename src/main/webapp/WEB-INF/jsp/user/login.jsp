<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="safeReturnUrl" value="${not empty param.returnUrl ? param.returnUrl : param.redirect}" />

<c:url var="kakaoLoginUrl" value="/oauth/kakao/login.do">
  <c:if test="${not empty safeReturnUrl}">
    <c:param name="returnUrl" value="${safeReturnUrl}" />
  </c:if>
</c:url>

<c:url var="naverLoginUrl" value="/oauth/naver/login.do">
  <c:if test="${not empty safeReturnUrl}">
    <c:param name="returnUrl" value="${safeReturnUrl}" />
  </c:if>
</c:url>

<div class="hr-authWrap">
  <div class="hr-authCard">

    <div class="hr-authHead">
      <span class="hr-authKicker">HURANG CHICKEN · HOF</span>
      <h2 class="hr-authTitle">로그인</h2>
      <p class="hr-authSub">내 문의 내역과 회원 기능을 이용해 보세요.</p>
    </div>

    <c:if test="${not empty errorMsg}">
      <div class="hr-authAlert hr-authAlert--err">
        <c:out value="${errorMsg}"/>
      </div>
    </c:if>

    <c:if test="${socialLoginEnabled eq true}">
      <div class="hr-socialGroup">
        <c:if test="${kakaoLoginEnabled eq true}">
          <a class="hr-socialBtn hr-socialBtn--kakao" href="${kakaoLoginUrl}">
            <span class="hr-socialBtn__ico" aria-hidden="true">💬</span>
            <span>카카오로 3초 만에 시작하기</span>
          </a>
        </c:if>
        <c:if test="${naverLoginEnabled eq true}">
          <a class="hr-socialBtn hr-socialBtn--naver" href="${naverLoginUrl}">
            <span class="hr-socialBtn__ico" aria-hidden="true">N</span>
            <span>네이버로 시작하기</span>
          </a>
        </c:if>
      </div>
      <div class="hr-authDivider">또는 아이디로 로그인</div>
    </c:if>

    <form id="loginForm" method="post" action="<c:url value='/user/login.do'/>" autocomplete="on">
      <input type="hidden" name="returnUrl" value="<c:out value='${safeReturnUrl}'/>"/>

      <div class="hr-field">
        <label class="hr-field__label" for="userId">아이디</label>
        <input type="text"
               id="userId"
               name="userId"
               class="hr-input"
               value="<c:out value='${userId}'/>"
               placeholder="아이디를 입력하세요"
               autocapitalize="none"
               autocomplete="username"
               required
               maxlength="20"/>
      </div>

      <div class="hr-field">
        <label class="hr-field__label" for="password">비밀번호</label>
        <div class="hr-inputWrap">
          <input type="password"
                 id="password"
                 name="password"
                 class="hr-input hr-input--withToggle"
                 placeholder="비밀번호를 입력하세요"
                 autocomplete="current-password"
                 required
                 maxlength="64"/>
          <button type="button" class="hr-pwToggle js-pwToggle" data-target="#password">보기</button>
        </div>
      </div>

      <button type="submit" class="hr-submitBtn">로그인</button>
    </form>

    <div class="hr-authLinks">
      <a href="<c:url value='/user/joinView.do'/>">회원가입</a>
      <span class="divider">|</span>
      <a href="<c:url value='/user/findIdView.do'/>">아이디 찾기</a>
      <span class="divider">|</span>
      <a href="<c:url value='/user/findPwView.do'/>">비밀번호 찾기</a>
    </div>

  </div>
</div>