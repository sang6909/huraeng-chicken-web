<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<section class="hr-board">
  <div class="wrap">
    <div class="board-head">
      <div class="kicker">Q&amp;A</div>
      <h2 class="h2">문의가 접수되었습니다</h2>
      <p class="p">확인 후 답변드리겠습니다.</p>
    </div>

    <div class="board-card" style="padding:18px;">
      <c:choose>
        <c:when test="${isMember}">
          <div class="board-alert" style="margin:0;">
            <div class="board-alert__title">회원 문의</div>
            <div class="board-alert__desc">
              마이페이지에서 내 문의를 확인할 수 있습니다.<br/>
              답변 등록 시 이메일로 안내됩니다.
            </div>
          </div>
        </c:when>
        <c:otherwise>
          <div class="board-alert" style="margin:0;">
            <div class="board-alert__title">비회원 문의</div>
            <div class="board-alert__desc">
              문의번호 <b>${vo.postId}</b> 를 저장해 주세요.<br/>
              비밀번호 확인 후 문의 내용을 볼 수 있습니다.
            </div>
          </div>
        </c:otherwise>
      </c:choose>

      <div class="post-foot" style="margin-top:12px; justify-content:flex-end;">
        <a class="btn btn--ghost" href="<c:url value='/board/qna/list.do?tab=qna'/>">목록</a>
        <a class="btn" href="<c:url value='/board/qna/detail.do?postId=${vo.postId}'/>">문의 보기</a>
      </div>
    </div>
  </div>
</section>
