<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>  

<section class="section" data-anchor="atmosphere">
  <div class="wrap split">
    <div class="thumb">
      <img src="<c:url value="/images/main/shop-inner.png"/>" alt="후랭크치킨 매장 분위기">
    </div>

    <div>
      <div class="kicker">ATMOSPHERE</div>
      <div class="h2">편안한 동네 호프 분위기</div>
      <p class="p">
        아늑한 공간에 바삭한 치킨과 시원한 맥주가 잘 어울리는 후랭크치킨입니다.<br/>
        가족/친구와 가볍게 들러 즐길 수 있는 편안한 분위기를 느껴보세요.
      </p>

      <div class="grid" style="grid-template-columns:1fr 1fr; margin-top:16px;">
        <div class="card"><div class="t">아늑한 테이블</div><div class="d">친근한 공간</div></div>
        <div class="card"><div class="t">치킨 & 맥주</div><div class="d">편하게 즐기는 조합</div></div>
        <div class="card"><div class="t">제철 해산물</div><div class="d">수족관 메뉴도 준비</div></div>
        <div class="card"><div class="t">찾기 쉬운 위치</div><div class="d">인천 남동구 중심</div></div>
      </div>

      <div class="btns">
        <a class="btn primary" href="<c:url value='/board/qna/list.do'/>">문의 남기기</a>
        <a class="btn" href="#location">매장 정보</a>
      </div>
    </div>
  </div>
</section>