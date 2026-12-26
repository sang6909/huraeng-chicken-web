package egovframework.hoprestaurant.common.constant;

public enum LayoutPage {

	MAIN("메인", "main", "/WEB-INF/jsp/main/main.jsp", "/css/main/main.css", "/js/main/main.js"),

	USER_JOIN("회원가입", "join", "/WEB-INF/jsp/user/join.jsp", "/css/user/auth.css", "/js/user/join.js"),

	USER_JOIN_AGREE("회원가입", "join", "/WEB-INF/jsp/user/join.jsp", "/css/user/auth.css", "/js/user/join.js"),

	USER_LOGIN("로그인", "login", "/WEB-INF/jsp/user/login.jsp", "/css/user/auth.css", "/js/user/login.js"),

	MENU_LIST("메뉴", "menu", "/WEB-INF/jsp/menu/list.jsp", "/css/menu/menu.css", "/js/menu/menu.js"),

	USER_JOIN_SUCCESS("가입완료", "sub", "/WEB-INF/jsp/user/joinSuccess.jsp", "/css/user/auth.css", "/js/user/join.js"),

	USER_VERIFY_RESULT("메일인증결과", "sub", "/WEB-INF/jsp/user/verifyResult.jsp", "/css/user/auth.css", null),

	MYPAGE_MAIN("마이페이지", "mypage", "/WEB-INF/jsp/user/mypage.jsp", "/css/user/mypage.css", "/js/user/mypage.js"),

	USER_FIND_PW("비밀번호 찾기", "login", "/WEB-INF/jsp/user/findPwView.jsp", "/css/user/auth.css", "/js/user/login.js"),

	USER_FIND_PW_RESULT("비밀번호찾기 메일 발송 안내", "login", "/WEB-INF/jsp/user/findPwResult.jsp", "/css/user/auth.css",
			"/js/user/login.js"),

	USER_RESET_PW("새 비밀번호 입력", "login", "/WEB-INF/jsp/user/resetPwView.jsp", "/css/user/auth.css",
			"/js/user/login.js"),

	USER_RESET_PW_ERROR("안내", "login", "/WEB-INF/jsp/user/resetPwError.jsp", "/css/user/auth.css",
			"/js/user/login.js"),

	USER_RESET_PW_SUCCESS("비밀번호 변경 완료", "login", "/WEB-INF/jsp/user/resetPwSuccess.jsp", "/css/user/auth.css",
			"/js/user/login.js"),

	USER_FIND_ID("아이디 찾기", "login", "/WEB-INF/jsp/user/findIdView.jsp", "/css/user/auth.css", "/js/user/login.js"),

	// ===================
	// ADMIN
	// ===================
	ADMIN_MAIN("관리자 메인", "adminMain", "/WEB-INF/jsp/admin/main.jsp", "/css/admin/admin.css", "/js/admin/admin.js"),

	ADMIN_MENU_LIST("메뉴 관리", "adminMenuList", "/WEB-INF/jsp/admin/menu/list.jsp", "/css/admin/admin.css",
			"/js/admin/admin.js"),

	ADMIN_MENU_FORM("메뉴 관리 등록", "adminMenuList", "/WEB-INF/jsp/admin/menu/menuForm.jsp", "/css/admin/admin.css",
			"/js/admin/admin.js"),

	ADMIN_CATEGORY_LIST("카테고리 관리", "adminCategory", "/WEB-INF/jsp/admin/category/list.jsp", "/css/admin/admin.css",
			"/js/admin/admin.js"),

	ADMIN_NOTICE_WRITE("메인 공지 등록", "admin-notice", "/WEB-INF/jsp/admin/notice/write.jsp", "/css/admin/admin.css",
			"/js/admin/admin.js"),

	ADMIN_NOTICE_LIST("메인 공지 목록", "admin-notice", "/WEB-INF/jsp/admin/notice/list.jsp", "/css/admin/admin.css",
			"/js/admin/admin.js"),

	NOTICE_LIST("공지사항", "notice", "/WEB-INF/jsp/board/notice/list.jsp", "/css/board/board.css", "/js/board/board.js"),

	NOTICE_DETAIL("공지사항 상세", "notice", "/WEB-INF/jsp/board/notice/detail.jsp", "/css/board/board.css",
			"/js/board/board.js"),

	NOTICE_WRITE("공지사항 등록", "notice", "/WEB-INF/jsp/board/notice/write.jsp", "/css/board/board.css",
			"/js/board/board.js"),

	QNA_HOME("문의하기", "qna", "/WEB-INF/jsp/board/qna/home.jsp", "/css/board/board.css", "/js/board/board.js"),

	QNA_DETAIL("Q&A 상세", "qna", "/WEB-INF/jsp/board/qna/detail.jsp", "/css/board/board.css", "/js/board/board.js"),

	QNA_LIST("Q&A", "qna", "/WEB-INF/jsp/board/qna/list.jsp", "/css/board/board.css", "/js/board/board.js"),

	QNA_PW("문의 비밀번호 확인", "qna", "/WEB-INF/jsp/board/qna/pw.jsp", "/css/board/board.css", "/js/board/board.js"),

	QNA_FORBIDDEN("접근 불가", "qna", "/WEB-INF/jsp/board/qna/forbidden.jsp", "/css/board/board.css", "/js/board/board.js"),

	QNA_WRITE_TYPE("문의하기", "qna", "/WEB-INF/jsp/board/qna/writeType.jsp", "/css/board/board.css", "/js/board/board.js"),

	QNA_WRITE("문의 작성", "qna", "/WEB-INF/jsp/board/qna/write.jsp", "/css/board/board.css", "/js/board/board.js"),

	QNA_COMPLETE("문의 접수 완료", "qna", "/WEB-INF/jsp/board/qna/complete.jsp", "/css/board/board.css",
			"/js/board/board.js"),

	QNA_GUEST_LOOKUP("비회원 문의 조회", "qna", "/WEB-INF/jsp/board/qna/guestLookup.jsp", "/css/board/board.css",
			"/js/board/board.js"),

	FAQ_LIST("자주 묻는 질문", "faq", "/WEB-INF/jsp/board/faq/list.jsp", "/css/board/board.css", "/js/board/board.js"),

	FAQ_WRITE("FAQ 등록", "faq", "/WEB-INF/jsp/board/faq/write.jsp", "/css/board/board.css", "/js/board/board.js"),

	FAQ_EDIT("FAQ 수정", "faq", "/WEB-INF/jsp/board/faq/write.jsp", "/css/board/board.css", "/js/board/board.js"),

	INFO_HOLIDAY("휴무 안내", "infoHoliday", "/WEB-INF/jsp/holiday/holiday.jsp", "/css/holiday/holiday.css",
			"/js/holiday/holiday.js"),

	POLICY_TERMS("이용약관", "policyTerms", "/WEB-INF/jsp/policy/terms.jsp", "/css/board/board.css", null),

	POLICY_PRIVACY("개인정보처리방침", "policyPrivacy", "/WEB-INF/jsp/policy/privacy.jsp", "/css/board/board.css", null),

	ADMIN_HOLIDAY("휴무 관리", "adminHoliday", "/WEB-INF/jsp/admin/holiday/holiday.jsp", "/css/admin/admin.css",
			"/js/admin/admin.js"),

	ADMIN_PUBLIC_HOLIDAY("공휴일 관리", "adminPublicHoliday", "/WEB-INF/jsp/admin/publicHoliday/list.jsp",
			"/css/admin/admin.css", "/js/admin/admin.js"),

	ADMIN_USER("회원 관리", "adminUser", "/WEB-INF/jsp/admin/user/list.jsp", "/css/admin/admin.css", "/js/admin/admin.js"),

	ADMIN_POPUP_LIST("팝업 관리", "adminPopup", "/WEB-INF/jsp/admin/popup/list.jsp",
			"/css/admin/admin.css", "/js/admin/admin.js"),

	ADMIN_POPUP_WRITE("팝업 등록/수정", "adminPopup", "/WEB-INF/jsp/admin/popup/write.jsp",
			"/css/admin/admin.css", "/js/admin/admin.js"),

	EVENT_GAME("황금 튀김 타이머", "eventGame", "/WEB-INF/jsp/event/game.jsp",
			"/css/event/game.css", "/js/event/game.js");

	private final String title;
	private final String pageType;
	private final String contentPage;
	private final String pageCss;
	private final String pageJs;

	LayoutPage(String title, String pageType, String contentPage, String pageCss, String pageJs) {
		this.title = title;
		this.pageType = pageType;
		this.contentPage = contentPage;
		this.pageCss = pageCss;
		this.pageJs = pageJs;
	}

	public String getTitle() {
		return title;
	}

	public String getPageType() {
		return pageType;
	}

	public String getContentPage() {
		return contentPage;
	}

	public String getPageCss() {
		return pageCss;
	}

	public String getPageJs() {
		return pageJs;
	}
}