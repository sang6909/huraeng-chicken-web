<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="hr-authWrap">
  <div class="hr-authCard hr-authCard--wide">

    <div class="hr-authHead">
      <span class="hr-authKicker">HURANG CHICKEN · HOF</span>
      <h2 class="hr-authTitle">회원가입</h2>
      <p class="hr-authSub">간단한 정보 입력 후 <strong>바로 로그인</strong>됩니다.</p>
    </div>

    <c:if test="${not empty errorMsg}">
      <div class="hr-authAlert hr-authAlert--err">
        <c:out value="${errorMsg}"/>
      </div>
    </c:if>

    <c:if test="${socialLoginEnabled eq true}">
      <div class="hr-socialGroup">
        <c:if test="${kakaoLoginEnabled eq true}">
          <a class="hr-socialBtn hr-socialBtn--kakao" href="<c:url value='/oauth/kakao/login.do'/>">
            <span class="hr-socialBtn__ico" aria-hidden="true">💬</span>
            <span>카카오로 3초 만에 가입하기</span>
          </a>
        </c:if>
        <c:if test="${naverLoginEnabled eq true}">
          <a class="hr-socialBtn hr-socialBtn--naver" href="<c:url value='/oauth/naver/login.do'/>">
            <span class="hr-socialBtn__ico" aria-hidden="true">N</span>
            <span>네이버로 간편 가입하기</span>
          </a>
        </c:if>
      </div>
      <div class="hr-authDivider">또는 일반 회원가입</div>
    </c:if>

    <form id="joinForm" method="post" action="<c:url value='/user/join.do'/>" autocomplete="off" novalidate>
      <input type="hidden" name="formToken" value="<c:out value='${formToken}'/>" />

      <%-- 봇 방지 Honeypot --%>
      <div style="position:absolute; left:-9999px; width:1px; height:1px; overflow:hidden;" aria-hidden="true">
        <input type="text" name="hp_email" tabindex="-1" autocomplete="off" />
      </div>

      <div class="hr-field">
        <label class="hr-field__label" for="userId">
          <span>아이디 *</span>
          <span class="hr-field__opt">영문 소문자·숫자 4~20자</span>
        </label>
        <input type="text"
               id="userId"
               name="userId"
               class="hr-input"
               value="<c:out value='${form.userId}'/>"
               placeholder="사용할 아이디 입력"
               maxlength="20"
               autocapitalize="none"
               autocorrect="off"
               spellcheck="false"
               autocomplete="username"
               required />
        <small id="userIdMsg" class="hr-field__msg"></small>
      </div>

      <div class="hr-field">
        <label class="hr-field__label" for="userName">
          <span>이름 (또는 닉네임) *</span>
        </label>
        <input type="text"
               id="userName"
               name="userName"
               class="hr-input"
               value="<c:out value='${form.userName}'/>"
               placeholder="예: 홍길동 또는 만수6동 치킨왕"
               maxlength="20"
               required />
      </div>

      <div class="hr-field">
        <label class="hr-field__label" for="email">
          <span>이메일 *</span>
          <span class="hr-field__opt">계정 찾기 · Q&amp;A 답변 알림용</span>
        </label>
        <input type="email"
               id="email"
               name="email"
               class="hr-input"
               value="<c:out value='${form.email}'/>"
               placeholder="example@naver.com"
               inputmode="email"
               autocapitalize="none"
               autocomplete="email"
               required />
        <small id="emailMsg" class="hr-field__msg"></small>

        <div id="resendBox" class="hr-resendBox" style="display:none;">
          <button type="button" id="btnResendVerify" class="hr-subBtn">인증 메일 다시 보내기</button>
          <small class="hr-resendBox__hint">메일이 안 보이면 스팸함도 확인해주세요.</small>
        </div>
      </div>

      <div class="hr-field">
        <label class="hr-field__label" for="password">
          <span>비밀번호 *</span>
          <span class="hr-field__opt">공백 없이 8자 이상</span>
        </label>
        <div class="hr-inputWrap">
          <input type="password"
                 id="password"
                 name="password"
                 class="hr-input hr-input--withToggle"
                 placeholder="비밀번호 입력"
                 maxlength="50"
                 autocomplete="new-password"
                 required />
          <button type="button" class="hr-pwToggle js-pwToggle" data-target="#password">보기</button>
        </div>
        <small id="pwMsg" class="hr-field__msg"></small>
      </div>

      <div class="hr-field">
        <label class="hr-field__label" for="passwordConfirm">
          <span>비밀번호 확인 *</span>
        </label>
        <div class="hr-inputWrap">
          <input type="password"
                 id="passwordConfirm"
                 name="passwordConfirm"
                 class="hr-input hr-input--withToggle"
                 placeholder="비밀번호를 한 번 더 입력"
                 maxlength="50"
                 autocomplete="new-password"
                 required />
          <button type="button" class="hr-pwToggle js-pwToggle" data-target="#passwordConfirm">보기</button>
        </div>
        <small id="pwConfirmMsg" class="hr-field__msg"></small>
      </div>

      <%-- 원클릭 약관 동의 --%>
      <div class="hr-agreeSection">
        <label class="hr-agreeAll" for="agreeAll">
          <input type="checkbox" id="agreeAll" class="hr-chk" />
          <span class="hr-agreeAll__txt">
            <strong>필수 약관 전체 동의</strong>
            <span>이용약관 및 개인정보 수집·이용에 모두 동의합니다.</span>
          </span>
        </label>

        <div class="hr-agreeList">
          <div class="hr-agreeItem">
            <div class="hr-agreeItem__top">
              <label class="hr-agreeItem__label">
                <input type="checkbox" class="hr-chk js-agreeChk" name="agreeTerms" value="Y"
                       <c:if test="${agreeTerms eq 'Y'}">checked</c:if> />
                <span><em class="hr-reqTag">[필수]</em> 이용약관 동의</span>
              </label>
              <button type="button" class="hr-agreeViewBtn js-agreeToggle"
                      data-target="#agreeTermsBox" aria-expanded="false">보기</button>
            </div>

            <div id="agreeTermsBox" class="hr-agreeBody" hidden>
              <h4>후랭크치킨 이용약관</h4>
              <h5>제1조(목적)</h5>
              <p>본 약관은 후랭크치킨(이하 “회사”)이 제공하는 웹사이트 서비스의 이용 조건과 절차를 규정합니다.</p>
              <h5>제2조(서비스 내용)</h5>
              <p>회사는 메뉴 안내, 공지사항, 휴무달력, 고객 문의(Q&amp;A), 아케이드 미니게임 등의 정보 및 기능을 제공합니다.</p>
              <h5>제3조(회원의 의무)</h5>
              <p>타인의 정보 도용, 욕설·비방·광고성 게시물 등록, 서비스 운영 방해 행위는 제한되며 위반 시 사전 통지 없이 조치될 수 있습니다.</p>
              <h5>제4조(면책)</h5>
              <p>천재지변·시스템 장애 등 불가항력적 사유로 인한 서비스 중단에 대해서는 책임이 면제됩니다.</p>
              <p>시행일: 2026년 1월 11일</p>
            </div>
          </div>

          <div class="hr-agreeItem">
            <div class="hr-agreeItem__top">
              <label class="hr-agreeItem__label">
                <input type="checkbox" class="hr-chk js-agreeChk" name="agreePrivacy" value="Y"
                       <c:if test="${agreePrivacy eq 'Y'}">checked</c:if> />
                <span><em class="hr-reqTag">[필수]</em> 개인정보 수집·이용 동의</span>
              </label>
              <button type="button" class="hr-agreeViewBtn js-agreeToggle"
                      data-target="#agreePrivacyBox" aria-expanded="false">보기</button>
            </div>

            <div id="agreePrivacyBox" class="hr-agreeBody" hidden>
              <h4>개인정보 수집·이용 안내</h4>
              <h5>1. 수집 항목</h5>
              <ul>
                <li>일반 가입: 아이디, 비밀번호, 이름(또는 닉네임), 이메일</li>
                <li>간편 가입(카카오·네이버): 소셜 식별자, 닉네임, 이메일(제공 동의 시)</li>
              </ul>
              <h5>2. 수집·이용 목적</h5>
              <ul>
                <li>회원 식별, 로그인 및 계정 복구(아이디·비밀번호 찾기)</li>
                <li>문의(Q&amp;A) 접수·답변 알림 및 고객 응대</li>
              </ul>
              <h5>3. 보유 및 이용 기간</h5>
              <p>회원 탈퇴 시 지체 없이 파기합니다. (관계 법령에 따라 보존이 필요한 경우 해당 기간 보관)</p>
              <h5>4. 동의 거부 권리</h5>
              <p>필수 항목 동의를 거부할 수 있으나, 거부 시 회원가입이 제한됩니다.</p>
            </div>
          </div>
        </div>
      </div>

      <button type="submit" class="hr-submitBtn" id="joinSubmit">가입 완료하기</button>
    </form>

    <div class="hr-authLinks">
      <a href="<c:url value='/main.do'/>">메인으로</a>
      <span class="divider">|</span>
      <a href="<c:url value='/user/loginView.do'/>">이미 계정이 있으신가요? 로그인</a>
    </div>

  </div>
</div>