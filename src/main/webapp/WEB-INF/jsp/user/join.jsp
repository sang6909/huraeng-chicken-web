<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="join-wrap">
  <h2>회원가입</h2>

  <c:if test="${not empty errorMsg}">
    <div class="error-msg"><c:out value="${errorMsg}"/></div>
  </c:if>

  <form class="join-form" method="post" action="<c:url value='/user/join.do'/>" id="joinForm" autocomplete="off">
    <label for="userId">아이디 *</label>
    <input type="text" id="userId" name="userId" value="<c:out value='${form.userId}'/>" />
    <small id="userIdMsg" class="form-msg"></small>

    <label for="userName">이름 *</label>
    <input type="text" id="userName" name="userName" value="<c:out value='${form.userName}'/>" maxlength="20"/>

    <label for="email">이메일 *</label>
    <input type="email" id="email" name="email" value="<c:out value='${form.email}'/>" />
    <small>가입 후 이메일 인증이 필요합니다.</small>
    <small id="emailMsg" class="form-msg"></small>

    <div id="resendBox" class="resend-box" style="display:none;">
      <button type="button" id="btnResendVerify" class="btn-resend">인증 메일 다시 보내기</button>
      <small class="resend-hint">메일이 안 보이면 스팸함도 확인해주세요.</small>
    </div>

    <label for="phone">연락처 (선택)</label>
    <input type="tel" id="phone" name="phone" inputmode="numeric" pattern="[0-9]*" maxlength="11" autocomplete="tel" placeholder="숫자만 입력하세요 (예: 01012345678)" value="<c:out value='${form.phone}'/>"/>

    <label for="password">비밀번호 *</label>
    <input type="password" id="password" name="password" maxlength="50" required />
    <small id="pwMsg" class="form-msg"></small>
    

    <label for="passwordConfirm">비밀번호 확인 *</label>
    <input type="password" id="passwordConfirm" name="passwordConfirm" maxlength="50" required />
    <small id="pwConfirmMsg" class="form-msg"></small>

    <button type="submit" class="join-btn" id="joinSubmit">가입하기</button>
  </form>
</div>
