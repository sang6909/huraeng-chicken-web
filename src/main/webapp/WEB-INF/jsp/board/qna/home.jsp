<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<section class="hr-board">
  <div class="wrap">

    <!-- Head -->
    <div class="board-head">
      <div class="kicker">CUSTOMER</div>
      <h2 class="h2">문의하기</h2>
      <p class="p">자주 묻는 질문을 먼저 확인해보세요.</p>
    </div>

	<!-- Tabs -->
	<div class="board-actions" style="justify-content:flex-start; gap:8px;">
	
	  <!-- FAQ / Q&A 탭 -->
	  <a href="?tab=faq"
	     class="btn btn--ghost ${tab eq 'faq' ? 'is-current' : ''}">
	    FAQ
	  </a>
	
	  <a href="?tab=qna"
	     class="btn btn--ghost ${tab eq 'qna' ? 'is-current' : ''}">
	    Q&amp;A
	  </a>
	
	  <!-- 왼쪽 정렬 유지용 -->
	  <div style="flex:1"></div>
	
	  <!-- 비회원 문의 조회: Q&A 탭 + 비로그인일 때만 -->
	  <c:if test="${tab eq 'qna' and empty sessionScope.loginUser}">
	    <a href="<c:url value='/board/qna/guestLookup.do'/>"
	       class="btn btn--ghost">
	      비회원 문의 조회
	    </a>
	  </c:if>
	  <c:if test="${tab eq 'faq' and not empty sessionScope.loginUser and sessionScope.loginUser.role eq 'ADMIN'}">
  		<a class="btn" href="<c:url value='/board/faq/write.do'/>">FAQ 등록</a>
	  </c:if>
	
	  <!-- 문의하기 버튼 -->
	  <c:choose>
	    <c:when test="${tab eq 'faq'}">
	      <a href="<c:url value='/board/qna/writeType.do'/>"
	         class="btn btn-write">
	        1:1 문의
	      </a>
	    </c:when>
	
	    <c:otherwise>
	      <a href="<c:url value='/board/qna/writeType.do'/>"
	         class="btn btn-write">
	        문의하기
	      </a>
	    </c:otherwise>
	  </c:choose>
	
	</div>


    <!-- Card -->
    <div class="board-card">

	<!-- ================= FAQ ================= -->
	<c:if test="${tab eq 'faq'}">
	  <div class="faq-acc" id="faqAcc">
	
	    <c:forEach var="f" items="${faqList}">
	      <div class="faq-item">
	        <button type="button"
	                class="faq-q js-faqToggle"
	                aria-expanded="false"
	                aria-controls="faqA_${f.postId}">
	          <span class="faq-q__text">
	            Q. <c:out value="${f.title}"/>
	          </span>
	          <span class="faq-q__icon" aria-hidden="true">+</span>
	        </button>
	
	        <div class="faq-a" id="faqA_${f.postId}">
			<div class="faq-a__text">A. <c:out value="${f.content}"/></div>
	
	          <c:if test="${not empty sessionScope.loginUser and sessionScope.loginUser.role eq 'ADMIN'}">
	            <div class="faq-admin">
	              <a class="btn btn--ghost"
	                 href="<c:url value='/board/faq/edit.do'><c:param name='postId' value='${f.postId}'/></c:url>">
	                수정
	              </a>
	              <form method="post" action="<c:url value='/board/faq/delete.do'/>">
	                <input type="hidden" name="postId" value="${f.postId}"/>
	                <button type="submit" class="btn btn--danger" onclick="return confirm('삭제할까요?');">삭제</button>
	              </form>
	            </div>
	          </c:if>
	        </div>
	      </div>
	    </c:forEach>
	
	    <c:if test="${empty faqList}">
	      <div class="board-alert" style="margin:14px 0 0;">
	        <div class="board-alert__title">안내</div>
	        <div class="board-alert__desc">등록된 FAQ가 없습니다.</div>
	      </div>
	    </c:if>
	
	  </div>
	</c:if>



      <!-- ================= Q&A ================= -->
      <c:if test="${tab eq 'qna'}">
        <%-- 여기엔 네가 이미 만들어둔 board-table 그대로 복붙하면 됨 --%>
        <%@ include file="/WEB-INF/jsp/board/qna/_list.jsp" %>
      </c:if>

    </div>
  </div>
</section>