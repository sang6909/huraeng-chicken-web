<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<div class="admin-wrap page-adminUser">
  <div class="admin-head">
    <div class="admin-head__left">
      <div class="admin-kicker">ADMIN · USER</div>
      <h2 class="admin-title">회원 관리</h2>
      <p class="admin-desc">회원 조회/권한/상태/잠금해제</p>
    </div>
  </div>

  <!-- 검색/필터 -->
  <div class="admin-card">
    <form method="get" action="<c:url value='/admin/user/list.do'/>" class="admin-formRow" style="flex-wrap:wrap;">
      <input class="admin-input" type="text" name="q" value="<c:out value='${q}'/>" placeholder="아이디/이름 검색" style="min-width:220px;"/>
      <select class="admin-select" name="role" style="width:160px;">
        <option value="">권한(전체)</option>
        <option value="USER" <c:if test="${role eq 'USER'}">selected</c:if>>USER</option>
        <option value="ADMIN" <c:if test="${role eq 'ADMIN'}">selected</c:if>>ADMIN</option>
      </select>
      <select class="admin-select" name="useYn" style="width:160px;">
        <option value="">상태(전체)</option>
        <option value="Y" <c:if test="${useYn eq 'Y'}">selected</c:if>>활성(Y)</option>
        <option value="N" <c:if test="${useYn eq 'N'}">selected</c:if>>비활성(N)</option>
      </select>

      <button class="btn btn--primary" type="submit">검색</button>
      <a class="btn btn--ghost" href="<c:url value='/admin/user/list.do'/>">초기화</a>
    </form>
  </div>

  <!-- 리스트 -->
  <div class="admin-tableWrap" style="margin-top:12px;">
    <table class="admin-table">
      <thead>
        <tr>
          <th>아이디</th>
          <th>이름</th>
          <th>권한</th>
          <th>상태</th>
          <th>이메일인증</th>
          <th>가입일</th>
          <th>최근로그인</th>
          <th>잠금</th>
          <th>관리</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach var="u" items="${list}">
          <tr data-userid="${fn:escapeXml(u.userId)}">
            <td><c:out value="${u.userId}"/></td>
            <td><c:out value="${u.userName}"/></td>

            <td>
              <select class="jsRole admin-select" style="width:120px;">
                <option value="USER" <c:if test="${u.role eq 'USER'}">selected</c:if>>USER</option>
                <option value="ADMIN" <c:if test="${u.role eq 'ADMIN'}">selected</c:if>>ADMIN</option>
              </select>
            </td>

            <td>
              <select class="jsUseYn admin-select" style="width:110px;">
                <option value="Y" <c:if test="${u.useYn eq 'Y'}">selected</c:if>>Y</option>
                <option value="N" <c:if test="${u.useYn eq 'N'}">selected</c:if>>N</option>
              </select>
            </td>

            <td><c:out value="${u.emailVerifiedYn}"/></td>

            <td><fmt:formatDate value="${u.regDt}" pattern="yyyy-MM-dd" timeZone="Asia/Seoul"/></td>
            <td><fmt:formatDate value="${u.lastLoginDt}" pattern="yyyy-MM-dd HH:mm" timeZone="Asia/Seoul"/></td>

            <td>
              <c:choose>
                <c:when test="${not empty u.loginLockUntilDt}">
                  LOCK
                </c:when>
                <c:otherwise>
                  -
                </c:otherwise>
              </c:choose>
            </td>

            <td style="white-space:nowrap;">
              <button type="button" class="btn btn--ghost jsSaveRole">권한저장</button>
              <button type="button" class="btn btn--ghost jsSaveUseYn">상태저장</button>
              <button type="button" class="btn btn-danger jsUnlock">잠금해제</button>
            </td>
          </tr>
        </c:forEach>

        <c:if test="${empty list}">
          <tr><td colspan="9" style="padding:18px; opacity:.7;">검색 결과가 없습니다.</td></tr>
        </c:if>
      </tbody>
    </table>
  </div>

  <!-- 페이징(간단) -->
  <div class="admin-pagination">
    <c:forEach var="p" begin="1" end="${totalPage}">
      <a class="btn ${p==page ? 'btn--primary' : 'btn--ghost'}"
         href="<c:url value='/admin/user/list.do'/>?page=${p}&q=${fn:escapeXml(q)}&role=${role}&useYn=${useYn}">
        ${p}
      </a>
    </c:forEach>
  </div>
</div>
