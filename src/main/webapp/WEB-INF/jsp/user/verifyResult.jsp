<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="hr-authWrap">
  <div class="hr-authCard">

    <c:choose>
      <c:when test="${verified eq 'Y'}">
        <div class="hr-authHead">
          <div class="hr-resultIcon hr-resultIcon--ok" aria-hidden="true">✓</div>
          <span class="hr-authKicker">인증 완료</span>
          <h2 class="hr-authTitle">이메일 인증이 완료되었습니다</h2>
          <p class="hr-authSub">
            이제 Q&amp;A 답변 이메일 알림과<br/>
            아이디 찾기 기능을 모두 이용하실 수 있습니다.
          </p>
        </div>

        <div class="hr-btnRow">
          <c:choose>
            <c:when test="${isLoggedIn eq true}">
              <a href="<c:url value='/mypage/main.do'/>" class="hr-btnLink hr-btnLink--primary">마이페이지로 이동</a>
              <a href="<c:url value='/main.do'/>" class="hr-btnLink hr-btnLink--ghost">메인으로</a>
            </c:when>
            <c:otherwise>
              <a href="<c:url value='/user/loginView.do'/>" class="hr-btnLink hr-btnLink--primary">로그인하기</a>
              <a href="<c:url value='/main.do'/>" class="hr-btnLink hr-btnLink--ghost">메인으로</a>
            </c:otherwise>
          </c:choose>
        </div>
      </c:when>

      <c:otherwise>
        <div class="hr-authHead">
          <div class="hr-resultIcon hr-resultIcon--err" aria-hidden="true">!</div>
          <span class="hr-authKicker">인증 실패</span>
          <h2 class="hr-authTitle">인증 링크가 만료되었거나 유효하지 않습니다</h2>
          <p class="hr-authSub">
            로그인 후 마이페이지에서<br/>
            인증 메일을 다시 보내주세요.
          </p>
        </div>

        <div class="hr-btnRow">
          <c:choose>
            <c:when test="${isLoggedIn eq true}">
              <a href="<c:url value='/mypage/main.do'/>" class="hr-btnLink hr-btnLink--primary">마이페이지에서 재발송</a>
              <a href="<c:url value='/main.do'/>" class="hr-btnLink hr-btnLink--ghost">메인으로</a>
            </c:when>
            <c:otherwise>
              <a href="<c:url value='/user/loginView.do'/>" class="hr-btnLink hr-btnLink--primary">로그인하기</a>
              <a href="<c:url value='/main.do'/>" class="hr-btnLink hr-btnLink--ghost">메인으로</a>
            </c:otherwise>
          </c:choose>
        </div>
      </c:otherwise>
    </c:choose>

  </div>
</div>