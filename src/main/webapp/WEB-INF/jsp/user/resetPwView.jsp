<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="hr-authWrap">
  <div class="hr-authCard reset">

    <div class="hr-authHead">
      <span class="hr-authKicker">RESET PASSWORD</span>
      <h2 class="hr-authTitle">새 비밀번호 설정</h2>
      <p class="hr-authSub">공백 없이 8자 이상으로 입력해주세요.</p>
    </div>

    <c:if test="${not empty errorMsg}">
      <div class="hr-authAlert hr-authAlert--err"><c:out value="${errorMsg}"/></div>
    </c:if>

    <form method="post" id="resetPwForm" action="<c:url value='/user/resetPw.do'/>" autocomplete="off">
      <input type="hidden" name="token" value="<c:out value='${token}'/>"/>
      <div class="hr-authAlert hr-authAlert--err js-inlineErr" style="display:none;"></div>

      <div class="hr-field">
        <label class="hr-field__label" for="password">새 비밀번호</label>
        <div class="hr-inputWrap">
          <input type="password"
                 id="password"
                 name="password"
                 class="hr-input hr-input--withToggle"
                 placeholder="새 비밀번호 입력"
                 maxlength="50"
                 required />
          <button type="button" class="hr-pwToggle js-pwToggle" data-target="#password">보기</button>
        </div>
      </div>

      <div class="hr-field">
        <label class="hr-field__label" for="password2">새 비밀번호 확인</label>
        <div class="hr-inputWrap">
          <input type="password"
                 id="password2"
                 name="password2"
                 class="hr-input hr-input--withToggle"
                 placeholder="한 번 더 입력"
                 maxlength="50"
                 required />
          <button type="button" class="hr-pwToggle js-pwToggle" data-target="#password2">보기</button>
        </div>
      </div>

      <button type="submit" class="hr-submitBtn">비밀번호 변경</button>
    </form>

    <div class="hr-authLinks">
      <a href="<c:url value='/user/loginView.do'/>">로그인으로 돌아가기</a>
    </div>

  </div>
</div>