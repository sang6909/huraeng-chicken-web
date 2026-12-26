<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<div class="hr-gameWrap"
     data-logged-in="${isLogin ? 'Y' : 'N'}"
     data-start-url="<c:url value='/event/game/start.do'/>"
     data-score-url="<c:url value='/event/game/score.do'/>">

  <c:if test="${scoreSaved eq true}">
    <div class="hr-savedToast" id="hrScoreSavedToast" role="status" aria-live="polite">
      🎉 방금 플레이한 점수가 내 회원 기록으로 자동 승계되었습니다!
    </div>
  </c:if>

  <!-- 메인 튀김기 게임 스테이지 (모바일 390px 한 화면 최적화) -->
  <section id="gameStageCard" class="hr-gameStageCard" aria-label="황금 튀김 타이머 게임">
    <div id="gameViewport" class="hr-stageViewport">

      <!-- 보글보글 튀김기 캔버스 -->
      <canvas id="fryCanvas" class="hr-fryCanvas"></canvas>

      <!-- 상단 1줄 반투명 HUD -->
      <div class="hr-hudBar">
        <div class="hr-hudItem">
          <span class="hr-hudLabel">ST</span>
          <strong id="gameStage" class="hr-hudVal">1</strong>
        </div>
        <div class="hr-hudItem">
          <span class="hr-hudLabel">점수</span>
          <strong id="gameScore" class="hr-hudVal">0</strong>
        </div>
        <div class="hr-hudItem hr-hudItem--time" id="hudTimeBox">
          <span class="hr-hudLabel">시간</span>
          <strong id="gameTime" class="hr-hudVal">15.0s</strong>
        </div>
        <div class="hr-hudItem">
          <span class="hr-hudLabel">기회</span>
          <strong id="gameLives" class="hr-hudVal hr-hudLives">🍗🍗🍗</strong>
        </div>
      </div>

      <!-- 우상단 배수 배지 -->
      <div id="gameMultBadge" class="hr-multBadge">x1.0</div>

      <!-- 중앙 상단 랜덤 버프 배너 -->
      <div id="gameBuffBanner" class="hr-buffBanner" aria-live="polite"></div>

      <!-- 스테이지 클리어 빠른 카운트다운 -->
      <div id="stageClearOverlay" class="hr-clearOverlay is-hidden" aria-live="assertive">
        <div id="clearMainText" class="hr-clearMain">CLEAR!</div>
        <div id="clearNextText" class="hr-clearNext"></div>
      </div>

      <!-- 시작 오버레이 -->
      <div id="gameStartOverlay" class="hr-stageOverlay">
        <div class="hr-overlayCard">
          <span class="hr-overlayBadge">🍗 HURANG ARCADE</span>
          <h1 class="hr-overlayTitle">황금 튀김 타이머</h1>
          <p class="hr-overlaySub">
            보글보글 끓는 기름 속 닭다리가<br/>
            <strong>초록(GOOD)·황금(PERFECT)</strong>에 올 때 터치!
          </p>

          <details class="hr-helpToggle">
            <summary>게임 방법 · 랜덤 버프 보기</summary>
            <ul class="hr-howToBox">
              <li>🎯 목표 횟수를 채우면 <strong>STAGE CLEAR</strong> + 남은 시간 보너스</li>
              <li>🦀 제철 해산물 <strong>x2.0</strong> · ✨ 황금 조각 <strong>x1.5</strong> · 🔥 매운 가속 <strong>x1.3</strong></li>
              <li>⚠️ 제한시간 초과 또는 3번 실수 시 종료 (자동으로 순위에 등록됩니다)</li>
            </ul>
          </details>

          <button type="button" id="btnGameStart" class="hr-startCta">🔥 튀김기 가동하기</button>
        </div>
      </div>

      <!-- 게임 종료 결과 모달 -->
      <div id="gameOverOverlay" class="hr-stageOverlay is-hidden">
        <div class="hr-overlayCard hr-overlayCard--over">
          <span id="overReasonBadge" class="hr-overlayBadge">🏁 게임 종료</span>
          <div id="overScore" class="hr-overlayScore">0점</div>
          <p id="overMeta" class="hr-overlayMeta">STAGE 1 · 최대 콤보 0</p>
          <p id="overRankInfo" class="hr-overlayRank"></p>

          <!-- 비회원 안내: 랜덤 닉네임 자동 등록 완료 + 선택적 로그인 유도 -->
          <div id="guestSaveBox" class="hr-guestSaveBox ${isLogin ? 'is-hidden' : ''}">
            <p id="guestAutoMsg" class="hr-guestAutoMsg"></p>
            <p class="hr-guestNotice">내 이름으로 남기고 최고 기록 유지하려면</p>

            <c:if test="${kakaoLoginEnabled eq true}">
              <a class="hr-socialCta hr-socialCta--kakao"
                 href="<c:url value='/oauth/kakao/login.do'><c:param name='returnUrl' value='/event/game.do'/></c:url>">
                💬 카카오로 내 이름 남기기 (3초)
              </a>
            </c:if>

            <c:if test="${naverLoginEnabled eq true}">
              <a class="hr-socialCta hr-socialCta--naver"
                 href="<c:url value='/oauth/naver/login.do'><c:param name='returnUrl' value='/event/game.do'/></c:url>">
                <span class="hr-socialCta__n">N</span> 네이버로 내 이름 남기기
              </a>
            </c:if>

            <div class="hr-guestSubLinks">
              <a href="<c:url value='/user/joinView.do'/>">일반 회원가입</a>
              <span>|</span>
              <a href="<c:url value='/user/loginView.do'><c:param name='returnUrl' value='/event/game.do'/></c:url>">로그인</a>
            </div>
          </div>

          <!-- 회원 안내 -->
          <div id="memberSaveBox" class="hr-memberSaveBox ${isLogin ? '' : 'is-hidden'}">
            <p id="memberSaveMsg" class="hr-memberSaveMsg"></p>
          </div>

          <button type="button" id="btnGameRetry" class="hr-retrySubBtn">🔄 다시 도전하기</button>
        </div>
      </div>
    </div>

    <!-- 엄지 전용 하단 보조 버튼 -->
    <div class="hr-actionRow">
      <button type="button" id="btnGameHit" class="hr-hitBtn" disabled>
        🍗 튀김 건지기! (화면 터치 / SPACE)
      </button>
    </div>
  </section>

  <!-- 통합 명예의 전당 TOP 20 -->
  <section id="rankCard" class="hr-rankCard">
    <div class="hr-rankCard__head">
      <div>
        <h2>🏆 명예의 전당 TOP 20</h2>
        <span class="hr-rankCard__sub">실시간 랭킹 · 회원은 마이페이지에서 내 순위 확인</span>
      </div>
      <div id="myBestPill" class="hr-myBestPill ${empty myScore ? 'is-hidden' : ''}">
        내 최고 <strong id="myBestScoreVal"><fmt:formatNumber value="${myScore.score}" pattern="#,###"/></strong>점
        <span id="myBestRankVal"><c:if test="${not empty myScore}"> · 전체 ${myScore.rank}위</c:if></span>
      </div>
    </div>

    <div class="hr-rankTableWrap">
      <table class="hr-rankTable">
        <thead>
          <tr>
            <th style="width:54px">순위</th>
            <th>닉네임</th>
            <th style="width:92px">점수</th>
            <th style="width:104px">기록일시</th>
          </tr>
        </thead>
        <tbody id="rankTbody">
          <c:choose>
            <c:when test="${empty topScores}">
              <tr><td colspan="4" class="hr-rankEmpty">아직 등록된 기록이 없습니다. 첫 1위에 도전해 보세요!</td></tr>
            </c:when>
            <c:otherwise>
              <c:forEach var="row" items="${topScores}" varStatus="st">
                <tr class="${st.index == 0 ? 'is-rank-1' : (st.index == 1 ? 'is-rank-2' : (st.index == 2 ? 'is-rank-3' : ''))}">
                  <td class="hr-rankNum">
                    <span class="hr-rankBadge ${st.index == 0 ? 'is-gold' : (st.index == 1 ? 'is-silver' : (st.index == 2 ? 'is-bronze' : ''))}">
                      ${st.index + 1}
                    </span>
                  </td>
                  <td class="hr-rankNick">
                    <c:out value="${row.nickname}"/>
                    <c:if test="${row.memberYn eq 'Y'}">
                      <span class="hr-memberTag">회원</span>
                    </c:if>
                  </td>
                  <td class="hr-rankScore"><fmt:formatNumber value="${row.score}" pattern="#,###"/></td>
                  <td class="hr-rankDate"><c:out value="${row.regDt}"/></td>
                </tr>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </tbody>
      </table>
    </div>
    <p class="hr-gameNote">
      ※ 점수는 재미 요소이며 실제 주문 혜택과는 무관합니다. 만수6동 배달비 무료 자체배달 주문·문의: 032-465-1910
    </p>
  </section>
</div>