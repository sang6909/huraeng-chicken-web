<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<div class="board-table">
  <table class="tbl">
    <thead>
      <tr>
        <th class="col-no">번호</th>
        <th>제목</th>
        <th class="col-date">작성일</th>
        <th class="col-hit">상태</th>
      </tr>
    </thead>
    <tbody>

    <c:if test="${empty list}">
      <tr>
        <td colspan="4" class="empty">
          <div class="empty-box__title">등록된 문의가 없습니다.</div>
          <div class="empty-box__desc">궁금한 점이 있다면 문의를 남겨주세요.</div>
        </td>
      </tr>
    </c:if>

    <c:forEach var="row" items="${list}" varStatus="st">
      <tr class="row">
        <!-- 번호 -->
        <td class="no">
          ${total - ((searchVO.pageIndex - 1) * searchVO.pageSize) - st.index}
        </td>

        <!-- 제목 -->
        <td>
        
        <c:set var="me" value="${sessionScope.loginUser}"/>
		<c:set var="isMine" value="${not empty me and me.userId eq row.writerId}"/>
		<c:set var="isAdmin" value="${not empty sessionScope.loginUser and sessionScope.loginUser.role eq 'ADMIN'}"/>
		
		<c:choose>
		  <c:when test="${row.secretYn eq 'Y' and not (isAdmin or isMine)}">
		    <a href="<c:url value='/board/qna/detail.do?postId=${row.postId}'/>" class="title__link">
		      <i class="xi-lock" aria-hidden="true" style="margin-right:6px;"></i>
		      비공개 문의입니다.
		    </a>
		  </c:when>
		  <c:otherwise>
		    <a href="<c:url value='/board/qna/detail.do?postId=${row.postId}'/>" class="title__link">
		      <c:if test="${row.secretYn eq 'Y'}">
		        <i class="xi-lock" aria-hidden="true" style="margin-right:6px;"></i>
		      </c:if>
		      <c:out value="${row.title}"/>
		    </a>
		  </c:otherwise>
		</c:choose>
        </td>

        <td>
          <fmt:formatDate value="${row.createdAt}" pattern="yyyy-MM-dd" timeZone="Asia/Seoul"/>
        </td>

        <td class="hit">
          <c:choose>
            <c:when test="${row.answeredYn eq 'Y'}">
              <span class="badge-status is-done">답변완료</span>
            </c:when>
            <c:otherwise>
              <span class="badge-status is-wait">답변대기</span>
            </c:otherwise>
          </c:choose>
        </td>
      </tr>
    </c:forEach>

    </tbody>
  </table>
</div>

<!-- pager (있으면) -->
<c:if test="${total gt 0}">
  <div class="board-pager">
    <%-- 네가 기존에 쓰던 페이징 include 있으면 여기에 --%>
  </div>
</c:if>
