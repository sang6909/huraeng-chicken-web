<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<c:set var="loginUser" value="${sessionScope.loginUser}" />

<div class="admin-wrap">
	<div class="admin-head">
		<div class="admin-head__left">
			<div class="admin-kicker">ADMIN DASHBOARD</div>
			<h2 class="admin-title">관리자 대시보드</h2>
			<p class="admin-desc">
				메뉴/콘텐츠를 관리합니다.
				<c:if test="${not empty loginUser}">
					<span class="admin-desc__me">(${fn:escapeXml(loginUser.userName)}
						님)</span>
				</c:if>
			</p>
		</div>

		<div class="admin-head__right">
			<a class="btn btn--ghost" href="<c:url value='/main.do'/>"
				target="_blank" rel="noopener">사이트 보기</a> <a
				class="btn btn--primary" href="<c:url value='/admin/menu/list.do'/>">메뉴
				관리</a>
		</div>
	</div>

	<!-- 요약 위젯 (지금은 placeholder / 나중에 req.setAttribute로 숫자만 꽂으면 됨) -->
	<section class="admin-grid">
		<article class="stat">
			<div class="stat__label">전체 메뉴</div>
			<div class="stat__value">
				<c:out
					value="${empty adminStat.totalMenu ? '-' : adminStat.totalMenu}" />
			</div>
			<div class="stat__hint">등록된 메뉴 수</div>
		</article>

		<article class="stat">
			<div class="stat__label">노출 중</div>
			<div class="stat__value">
				<c:out
					value="${empty adminStat.visibleMenu ? '-' : adminStat.visibleMenu}" />
			</div>
			<div class="stat__hint">리스트에 보이는 메뉴</div>
		</article>

		<article class="stat">
			<div class="stat__label">품절</div>
			<div class="stat__value">
				<c:out
					value="${empty adminStat.soldOutMenu ? '-' : adminStat.soldOutMenu}" />
			</div>
			<div class="stat__hint">품절 처리된 메뉴</div>
		</article>

		<article class="stat">
			<div class="stat__label">추천 메뉴</div>
			<div class="stat__value">
				<c:out
					value="${empty adminStat.signatureMenu ? '-' : adminStat.signatureMenu}" />
			</div>
			<div class="stat__hint">메인 노출 추천</div>
		</article>
	</section>

	<!-- 바로가기 카드 -->
	<section class="admin-section">
		<div class="admin-section__head">
			<h3 class="admin-h3">바로가기</h3>
			<p class="admin-p">자주 쓰는 작업을 빠르게 이동합니다.</p>
		</div>

		<div class="card-grid">
			<a class="card-link" href="<c:url value='/admin/menu/list.do'/>">
				<div class="card-link__title">메뉴 관리</div>
				<div class="card-link__desc">메뉴 등록/수정/노출/정렬을 관리합니다.</div>
				<div class="card-link__cta">바로가기 →</div>
			</a> <a class="card-link" href="<c:url value='/main.do'/>"
				target="_blank" rel="noopener">
				<div class="card-link__title">사이트 보기</div>
				<div class="card-link__desc">현재 사용자 화면을 새 탭에서 확인합니다.</div>
				<div class="card-link__cta">바로가기 →</div>
			</a> <a class="card-link" href="<c:url value='/admin/user/list.do'/>">
				<div class="card-link__title">회원 관리</div>
				<div class="card-link__desc">회원 조회/상태(활성/비활성)/권한 변경/잠금 해제를
					관리합니다.</div>
				<div class="card-link__cta">바로가기 →</div>
			</a>
		</div>
	</section>

	<!-- =========================
	     공지/휴무 (메인 운영 안내)
	========================= -->
	<section class="admin-section">
		<div class="admin-section__head">
			<h3 class="admin-h3">메인 운영 안내</h3>
			<p class="admin-p">메인 상단에 노출되는 공지/휴무(요약) 안내를 관리합니다.</p>
		</div>

		<div class="card-grid">

			<!-- 1) 현재 노출중 공지 요약 -->
			<div class="card-link is-static" aria-label="현재 노출 중 공지 요약">
				<div class="card-link__titleRow">
					<div class="card-link__title">현재 노출 중</div>

					<c:choose>
						<c:when test="${empty topNotice}">
							<span class="pill pill--off">OFF</span>
						</c:when>
						<c:otherwise>
							<span class="pill pill--on">LIVE</span>
						</c:otherwise>
					</c:choose>
				</div>

				<c:choose>
					<c:when test="${empty topNotice}">
						<div class="card-link__desc">현재 노출 중인 공지가 없습니다.</div>
						<div class="card-link__cta">아래에서 새 공지를 등록하세요.</div>
					</c:when>

					<c:otherwise>
						<!-- 공지 문구 -->
						<div class="card-link__desc">
							<c:out value="${topNotice.message}" />
						</div>

						<!-- 링크 여부 + 기간 -->
						<div class="card-link__cta">
							<c:choose>
								<c:when test="${not empty topNotice.linkUrl}">
	                링크 연결됨
	              </c:when>
								<c:otherwise>
	                링크 없음
	              </c:otherwise>
							</c:choose>

							<c:if test="${not empty topNotice.startAt}">
								<span class="dot">·</span>
								<span> <c:out value="${topNotice.startAt}" /> ~ <c:out
										value="${topNotice.endAt}" />
								</span>
							</c:if>
						</div>

						<!-- ✅ 링크 미리보기 + 새창 여부 -->
						<c:if test="${not empty topNotice.linkUrl}">
							<div class="card-link__cta" style="margin-top: 6px;">
								<span class="muted">미리보기:</span> <a
									href="<c:out value='${topNotice.linkUrl}'/>"
									<c:if test="${topNotice.linkTarget eq 'BLANK'}">
	                   target="_blank" rel="noopener noreferrer"
	                 </c:if>>
									<c:out value="${topNotice.linkUrl}" />
								</a> <span class="dot">·</span>

								<c:choose>
									<c:when test="${topNotice.linkTarget eq 'BLANK'}">
										<span class="muted">새창</span>
									</c:when>
									<c:otherwise>
										<span class="muted">같은창</span>
									</c:otherwise>
								</c:choose>
							</div>
						</c:if>
					</c:otherwise>
				</c:choose>
			</div>

			<!-- 2) 공지 목록 -->
			<a class="card-link" href="<c:url value='/admin/notice/list.do'/>">
				<div class="card-link__title">공지 목록</div>
				<div class="card-link__desc">한줄 공지/휴무 공지를 등록·수정·기간 설정합니다.</div>
				<div class="card-link__cta">바로가기 →</div>
			</a>

			<!-- 3) 새 공지 등록 -->
			<a class="card-link" href="<c:url value='/admin/notice/write.do'/>">
				<div class="card-link__title">새 공지 등록</div>
				<div class="card-link__desc">인사말, 휴무 안내, 중요 공지를 한줄로 등록합니다.</div>
				<div class="card-link__cta">바로가기 →</div>
			</a>

		</div>
		<!-- 4) 휴무 관리(달력) -->
		<a class="card-link mgt15"
			href="<c:url value='/admin/holiday/view.do'/>">
			<div class="card-link__title">휴무 관리</div>
			<div class="card-link__desc">매장 휴무일을 달력에서 등록/해제합니다.</div>
			<div class="card-link__cta">바로가기 →</div>
		</a>

		<!-- 5) 공휴일 관리(리스트) -->
		<a class="card-link mgt15"
			href="<c:url value='/admin/publicHoliday/list.do'/>">
			<div class="card-link__title">공휴일 관리</div>
			<div class="card-link__desc">공휴일/대체공휴일을 연도별로 관리합니다. (고정 공휴일 자동
				생성)</div>
			<div class="card-link__cta">바로가기 →</div>
		</a>
		<!-- 6) 메인 팝업 관리(제철 메뉴/이벤트) -->
		<a class="card-link mgt15"
			href="<c:url value='/admin/popup/list.do'/>">
			<div class="card-link__title">메인 팝업 관리</div>
			<div class="card-link__desc">제철 메뉴·이벤트 이미지 팝업을 등록하고 노출 기간을 관리합니다.</div>
			<div class="card-link__cta">바로가기 →</div>
		</a>		
	</section>



	<!-- 안내/팁 -->
	<section class="admin-section">
		<div class="admin-section__head">
			<h3 class="admin-h3">운영 팁</h3>
			<p class="admin-p">실수 방지를 위한 기본 가이드</p>
		</div>

		<div class="notice">
			<ul class="notice__list">
				<li>메뉴는 “삭제”보다 <b>노출 해제(useYn/visible)</b> 방식이 안전합니다.
				</li>
				<li>가격 변경이 잦으면, 추후 <b>가격 이력 테이블</b>로 확장 가능합니다.
				</li>
				<li>이미지는 파일 업로드 시 <b>확장자/용량 제한</b>을 꼭 두세요.
				</li>
			</ul>
		</div>
	</section>
</div>
