<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="hr-authWrap">
  <div class="hr-authCard">

    <div class="hr-authHead">
      <span class="hr-authKicker">ACCOUNT RECOVERY</span>
      <h2 class="hr-authTitle">비밀번호 찾기</h2>
      <p class="hr-authSub">
        가입 시 사용한 이메일을 입력하시면<br/>
        비밀번호 재설정 링크를 보내드립니다.
      </p>
    </div>

    <form method="post" id="findPwForm" action="<c:url value='/user/findPw.do'/>" autocomplete="off" novalidate>
      <div class="hr-authAlert hr-authAlert--err js-inlineErr" style="display:none;"></div>

      <div class="hr-field">
        <label class="hr-field__label" for="email">가입한 이메일</label>
        <input type="email"
               id="email"
               name="email"
               class="hr-input"
               placeholder="example@naver.com"
               inputmode="email"
               required />
      </div>

      <button type="submit" class="hr-submitBtn">비밀번호 재설정 메일 보내기</button>
    </form>

    <div class="hr-authLinks">
      <a href="<c:url value='/user/loginView.do'/>">로그인으로 돌아가기</a>
      <span class="divider">|</span>
      <a href="<c:url value='/user/findIdView.do'/>">아이디 찾기</a>
    </div>

  </div>
</div>