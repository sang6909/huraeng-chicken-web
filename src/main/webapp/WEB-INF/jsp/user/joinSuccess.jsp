<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="hr-authWrap">
  <div class="hr-authCard">

    <div class="hr-authHead">
      <div class="hr-resultIcon hr-resultIcon--ok" aria-hidden="true">✓</div>
      <h2 class="hr-authTitle">환영합니다<c:if test="${not empty userName}">, <c:out value="${userName}"/>님</c:if>!</h2>
      <p class="hr-authSub">
        회원가입<c:if test="${autoLoggedIn eq true}">과 로그인</c:if>이 완료되었습니다.
      </p>
    </div>

    <c:choose>
      <c:when test="${mailSent eq true}">
        <div class="hr-authAlert hr-authAlert--ok">
          <span class="hr-emailHighlight"><c:out value="${emailMasked}"/></span> 로<br/>
          인증 메일을 보냈습니다. (스팸함도 확인해주세요)
        </div>
      </c:when>
      <c:otherwise>
        <div class="hr-authAlert hr-authAlert--warn">
          서비스는 바로 이용하실 수 있습니다.<br/>
          다만 인증 메일 발송이 지연되어 아래 버튼으로 다시 보내실 수 있습니다.
        </div>
      </c:otherwise>
    </c:choose>

    <div class="hr-benefitBox">
      <div class="hr-benefitBox__title">이메일 인증을 완료하면 좋은 점</div>
      <ul class="hr-benefitBox__list">
        <li>Q&amp;A 답변이 등록되면 이메일로 바로 알려드려요.</li>
        <li>아이디를 잊어버렸을 때 메일로 안전하게 찾을 수 있어요.</li>
        <li>마이페이지에 <strong>이메일 인증 완료</strong> 배지가 표시돼요.</li>
      </ul>
    </div>

    <input type="hidden" id="email" value="<c:out value='${email}'/>" />

    <div id="resendMsg" class="hr-authAlert hr-authAlert--ok" style="display:${not empty resendMsg ? 'block' : 'none'};">
      <c:out value="${resendMsg}"/>
    </div>
    <div id="resendErr" class="hr-authAlert hr-authAlert--err" style="display:none;"></div>

    <div class="hr-btnRow">
      <c:choose>
        <c:when test="${autoLoggedIn eq true}">
          <a href="<c:url value='/main.do'/>" class="hr-btnLink hr-btnLink--primary">홈으로 이동</a>
          <a href="<c:url value='/mypage/main.do'/>" class="hr-btnLink hr-btnLink--ghost">마이페이지 보기</a>
        </c:when>
        <c:otherwise>
          <a href="<c:url value='/user/loginView.do'/>" class="hr-btnLink hr-btnLink--primary">로그인하기</a>
        </c:otherwise>
      </c:choose>

      <button type="button" id="btnResendVerify" class="hr-subBtn">인증 메일 다시 보내기</button>
    </div>

  </div>
</div>