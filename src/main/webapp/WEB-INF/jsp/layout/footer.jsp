<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<footer class="hr-footer">
  <button type="button" class="hr-footer__toggle" aria-expanded="false">
    사업자정보 / 약관 보기
  </button>

  <!-- 항상 보이는 최소 정보 -->
  <div class="hr-footer__mini">
    <strong>후랭크치킨</strong>
    <span>&nbsp;인천 남동구 담방로21번길 55&nbsp;</span>
    <span>032-465-1910</span>
  </div>

  <!-- 슬라이드업 패널 -->
  <div class="hr-footer__panel" aria-hidden="true">
    <div class="hr-footer__inner">
      <div class="hr-footer__cols">
        <div class="hr-footer__col">
          <div class="hr-footer__title">사업자정보</div>
          <div class="hr-footer__text">
            상호명: 후랭크치킨<br/>
            대표자: 문○희<br/>
            사업자등록번호: 131-06-85396<br/>
            주소: 인천 남동구 담방로21번길 55 뉴서울상가 1층 후랭크치킨<br/>
            전화번호: <a href="tel:032-465-1910">032-465-1910</a><br/>
            홈페이지 문의: <a href="mailto:huraengk.shop@gmail.com">huraengk.shop@gmail.com</a>
          </div>
        </div>

        <div class="hr-footer__col">
          <div class="hr-footer__title">정책</div>
          <div class="hr-footer__links">
			<a href="<c:url value='/policy/terms.do'/>">이용약관</a>
			<a href="<c:url value='/policy/privacy.do'/>">개인정보처리방침</a>
          </div>
        </div>
      </div>

      <div class="hr-footer__copy">© 2025 Huraengk. All rights reserved.</div>
    </div>
  </div>
</footer>
