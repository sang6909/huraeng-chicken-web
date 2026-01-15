<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<section class="hr-board">
  <div class="wrap">

    <div class="board-head">
      <div class="kicker">Q&amp;A</div>
      <h2 class="h2">접근할 수 없습니다</h2>
      <p class="p">비공개 문의이거나 권한이 없습니다.</p>
    </div>

    <div class="board-card" style="padding:18px;">
      <div class="board-alert board-alert--error">
        <div class="board-alert__title">접근 제한</div>
        <div class="board-alert__desc">본인 문의만 확인할 수 있습니다.</div>
      </div>

      <div class="post-foot" style="justify-content:flex-end;">
        <a class="btn" href="<c:url value='/board/qna/list.do?tab=qna'/>">목록으로</a>
      </div>
    </div>

  </div>
</section>
