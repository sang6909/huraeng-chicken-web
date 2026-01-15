<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>

<div class="myp">
	<div class="myp-head">
		<div>
			<h2 class="myp-title">마이페이지</h2>
			<p class="myp-sub">내 정보 확인 및 계정 관리를 할 수 있어요.</p>
		</div>
		<div class="myp-badges">
			<c:choose>
				<c:when test="${my.emailVerifiedYn eq 'Y'}">
					<span class="badge badge-ok">이메일 인증 완료</span>
				</c:when>
				<c:otherwise>
					<span class="badge badge-warn">이메일 미인증</span>
				</c:otherwise>
			</c:choose>
		</div>
	</div>

	<c:if test="${not empty param.msg && param.msg eq 'pwChanged'}">
		<div class="alert ok">비밀번호가 변경되었습니다.</div>
	</c:if>

	<c:if test="${not empty errorMsg}">
		<div class="alert err">
			<c:out value="${errorMsg}" />
		</div>
	</c:if>

	<div class="myp-grid">

		<!-- 내 정보 카드 -->
		<section class="card">
			<div class="card-h">
				<h3 class="card-t">내 정보</h3>
				<a class="link" href="<c:url value='/user/logout.do'/>">로그아웃</a>
			</div>

			<dl class="kv">
				<div class="kv-row">
					<dt>아이디</dt>
					<dd>
						<c:out value="${my.userId}" />
					</dd>
				</div>
				<div class="kv-row">
					<dt>이름</dt>
					<dd>
						<c:out value="${my.userName}" />
					</dd>
				</div>
				<div class="kv-row">
					<dt>이메일</dt>
					<dd>
						<c:out value="${my.email}" />
					</dd>
				</div>
				<div class="kv-row">
					<dt>가입일</dt>
					<dd>
						<fmt:formatDate value="${my.regDt}" pattern="yyyy-MM-dd HH:mm"
							timeZone="Asia/Seoul" />
					</dd>
				</div>

				<!-- (선택) 최근 로그인 정보: 모델에 있으면 보여주기 -->
				<c:if test="${not empty my.lastLoginDt}">
					<div class="kv-row">
						<dt>최근 로그인</dt>
						<dd>
							<fmt:formatDate value="${my.lastLoginDt}"
								pattern="yyyy-MM-dd HH:mm" timeZone="Asia/Seoul" />
						</dd>
					</div>
				</c:if>
				<c:if test="${not empty my.lastLoginIp}">
					<div class="kv-row">
						<dt>최근 로그인 IP</dt>
						<dd>
							<c:out value="${my.lastLoginIp}" />
						</dd>
					</div>
				</c:if>
			</dl>

			<c:if test="${my.emailVerifiedYn ne 'Y'}">
				<div class="note">이메일 인증이 완료되지 않았습니다. 인증 메일을 다시 받으시려면 로그인
					페이지에서 재발송을 이용해주세요.</div>
			</c:if>
		</section>

		<!-- 비밀번호 변경 카드 -->
		<section class="card">
			<div class="card-h">
				<h3 class="card-t">비밀번호 변경</h3>
				<span class="muted">보안을 위해 주기적으로 변경을 권장합니다.</span>
			</div>

			<form id="pwForm" method="post"
				action="<c:url value='/mypage/password.do'/>" autocomplete="off">
				<div class="fg">
					<label for="currentPassword">현재 비밀번호</label> <input type="password"
						id="currentPassword" name="currentPassword" required />
				</div>

				<div class="fg">
					<label for="newPassword">새 비밀번호</label> <input type="password"
						id="newPassword" name="newPassword" required maxlength="50" />
					<div class="help">8자 이상 권장</div>
				</div>

				<div class="fg">
					<label for="newPassword2">새 비밀번호 확인</label> <input type="password"
						id="newPassword2" name="newPassword2" required maxlength="50" />
					<div id="pwMatch" class="help"></div>
				</div>

				<div class="actions">
					<button type="submit" class="btn btn-primary">변경</button>
				</div>
			</form>
		</section>

		<!-- 회원 탈퇴 카드 -->
		<section class="card danger">
			<div class="card-h">
				<h3 class="card-t">회원 탈퇴</h3>
				<span class="muted">탈퇴 시 계정은 비활성화됩니다.</span>
			</div>

			<form id="withdrawForm" method="post"
				action="<c:url value='/mypage/withdraw.do'/>" autocomplete="off">
				<div class="fg">
					<label for="withdrawPw">비밀번호 확인</label> <input type="password"
						id="withdrawPw" name="password" required maxlength="50" />
					<div class="help">탈퇴 확인을 위해 비밀번호를 입력해주세요.</div>
				</div>

				<div class="actions">
					<button type="submit" class="btn btn-danger">탈퇴</button>
				</div>
			</form>
		</section>

		<!-- 나의 문의내역 카드 -->
		<section class="card card-wide">
			<div class="card-h">
				<h3 class="card-t">나의 문의내역</h3>
				<a class="link" href="<c:url value='/board/qna/list.do?tab=qna'/>">전체보기</a>
			</div>

			<c:choose>
				<c:when test="${empty myQnaList}">
					<div class="empty">
						아직 작성한 문의가 없습니다. <a class="link"
							href="<c:url value='/board/qna/write.do?mode=member'/>">문의하기</a>
					</div>
				</c:when>

				<c:otherwise>
					<div class="myp-qna">
						<div class="tbl-wrap">
							<table class="tbl">
								<thead>
									<tr>
										<th>상태</th>
										<th>제목</th>
										<th>작성일</th>
										<th>상세</th>
									</tr>
								</thead>
								<tbody>
									<c:forEach var="q" items="${myQnaList}">
										<tr>
											<td><c:choose>
													<c:when test="${q.answeredYn eq 'Y'}">
														<span class="pill ok">답변완료</span>
													</c:when>
													<c:otherwise>
														<span class="pill wait">답변대기</span>
													</c:otherwise>
												</c:choose></td>

											<td class="t-left"><c:out value="${q.title}" /> <c:if
													test="${q.secretYn eq 'Y'}">
													<span class="mini">비공개</span>
												</c:if></td>

											<td><fmt:formatDate value="${q.createdAt}"
													pattern="yyyy-MM-dd" timeZone="Asia/Seoul" /></td>

											<td><a class="btn-sm"
												href="<c:url value='/board/qna/detail.do?postId=${q.postId}'/>">보기</a>
											</td>
										</tr>
									</c:forEach>
								</tbody>
							</table>
						</div>

						<div class="hint">* 최근 문의 5건만 표시됩니다. (더 보려면 “전체보기”)</div>
					</div>
				</c:otherwise>
			</c:choose>
		</section>

	</div>
</div>
