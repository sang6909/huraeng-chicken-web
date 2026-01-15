<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>  

<section class="section" data-anchor="location">
  <div class="wrap split">
    <div>
      <div class="kicker">LOCATION</div>
      <div class="h2">오시는 길</div>

      <div class="card" style="margin-top:14px;">
        <div class="t">후랭크치킨</div>
        <div class="d">인천 남동구 담방로21번길 55 뉴서울상가 1층</div>
        <div class="d" style="margin-top:8px;">영업시간: 14:00 ~ 24:00</div>
        <div class="d">전화: 032-465-1910</div>
      </div>

		<div class="btns">
		  <a class="btn primary" href="${kakaoSearchUrl}" target="_blank" rel="noreferrer">카카오맵</a>
		  <a class="btn" href="${naverSearchUrl}" target="_blank" rel="noreferrer">네이버지도</a>
		</div>
    </div>

    <div class="thumb">
      <img src="<c:url value="/images/main/shop-outer.png"/>" alt="매장 외관">
    </div>
  </div>
</section>