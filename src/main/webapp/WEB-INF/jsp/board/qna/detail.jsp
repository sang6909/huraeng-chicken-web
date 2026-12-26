<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<section class="hr-board">
  <div class="wrap">

    <div class="board-head">
      <div class="kicker">Q&amp;A</div>
      <h2 class="h2">문의 상세</h2>
      <p class="p">고객 문의 내용을 확인합니다.</p>
    </div>

    <c:if test="${empty vo}">
      <div class="board-alert board-alert--error">
        <div class="board-alert__title">오류</div>
        <div class="board-alert__desc">존재하지 않거나 삭제된 글입니다.</div>
      </div>

      <div class="post-foot" style="justify-content:flex-end;">
        <a class="btn" href="<c:url value='/board/qna/list.do?tab=qna'/>">목록</a>
      </div>
    </c:if>

    <c:if test="${not empty vo}">
      <c:set var="postId" value="${vo.postId}" />

      <%-- 권한 플래그 --%>
      <c:set var="isLogin" value="${not empty sessionScope.loginUser}" />
      <c:set var="isAdmin" value="${isLogin and sessionScope.loginUser.role eq 'ADMIN'}" />
      <c:set var="isMemberPost" value="${not empty vo.writerId}" />
      <c:set var="isOwner" value="${isLogin and isMemberPost and vo.writerId eq sessionScope.loginUser.userId}" />
      <c:set var="isGuestPost" value="${empty vo.writerId}" />

      <article class="post">

        <div class="post-head">
          <h3 class="post-title">
            <c:if test="${vo.secretYn eq 'Y'}">
              <i class="xi-lock" aria-hidden="true" style="margin-right:6px;"></i>
            </c:if>
            <c:out value="${vo.title}"/>
          </h3>

          <div class="post-meta">
            <span class="post-meta__item">
              <span class="dot"></span>
              <b>작성자</b>
              <c:out value="${empty vo.writerName ? '익명' : vo.writerName}"/>
            </span>

            <span class="post-meta__item">
              <span class="dot"></span>
              <b>작성일</b>
              <fmt:formatDate value="${vo.createdAt}" pattern="yyyy-MM-dd HH:mm" timeZone="Asia/Seoul"/>
            </span>

            <span class="post-meta__item">
              <span class="dot"></span>
              <b>조회</b>
              <c:out value="${vo.viewCnt}"/>
            </span>

            <span class="post-meta__item">
              <span class="dot"></span>
              <b>상태</b>
              <c:choose>
                <c:when test="${vo.answeredYn eq 'Y'}">
                  <span class="badge-status is-done">답변완료</span>
                </c:when>
                <c:otherwise>
                  <span class="badge-status is-wait">답변대기</span>
                </c:otherwise>
              </c:choose>
            </span>
          </div>
        </div>

        <!-- 내용(textarea 기반: 줄바꿈 유지) -->
        <div class="post-body"><c:out value="${vo.content}"/></div>

        <!-- 하단 버튼 -->
        <div class="post-foot">
          <a class="btn btn--ghost" href="<c:url value='/board/qna/list.do?tab=qna'/>">목록</a>

          <%-- =========================
               수정/삭제 버튼 영역
               - ADMIN: 항상 수정/삭제 가능
               - 회원글: 본인만 수정/삭제
               - 비회원글: guestAuthed=true 일 때만 수정/삭제 노출
               - 비회원이 아직 인증 전이면: "수정/삭제(비번확인)" 버튼으로 checkPw.do 호출
               ========================= --%>

          <c:choose>

            <%-- ADMIN이면 바로 수정/삭제 --%>
            <c:when test="${isAdmin}">
              <a class="btn btn--ghost"
                 href="<c:url value='/board/qna/edit.do'><c:param name='postId' value='${postId}'/></c:url>">
                수정
              </a>

              <form method="post" action="<c:url value='/board/qna/delete.do'/>" style="display:inline;">
                <input type="hidden" name="postId" value="${postId}" />
                <button type="submit" class="btn btn--danger" onclick="return confirm('삭제할까요?');">
                  삭제
                </button>
              </form>
            </c:when>

            <%-- 회원 본인 글이면 바로 수정/삭제 --%>
            <c:when test="${isOwner}">
              <a class="btn btn--ghost"
                 href="<c:url value='/board/qna/edit.do'><c:param name='postId' value='${postId}'/></c:url>">
                수정
              </a>

              <form method="post" action="<c:url value='/board/qna/delete.do'/>" style="display:inline;">
                <input type="hidden" name="postId" value="${postId}" />
                <button type="submit" class="btn btn--danger" onclick="return confirm('삭제할까요?');">
                  삭제
                </button>
              </form>
            </c:when>

            <%-- 비회원 글 --%>
            <c:when test="${isGuestPost and not isLogin}">
              <c:choose>
                <%-- 이미 인증되어 있으면 바로 수정/삭제 --%>
                <c:when test="${guestAuthed}">
                  <a class="btn btn--ghost"
                     href="<c:url value='/board/qna/edit.do'><c:param name='postId' value='${postId}'/></c:url>">
                    수정
                  </a>

                  <form method="post" action="<c:url value='/board/qna/delete.do'/>" style="display:inline;">
                    <input type="hidden" name="postId" value="${postId}" />
                    <button type="submit" class="btn btn--danger" onclick="return confirm('삭제할까요?');">
                      삭제
                    </button>
                  </form>
                </c:when>

                <%-- 인증 전이면: 비번 확인으로 유도 (next 포함) --%>
                <c:otherwise>
					<a class="btn btn--ghost"
					   href="<c:url value='/board/qna/pw.do'>
					          <c:param name='postId' value='${postId}'/>
					          <c:param name='next' value='/board/qna/edit.do?postId=${postId}'/>
					        </c:url>">
					  수정(비번확인)
					</a>

					<a class="btn btn--danger"
					   href="<c:url value='/board/qna/pw.do'>
					          <c:param name='postId' value='${postId}'/>
					          <c:param name='next' value='/board/qna/detail.do?postId=${postId}'/>
					        </c:url>">
					  삭제(비번확인)
					</a>
                </c:otherwise>
              </c:choose>
            </c:when>

          </c:choose>
        </div>

      </article>

      <div style="margin-top:14px;">
        <div class="board-card" style="padding:16px;">

          <div class="board-alert" style="margin:0;">
            <div class="board-alert__title">사장님 답변</div>

            <div class="board-alert__desc" style="margin-top:8px;">
              <c:choose>
                <c:when test="${not empty answer}">
                  <div style="white-space:pre-wrap; line-height:1.7;"><c:out value="${answer.content}"/></div>
                  <div style="margin-top:8px; font-size:12px; opacity:.7;">
                    <fmt:formatDate value="${answer.createdAt}" pattern="yyyy-MM-dd HH:mm"/>
                  </div>
                </c:when>
                <c:otherwise>
                  아직 답변이 등록되지 않았습니다.
                </c:otherwise>
              </c:choose>
            </div>
          </div>

          <!-- ADMIN이고, 아직 답변이 없을 때만 답변 폼 노출 -->
          <c:if test="${not empty sessionScope.loginUser 
                    and sessionScope.loginUser.role eq 'ADMIN'
                    and empty answer}">
            <form class="qna-answerForm" method="post" action="<c:url value='/board/qna/answer/insert.do'/>" style="margin-top:12px;">
              <input type="hidden" name="postId" value="${vo.postId}"/>

              <div class="form-row">
                <label class="form-label" for="answerContent">답변 작성</label>
                <textarea class="form-input" id="answerContent" name="content"
                          style="height:140px; padding:12px; line-height:1.6;" required
                          placeholder="고객님께 전달할 답변을 입력해주세요."></textarea>
              </div>

              <div class="post-foot" style="padding:0; margin-top:10px;">
                <button type="submit" class="btn">답변 등록</button>
              </div>
            </form>
          </c:if>

        </div>
      </div>

    </c:if>

  </div>
</section>
