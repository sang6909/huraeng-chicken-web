<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="hr-authWrap">
  <div class="hr-authCard">

    <c:choose>
      <%-- 발송 완료 후: 입력창을 숨기고 완료 안내와 이동 버튼만 노출 --%>
      <c:when test="${not empty okMsg}">
        <div class="hr-authHead">
          <div class="hr-resultIcon hr-resultIcon--ok" aria-hidden="true">✓</div>
          <span class="hr-authKicker">메일 발송 안내</span>
          <h2 class="hr-authTitle">이메일을 확인해주세요</h2>
          <p class="hr-authSub"><c:out value="${okMsg}"/></p>
        </div>

        <p class="hr-authHint">
          메일이 안 보이면 스팸함도 확인해주세요.<br/>
          아이디 안내 메일은 이메일 인증을 완료한 계정으로 발송됩니다.
        </p>

        <div class="hr-btnRow" style="margin-top:20px;">
          <a href="<c:url value='/user/loginView.do'/>" class="hr-btnLink hr-btnLink--primary">로그인으로 돌아가기</a>
          <a href="<c:url value='/user/findIdView.do'/>" class="hr-btnLink hr-btnLink--ghost">다른 이메일로 다시 찾기</a>
        </div>
      </c:when>

      <%-- 기본 입력 화면 --%>
      <c:otherwise>
        <div class="hr-authHead">
          <span class="hr-authKicker">ACCOUNT RECOVERY</span>
          <h2 class="hr-authTitle">아이디 찾기</h2>
          <p class="hr-authSub">
            가입 시 인증한 이메일을 입력하시면<br/>
            아이디 일부를 메일로 안내해드립니다.
          </p>
        </div>

        <c:if test="${not empty errorMsg}">
          <div class="hr-authAlert hr-authAlert--err">
            <c:out value="${errorMsg}"/>
          </div>
        </c:if>

        <form method="post" id="findIdForm" action="<c:url value='/user/findId.do'/>" autocomplete="off" novalidate>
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

          <button type="submit" class="hr-submitBtn">아이디 안내 메일 보내기</button>
        </form>

        <div class="hr-authLinks">
          <a href="<c:url value='/user/loginView.do'/>">로그인으로 돌아가기</a>
          <span class="divider">|</span>
          <a href="<c:url value='/user/findPwView.do'/>">비밀번호 찾기</a>
        </div>
      </c:otherwise>
    </c:choose>

  </div>
</div>