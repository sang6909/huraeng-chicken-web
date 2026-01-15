<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div class="admin-page">
	<section class="an-section">
	  <div class="an-head">
	    <div>
	      <h2 class="an-title">메인 공지 목록</h2>
	      <p class="an-desc">메인 상단 한줄 공지/휴무 문구를 관리합니다.</p>
	    </div>
	
	    <div class="an-head__actions">
	      <a class="an-btn an-btn--primary" href="<c:url value='/admin/notice/write.do'/>">+ 새 공지 등록</a>
	    </div>
	  </div>
	
	  <div class="an-card">
	    <table class="an-table">
	      <thead>
	        <tr>
	          <th style="width:80px;">상태</th>
	          <th>문구</th>
	          <th style="width:240px;">기간</th>
	          <th style="width:90px;">정렬</th>
	          <th style="width:200px;">링크</th>
	          <th style="width:140px;">관리</th>
	        </tr>
	      </thead>
	      <tbody>
	        <c:choose>
	          <c:when test="${empty list}">
	            <tr>
	              <td colspan="6" class="an-empty">등록된 공지가 없습니다.</td>
	            </tr>
	          </c:when>
	          <c:otherwise>
	            <c:forEach var="row" items="${list}">
	              <tr>
	                <td>
	                  <c:choose>
	                    <c:when test="${row.activeYn eq 'Y'}">
	                      <span class="an-badge an-badge--on">ON</span>
	                    </c:when>
	                    <c:otherwise>
	                      <span class="an-badge an-badge--off">OFF</span>
	                    </c:otherwise>
	                  </c:choose>
	                </td>
	
	                <td class="an-strong">
	                  <c:out value="${row.message}"/>
	                </td>
	
	                <td class="an-muted">
	                  <c:choose>
	                    <c:when test="${empty row.startAt and empty row.endAt}">
	                      제한 없음
	                    </c:when>
	                    <c:otherwise>
	                      <c:out value="${row.startAt}"/> ~ <c:out value="${row.endAt}"/>
	                    </c:otherwise>
	                  </c:choose>
	                </td>
	
	                <td class="an-muted">
	                  <c:out value="${row.sortNo}"/>
	                </td>
	
	                <td class="an-muted">
	                  <c:choose>
	                    <c:when test="${not empty row.linkUrl}">
	                      <a class="an-link" href="<c:out value='${row.linkUrl}'/>"
	                         <c:if test="${row.linkTarget eq 'BLANK'}">target="_blank" rel="noopener noreferrer"</c:if>>
	                        링크
	                      </a>
	                      <span class="an-dot">·</span>
	                      <c:choose>
	                        <c:when test="${row.linkTarget eq 'BLANK'}">새창</c:when>
	                        <c:otherwise>같은창</c:otherwise>
	                      </c:choose>
	                    </c:when>
	                    <c:otherwise>
	                      없음
	                    </c:otherwise>
	                  </c:choose>
	                </td>
	
	                <td>
	                  <div class="an-actions">
	                    <a class="an-btn an-btn--ghost"
	                       href="<c:url value='/admin/notice/edit.do'/>?id=<c:out value='${row.bannerId}'/>">수정</a>
	
	                    <button type="button"
	                            class="an-btn an-btn--danger js-del"
	                            data-id="<c:out value='${row.bannerId}'/>"
	                            data-msg="<c:out value='${row.message}'/>">
	                      삭제
	                    </button>
	                  </div>
	                </td>
	              </tr>
	            </c:forEach>
	          </c:otherwise>
	        </c:choose>
	      </tbody>
	    </table>
	  </div>
	
	  <!-- 삭제용 폼 -->
	  <form id="delForm" method="post" action="<c:url value='/admin/notice/delete.do'/>">
	    <input type="hidden" name="id" id="delId" value=""/>
	  </form>
	</section>
</div>