<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<section class="section hr-board" data-anchor="notice-detail">
  <div class="wrap">

    <div class="board-head">
      <div class="kicker">BOARD</div>
      <h2 class="h2">공지사항</h2>
      <p class="p">후랭크치킨의 소식과 안내를 확인하세요.</p>
    </div>

    <c:if test="${not empty errorMsg}">
      <div class="board-alert board-alert--error">
        <div class="board-alert__title">안내</div>
        <div class="board-alert__desc"><c:out value="${errorMsg}"/></div>
      </div>
    </c:if>

    <c:if test="${not empty vo}">
      <article class="post">

        <header class="post-head">
          <h3 class="post-title">
            <c:if test="${vo.noticeYn eq 'Y'}">
              <span class="badge badge--notice">공지</span>
            </c:if>
            <c:out value="${vo.title}"/>
          </h3>

          <div class="post-meta">
            <span class="post-meta__item">
              <i class="dot"></i>
              <fmt:formatDate value="${vo.createdAt}" pattern="yyyy-MM-dd HH:mm" timeZone="Asia/Seoul"/>
            </span>
            <span class="post-meta__item">
              <i class="dot"></i>
              조회 <c:out value="${vo.viewCnt}"/>
            </span>
          </div>
        </header>

        <div class="post-body">
          <!-- 줄바꿈 유지: CSS에서 pre-wrap -->
          <c:out value="${vo.content}" escapeXml="false"/>
        </div>

		<div class="post-foot">
		  <a class="btn btn--ghost" href="<c:url value='/board/notice/list.do'/>">목록</a>
		
		  <c:if test="${loginUser.role eq 'ADMIN'}">
		    <!-- 수정은 primary(검정) -->
		    <a class="btn" href="<c:url value='/board/notice/edit.do'>
		      <c:param name='postId' value='${vo.postId}'/>
		    </c:url>">수정</a>
		  </c:if>
		
		  <c:if test="${loginUser.role eq 'ADMIN'}">
		    <form method="post" action="<c:url value='/board/notice/delete.do'/>"
		          onsubmit="return confirm('이 공지를 삭제하시겠습니까?');">
		      <input type="hidden" name="postId" value="${vo.postId}"/>
		      <button type="submit" class="btn btn--danger">삭제</button>
		    </form>
		  </c:if>
		</div>
      </article>
    </c:if>
    
	<c:if test="${not empty fileList}">
	  <div class="post-files">
	    <div class="post-files__title">첨부파일</div>
	
	    <ul class="file-list">
	      <c:forEach var="f" items="${fileList}">
	        <c:url var="dlUrl" value="/board/file/download.do">
	          <c:param name="token" value="${f.fileToken}"/>
	        </c:url>
	
	        <li class="file-list__item">
				<a class="file-list__link" href="${dlUrl}">
				  <i class="xi-download file-ic" aria-hidden="true"></i>
				  <span class="file-name"><c:out value="${f.origFileName}"/></span>
				</a>
	          <span class="file-meta"><c:out value="${f.fileSize}"/> bytes</span>
	        </li>
	      </c:forEach>
	    </ul>
	  </div>
	</c:if>
	
    

  </div>
</section>
