<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>다운로드 파일 없음 안내</title>
<link rel="stylesheet" href="<c:url value='/css/board/board.css'/>">
</head>
<body>
<section class="section hr-board">
  <div class="wrap">

    <div class="board-head">
      <div class="kicker">FILE</div>
      <h2 class="h2">첨부파일을 찾을 수 없습니다</h2>
      <p class="p">
        요청하신 파일이 삭제되었거나<br/>
        더 이상 제공되지 않습니다.
      </p>
    </div>

    <div class="board-alert board-alert--error">
      <div class="board-alert__title">안내</div>
      <div class="board-alert__desc">
        <c:out value="${msg}" />
      </div>
    </div>

    <div class="post-foot" style="padding:0; margin-top:16px;">
      <a class="btn btn--ghost" href="javascript:history.back();">이전으로</a>
      <a class="btn" href="<c:url value='/board/notice/list.do'/>">공지사항</a>
    </div>

  </div>
</section>


</body>
</html>