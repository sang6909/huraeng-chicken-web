<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="login-wrap">
  <div class="login-card">

    <h2 class="login-title">후랭크치킨</h2>
    <p class="login-sub">비밀번호 찾기</p>
    
    <p class="login-desc">
	  가입 시 사용한 이메일을 입력하시면<br/>
	  비밀번호 재설정 안내 메일을 보내드립니다.
	</p>

    <form method="post" id="findPwForm" action="<c:url value='/user/findPw.do'/>" autocomplete="off">
      <div class="form-group">
        <label for="email">가입한 이메일</label>
        <input type="email"
               id="email"
               name="email"
               placeholder="example@email.com"
               required />
      </div>

      <button type="submit" class="btn-login">
        비밀번호 재설정 메일 보내기
      </button>
    </form>

    <div class="login-links">
      <a href="<c:url value='/user/loginView.do'/>">로그인으로 돌아가기</a>
    </div>

  </div>
</div>
