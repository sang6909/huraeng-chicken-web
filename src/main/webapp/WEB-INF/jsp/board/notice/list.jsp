<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<section class="section hr-board" data-anchor="notice">
  <div class="wrap">
  
  <c:set var="loginUser" value="${sessionScope.loginUser}" />
	<c:set var="isAdmin" value="${not empty loginUser and loginUser.role eq 'ADMIN'}" />
	
	<div class="board-actions">
	  <c:if test="${isAdmin}">
	    <a class="btn-write" href="<c:url value='/board/notice/write.do'/>">공지 작성</a>
	  </c:if>
	</div>

    <div class="board-head">
      <div class="kicker">BOARD</div>
      <h2 class="h2">공지사항</h2>
      <p class="p">후랭크치킨의 소식과 안내를 확인하세요.</p>
    </div>

    <div class="board-card">

      <div class="board-meta">
        <div class="board-meta__left">
          총 <b><c:out value="${total}"/></b>건
        </div>

        <div class="board-meta__right">
          <!-- (옵션) 페이지 사이즈 변경 -->
          <form class="board-size" method="get" action="<c:url value='/board/notice/list.do'/>">
            <input type="hidden" name="pageIndex" value="1"/>
            <select name="pageSize" class="board-size__select" onchange="this.form.submit()">
              <option value="10" <c:if test="${searchVO.pageSize == 10}">selected</c:if>>10개</option>
              <option value="20" <c:if test="${searchVO.pageSize == 20}">selected</c:if>>20개</option>
              <option value="30" <c:if test="${searchVO.pageSize == 30}">selected</c:if>>30개</option>
            </select>
          </form>
        </div>
      </div>

      <div class="board-table">
        <table class="tbl">
          <thead>
            <tr>
              <th class="col-no">번호</th>
              <th>제목</th>
              <th class="col-date">작성일</th>
              <th class="col-hit">조회</th>
            </tr>
          </thead>

          <tbody>
          <c:choose>
            <c:when test="${empty list}">
              <tr>
                <td class="empty" colspan="4">
                  <div class="empty-box">
                    <div class="empty-box__title">등록된 공지사항이 없습니다.</div>
                    <div class="empty-box__desc">새 소식이 생기면 빠르게 안내드릴게요.</div>
                  </div>
                </td>
              </tr>
            </c:when>

            <c:otherwise>
              <c:forEach var="row" items="${list}" varStatus="st">
                <tr class="row <c:if test='${row.noticeYn eq "Y"}'>is-notice</c:if>">
                  <td class="no">
                    <c:choose>
                      <c:when test="${row.noticeYn eq 'Y'}">
                        <span class="badge badge--notice">공지</span>
                      </c:when>
                      <c:otherwise>
                        <c:out value="${total - (searchVO.firstIndex + st.index)}"/>
                      </c:otherwise>
                    </c:choose>
                  </td>

                  <td class="title">
                    <a class="title__link"
                       href="<c:url value='/board/notice/detail.do'>
                               <c:param name='postId' value='${row.postId}'/>
                             </c:url>">
                      <c:out value="${row.title}"/>
                    </a>
                  </td>

                  <td class="date">
                    <fmt:formatDate value="${row.createdAt}" pattern="yyyy-MM-dd" timeZone="Asia/Seoul"/>
                  </td>

                  <td class="hit">
                    <c:out value="${row.viewCnt}"/>
                  </td>
                </tr>
              </c:forEach>
            </c:otherwise>
          </c:choose>
          </tbody>
        </table>
      </div>

      <!-- 페이징 -->
		<c:set var="pageIndex" value="${searchVO.pageIndex}" />
		<c:set var="pageSize" value="${searchVO.pageSize}" />
		<fmt:parseNumber var="totalPages" value="${(total + pageSize - 1) div pageSize}" integerOnly="true" />
		<c:if test="${totalPages < 1}"><c:set var="totalPages" value="1"/></c:if>

      <div class="board-pager"
           data-total="<c:out value='${total}'/>"
           data-page-index="<c:out value='${pageIndex}'/>"
           data-page-size="<c:out value='${pageSize}'/>">

        <a class="pg pg--nav <c:if test='${pageIndex <= 1}'>is-disabled</c:if>"
           href="<c:if test='${pageIndex > 1}'><c:url value='/board/notice/list.do'><c:param name='pageIndex' value='${pageIndex-1}'/><c:param name='pageSize' value='${pageSize}'/></c:url></c:if>"
           aria-disabled="<c:out value='${pageIndex <= 1}'/>">
          이전
        </a>

        <!-- 숫자 페이징(10개 블록) -->
		<c:set var="blockSize" value="10"/>
		<fmt:parseNumber var="blockIdx" value="${(pageIndex - 1) div blockSize}" integerOnly="true" />
		<c:set var="blockStart" value="${blockIdx * blockSize + 1}"/>
		<c:set var="blockEnd" value="${blockStart + blockSize - 1}"/>
		<c:if test="${blockEnd > totalPages}">
		  <c:set var="blockEnd" value="${totalPages}"/>
		</c:if>

        <div class="pg-num">
          <c:forEach var="p" begin="${blockStart}" end="${blockEnd}">
            <a class="pg <c:if test='${p == pageIndex}'>is-current</c:if>"
               href="<c:url value='/board/notice/list.do'>
                       <c:param name='pageIndex' value='${p}'/>
                       <c:param name='pageSize' value='${pageSize}'/>
                     </c:url>">
              <c:out value="${p}"/>
            </a>
          </c:forEach>
        </div>

        <a class="pg pg--nav <c:if test='${pageIndex >= totalPages}'>is-disabled</c:if>"
           href="<c:if test='${pageIndex < totalPages}'><c:url value='/board/notice/list.do'><c:param name='pageIndex' value='${pageIndex+1}'/><c:param name='pageSize' value='${pageSize}'/></c:url></c:if>"
           aria-disabled="<c:out value='${pageIndex >= totalPages}'/>">
          다음
        </a>
      </div>

    </div><!-- /board-card -->

  </div><!-- /wrap -->
</section>
