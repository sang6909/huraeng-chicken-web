<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>

<c:set var="isSocial" value="${not empty my.oauthProvider and my.oauthProvider ne 'LOCAL'}" />

<div class="myp">
  <div class="myp-head">
    <div>
      <span class="myp-kicker">MY PAGE</span>
      <h2 class="myp-title">마이페이지</h2>
      <p class="myp-sub">내 정보 확인, 문의 내역 및 계정 관리를 할 수 있어요.</p>
    </div>
    <div class="myp-badges">
      <c:choose>
        <c:when test="${my.oauthProvider eq 'KAKAO'}">
          <span class="badge badge-kakao">카카오 간편가입</span>
        </c:when>
        <c:when test="${my.oauthProvider eq 'NAVER'}">
          <span class="badge badge-naver">네이버 간편가입</span>
        </c:when>
        <c:when test="${my.emailVerifiedYn eq 'Y'}">
          <span class="badge badge-ok">✓ 이메일 인증 완료</span>
        </c:when>
        <c:otherwise>
          <span class="badge badge-warn">이메일 미인증</span>
        </c:otherwise>
      </c:choose>
    </div>
  </div>

  <c:if test="${not empty param.msg and param.msg eq 'pwChanged'}">
    <div class="alert ok">비밀번호가 변경되었습니다.</div>
  </c:if>

  <c:if test="${not empty errorMsg}">
    <div class="alert err"><c:out value="${errorMsg}" /></div>
  </c:if>

  <div class="myp-grid">

    <!-- 내 정보 카드 -->
    <section class="card ${isSocial ? 'card-wide' : ''}">
      <div class="card-h">
        <h3 class="card-t">내 정보</h3>
        <a class="link" href="<c:url value='/user/logout.do'/>">로그아웃</a>
      </div>

      <dl class="kv">
        <c:choose>
          <c:when test="${isSocial}">
            <div class="kv-row">
              <dt>가입 방식</dt>
              <dd>${my.oauthProvider eq 'KAKAO' ? '카카오 간편가입' : '네이버 간편가입'}</dd>
            </div>
          </c:when>
          <c:otherwise>
            <div class="kv-row">
              <dt>아이디</dt>
              <dd><c:out value="${my.userId}" /></dd>
            </div>
          </c:otherwise>
        </c:choose>

        <div class="kv-row">
          <dt>이름(닉네임)</dt>
          <dd><c:out value="${my.userName}" /></dd>
        </div>

        <div class="kv-row">
          <dt>이메일</dt>
          <dd>
            <c:choose>
              <c:when test="${not empty my.email}">
                <c:out value="${my.email}" />
              </c:when>
              <c:otherwise>
                <span class="muted">미제공 (간편가입)</span>
              </c:otherwise>
            </c:choose>
          </dd>
        </div>

        <div class="kv-row">
          <dt>가입일</dt>
          <dd><fmt:formatDate value="${my.regDt}" pattern="yyyy-MM-dd HH:mm" timeZone="Asia/Seoul" /></dd>
        </div>

        <c:if test="${not empty my.lastLoginDt}">
          <div class="kv-row">
            <dt>최근 로그인</dt>
            <dd><fmt:formatDate value="${my.lastLoginDt}" pattern="yyyy-MM-dd HH:mm" timeZone="Asia/Seoul" /></dd>
          </div>
        </c:if>
        <c:if test="${not empty my.lastLoginIp}">
          <div class="kv-row">
            <dt>최근 로그인 IP</dt>
            <dd><c:out value="${my.lastLoginIp}" /></dd>
          </div>
        </c:if>
      </dl>

      <c:if test="${not isSocial and my.emailVerifiedYn ne 'Y'}">
        <div class="verify-box">
          <div class="verify-box__title">이메일 인증을 완료해 보세요</div>
          <p class="verify-box__desc">
            인증하시면 <strong>Q&amp;A 답변 이메일 알림</strong>과 <strong>아이디 찾기</strong> 기능을 모두 이용하실 수 있어요.
          </p>
          <button type="button" id="btnResendVerifyMyPage" class="btn btn-soft">인증 메일 보내기</button>
          <div id="mypVerifyMsg" class="verify-box__msg" aria-live="polite"></div>
        </div>
      </c:if>
    </section>

    <!-- 비밀번호 변경 카드 (일반 회원 전용) -->
    <c:if test="${not isSocial}">
      <section class="card">
        <div class="card-h">
          <h3 class="card-t">비밀번호 변경</h3>
          <span class="muted">공백 없이 8자 이상 권장</span>
        </div>

        <form id="pwForm" method="post" action="<c:url value='/mypage/password.do'/>" autocomplete="off">
          <div class="fg">
            <label for="currentPassword">현재 비밀번호</label>
            <div class="input-wrap">
              <input type="password" id="currentPassword" name="currentPassword" class="has-toggle" required />
              <button type="button" class="pw-toggle js-pwToggle" data-target="#currentPassword">보기</button>
            </div>
          </div>

          <div class="fg">
            <label for="newPassword">새 비밀번호</label>
            <div class="input-wrap">
              <input type="password" id="newPassword" name="newPassword" class="has-toggle" required maxlength="50" />
              <button type="button" class="pw-toggle js-pwToggle" data-target="#newPassword">보기</button>
            </div>
            <div class="help">공백 없이 8~50자</div>
          </div>

          <div class="fg">
            <label for="newPassword2">새 비밀번호 확인</label>
            <div class="input-wrap">
              <input type="password" id="newPassword2" name="newPassword2" class="has-toggle" required maxlength="50" />
              <button type="button" class="pw-toggle js-pwToggle" data-target="#newPassword2">보기</button>
            </div>
            <div id="pwMatch" class="help"></div>
          </div>

          <div class="actions">
            <button type="submit" class="btn btn-primary">비밀번호 변경</button>
          </div>
        </form>
      </section>
    </c:if>

    <!-- 아케이드 내 기록 카드 -->
    <section class="card card-wide">
      <div class="card-h">
        <h3 class="card-t">🍗 황금 튀김 아케이드 기록</h3>
        <a class="link" href="<c:url value='/event/game.do'/>">게임하러 가기 →</a>
      </div>

      <c:choose>
        <c:when test="${empty myGameRank}">
          <div class="empty">
            아직 등록된 아케이드 기록이 없습니다.
            <a class="link" href="<c:url value='/event/game.do'/>">첫 기록 도전하기 →</a>
          </div>
        </c:when>
        <c:otherwise>
          <dl class="kv">
            <div class="kv-row">
              <dt>내 최고 점수</dt>
              <dd><strong><fmt:formatNumber value="${myGameRank.score}" pattern="#,###"/>점</strong></dd>
            </div>
            <div class="kv-row">
              <dt>현재 전체 순위</dt>
              <dd>
                <strong>전체 <c:out value="${myGameRank.rank}"/>위</strong>
                <c:if test="${myGameRank.inTop20 eq true}">
                  <span class="pill ok" style="margin-left:6px;">TOP 20</span>
                </c:if>
              </dd>
            </div>
            <div class="kv-row">
              <dt>기록 달성일시</dt>
              <dd><c:out value="${myGameRank.regDt}"/></dd>
            </div>
          </dl>
        </c:otherwise>
      </c:choose>
    </section>

    <!-- 나의 문의내역 카드 -->
    <section class="card card-wide">
      <div class="card-h">
        <h3 class="card-t">나의 문의내역</h3>
        <a class="link" href="<c:url value='/board/qna/list.do?tab=qna'/>">전체보기 →</a>
      </div>

      <c:choose>
        <c:when test="${empty myQnaList}">
          <div class="empty">
            아직 작성한 문의가 없습니다.
            <a class="link" href="<c:url value='/board/qna/write.do?mode=member'/>">문의하기 →</a>
          </div>
        </c:when>

        <c:otherwise>
          <div class="myp-qna">
            <div class="tbl-wrap">
              <table class="tbl">
                <thead>
                  <tr>
                    <th style="width:92px;">상태</th>
                    <th>제목</th>
                    <th style="width:110px;">작성일</th>
                    <th style="width:76px;">상세</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="q" items="${myQnaList}">
                    <tr>
                      <td>
                        <c:choose>
                          <c:when test="${q.answeredYn eq 'Y'}">
                            <span class="pill ok">답변완료</span>
                          </c:when>
                          <c:otherwise>
                            <span class="pill wait">답변대기</span>
                          </c:otherwise>
                        </c:choose>
                      </td>
                      <td class="t-left">
                        <c:out value="${q.title}" />
                        <c:if test="${q.secretYn eq 'Y'}">
                          <span class="mini">비공개</span>
                        </c:if>
                      </td>
                      <td>
                        <fmt:formatDate value="${q.createdAt}" pattern="yyyy-MM-dd" timeZone="Asia/Seoul" />
                      </td>
                      <td>
                        <a class="btn-sm" href="<c:url value='/board/qna/detail.do?postId=${q.postId}'/>">보기</a>
                      </td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>

            <div class="hint">* 최근 문의 5건만 표시됩니다.</div>
          </div>
        </c:otherwise>
      </c:choose>
    </section>

    <!-- 회원 탈퇴 카드 -->
    <section class="card card-wide danger">
      <div class="card-h">
        <h3 class="card-t">회원 탈퇴</h3>
        <span class="muted">탈퇴 시 계정이 비활성화되며 개인정보가 무효화됩니다.</span>
      </div>

      <form id="withdrawForm"
            method="post"
            action="<c:url value='/mypage/withdraw.do'/>"
            data-social="${isSocial ? 'Y' : 'N'}"
            autocomplete="off">

        <c:choose>
          <c:when test="${isSocial}">
            <div class="help" style="margin-top:0;">
              간편가입 계정은 비밀번호 입력 없이 탈퇴를 진행할 수 있습니다.
            </div>
          </c:when>
          <c:otherwise>
            <div class="fg" style="max-width:340px;">
              <label for="withdrawPw">비밀번호 확인</label>
              <input type="password" id="withdrawPw" name="password" required maxlength="50" />
              <div class="help">탈퇴 확인을 위해 비밀번호를 입력해주세요.</div>
            </div>
          </c:otherwise>
        </c:choose>

        <div class="actions">
          <button type="submit" class="btn btn-danger">회원 탈퇴</button>
        </div>
      </form>
    </section>

  </div>
</div>