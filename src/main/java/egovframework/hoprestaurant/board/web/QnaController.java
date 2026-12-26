package egovframework.hoprestaurant.board.web;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.hoprestaurant.board.service.BoardService;
import egovframework.hoprestaurant.board.service.impl.QnaRateLimitServiceImpl;
import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.mapper.MailSendLogMapper;
import egovframework.hoprestaurant.user.service.MailService;
import egovframework.hoprestaurant.user.service.UserService;
import egovframework.hoprestaurant.vo.BoardCommentVO;
import egovframework.hoprestaurant.vo.BoardPostVO;
import egovframework.hoprestaurant.vo.BoardSearchVO;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
@RequestMapping("/board/qna")
public class QnaController {

	@Resource(name = "boardService")
	private BoardService boardService;

	@Resource(name = "mailService")
	private MailService mailService;

	@Resource(name = "userService")
	private UserService userService;

	@Resource(name = "qnaRateLimitService")
	private QnaRateLimitServiceImpl qnaRateLimitService;

	@Resource(name = "mailSendLogMapper")
	private MailSendLogMapper mailSendLogMapper;

	// =========================
	// 비회원 인증 세션 유틸 (통일키)
	// - 상세보기/수정/삭제 등 공용으로 쓰기 좋게 postId 단위로 인증
	// =========================
	private static String authKey(long postId) {
		return "QNA_AUTH_" + postId;
	}

	private static String authAtKey(long postId) {
		return "QNA_AUTH_AT_" + postId;
	}

	private boolean isAuthed(HttpSession session, long postId) {
		Object v = session.getAttribute(authKey(postId));
		return (v instanceof Boolean) && ((Boolean) v);
	}

	private void markAuthed(HttpSession session, long postId) {
		session.setAttribute(authKey(postId), Boolean.TRUE);
		session.setAttribute(authAtKey(postId), System.currentTimeMillis()); // 선택(나중에 TTL 체크용)
	}

	private void clearAuth(HttpSession session, long postId) {
		session.removeAttribute(authKey(postId));
		session.removeAttribute(authAtKey(postId));
	}

	// ===== 스팸 최소 필터(운영용) =====
	private static final int MAX_LINKS = 1; // 추천: 1개까지 허용
	private static final Pattern LINK_PATTERN = Pattern.compile("(https?://|www\\.)", Pattern.CASE_INSENSITIVE);

	// 너무 빡세게 잡으면 정상 문의도 막히니 "기본 세트"만
	private static final Pattern BADWORD_PATTERN = Pattern.compile(
			"(카지노|도박|바카라|슬롯|토토|대출|대리|성인|야동|19금|홍보|광고|리딩방|코인방|투자방|텔레그램|telegram|오픈채팅)", Pattern.CASE_INSENSITIVE);

	private int countLinks(String s) {
		if (s == null)
			return 0;
		Matcher m = LINK_PATTERN.matcher(s);
		int cnt = 0;
		while (m.find())
			cnt++;
		return cnt;
	}

	private boolean hasBadWords(String s) {
		if (s == null)
			return false;
		return BADWORD_PATTERN.matcher(s).find();
	}

	@RequestMapping("/list.do")
	public String list(@ModelAttribute("searchVO") BoardSearchVO searchVO,
			@RequestParam(value = "tab", required = false) String tab, Model model) throws Exception {

		// 기본 탭 = FAQ
		if (tab == null || tab.isEmpty()) {
			tab = "faq";
		}
		model.addAttribute("tab", tab);

		// =====================
		// FAQ
		// =====================
		if ("faq".equals(tab)) {
			searchVO.setBoardCode("FAQ");
			searchVO.setRecordCountPerPage(50); // FAQ는 페이징 거의 필요 없음
			searchVO.setFirstIndex(0);

			model.addAttribute("faqList", boardService.selectFaqList(searchVO));
		}

		// =====================
		// Q&A
		// =====================
		if ("qna".equals(tab)) {
			searchVO.setBoardCode("QNA");

			int pageIndex = (searchVO.getPageIndex() == null ? 1 : searchVO.getPageIndex());
			int pageSize = (searchVO.getPageSize() == null ? 10 : searchVO.getPageSize());

			searchVO.setFirstIndex((pageIndex - 1) * pageSize);
			searchVO.setRecordCountPerPage(pageSize);

			model.addAttribute("list", boardService.selectPostList(searchVO));
			model.addAttribute("total", boardService.selectPostListCnt(searchVO));
		}

		LayoutUtil.apply(model, LayoutPage.QNA_HOME);
		return "layout/subLayout";
	}

	@RequestMapping("/detail.do")
	public String detail(@RequestParam("postId") long postId, HttpSession session, Model model) throws Exception {

		BoardPostVO vo = boardService.selectPostDetail("QNA", postId, false);

		if (vo == null) {
			LayoutUtil.apply(model, LayoutPage.QNA_FORBIDDEN);
			return "layout/subLayout";
		}

		// ✅ 관리자면 비공개/비번/본인여부 상관없이 통과
		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		if (loginUser != null && "ADMIN".equals(loginUser.getRole())) {
			vo = boardService.selectPostDetail("QNA", postId, true);
			model.addAttribute("guestAuthed", isAuthed(session, postId));
			model.addAttribute("vo", vo);

			BoardCommentVO answer = boardService.selectAnswerByPostId(postId);
			model.addAttribute("answer", answer);

			LayoutUtil.apply(model, LayoutPage.QNA_DETAIL);

			return "layout/subLayout";
		}

		// 비공개면 권한 체크
		if ("Y".equals(vo.getSecretYn())) {

			if (loginUser != null) {
				// 회원: 본인 글만
				if (vo.getWriterId() == null || !loginUser.getUserId().equals(vo.getWriterId())) {
					LayoutUtil.apply(model, LayoutPage.QNA_FORBIDDEN);
					return "layout/subLayout";
				}
				vo.setMine(true);
			} else {
				// 비회원: 비번 확인 세션 체크 (통일키)
				if (!isAuthed(session, postId)) {
					model.addAttribute("postId", postId);
					LayoutUtil.apply(model, LayoutPage.QNA_PW);
					return "layout/subLayout";
				}
			}
		}

		vo = boardService.selectPostDetail("QNA", postId, true);
		model.addAttribute("vo", vo);

		BoardCommentVO answer = boardService.selectAnswerByPostId(postId);
		model.addAttribute("answer", answer);
		model.addAttribute("guestAuthed", isAuthed(session, postId));

		LayoutUtil.apply(model, LayoutPage.QNA_DETAIL);
		return "layout/subLayout";
	}

	/**
	 * 비회원 비밀번호 확인 - 성공 시: QNA_AUTH_{postId} 세션 인증 마킹 - 기존 QNA_VIEW_OK_{postId}도 함께
	 * 세팅(호환용, 나중에 제거 가능) - next 파라미터가 있으면 그쪽으로 redirect
	 */
	@RequestMapping("/checkPw.do")
	public String checkPw(@RequestParam("postId") long postId, @RequestParam("password") String password,
			@RequestParam(value = "next", required = false) String next, Model model, HttpSession session,
			RedirectAttributes ra) throws Exception {

		boolean ok = boardService.checkPostPassword(postId, password);
		if (!ok) {
			model.addAttribute("postId", postId);
			model.addAttribute("next", next);
			model.addAttribute("errorMsg", "비밀번호가 올바르지 않습니다.");
			LayoutUtil.apply(model, LayoutPage.QNA_PW);
			return "layout/subLayout";
		}

		// ✅ 통일 인증키
		markAuthed(session, postId);

		// ✅ (호환) 기존 키도 유지하고 싶으면 같이 둬도 됨
		session.setAttribute("QNA_VIEW_OK_" + postId, Boolean.TRUE);

		// 성공 시 이동
		if (next != null && next.startsWith("/") && !next.startsWith("//")
		        && next.indexOf('\\') == -1 && next.indexOf('\r') == -1 && next.indexOf('\n') == -1) {
		    return "redirect:" + next;
		}

		return "redirect:/board/qna/detail.do?postId=" + postId;
	}

	@RequestMapping("/writeType.do")
	public String writeType(Model model) throws Exception {
		LayoutUtil.apply(model, LayoutPage.QNA_WRITE_TYPE);
		return "layout/subLayout";
	}

	@RequestMapping("/write.do")
	public String write(@RequestParam(value = "mode", required = false) String mode, HttpSession session, Model model)
			throws Exception {

		// mode: member / guest
		if (mode == null || mode.isEmpty())
			mode = "guest";

		Object loginUser = session.getAttribute(SessionConst.LOGIN_USER);
		boolean isLogin = (loginUser != null);

		// 회원모드인데 로그인 안했으면 -> 로그인 페이지
		if ("member".equals(mode) && !isLogin) {
			return "redirect:/user/loginView.do?returnUrl=/board/qna/write.do?mode=member";
		}

		// =========================
		// ✅ QNA 폼 보호(중복/봇) : 토큰 + 오픈시간
		// =========================
		String formToken = java.util.UUID.randomUUID().toString().replace("-", "");
		session.setAttribute("QNA_FORM_TOKEN", formToken);
		model.addAttribute("formToken", formToken);

		session.setAttribute("QNA_FORM_OPEN_AT", System.currentTimeMillis());

		// 화면
		model.addAttribute("mode", mode);
		model.addAttribute("isEdit", false);

		LayoutUtil.apply(model, LayoutPage.QNA_WRITE);
		return "layout/subLayout";
	}

	@RequestMapping("/insert.do")
	public String insert(@RequestParam(value = "mode", required = false) String mode,
			@RequestParam("title") String title, @RequestParam("content") String content,
			@RequestParam(value = "writerName", required = false) String writerName,
			@RequestParam(value = "password", required = false) String password,
			@RequestParam(value = "secretYn", required = false) String secretYn, // 받아도 무시할거임
			@RequestParam(value = "formToken", required = false) String formToken,
			@RequestParam(value = "hp_email", required = false) String hpEmail, HttpSession session,
			HttpServletRequest request, HttpServletResponse response) throws Exception {

		if (mode == null || mode.isEmpty())
			mode = "guest";

		// =========================
		// ✅ 자동작성 / 중복 방지 (QNA)
		// =========================

		// (A) honeypot
		if (hpEmail != null && !hpEmail.trim().isEmpty()) {
			response.sendError(400);
			return null;
		}

		// (B) 1회용 토큰
		String savedToken = (String) session.getAttribute("QNA_FORM_TOKEN");
		if (savedToken == null || formToken == null || !savedToken.equals(formToken)) {
			response.sendError(409); // 중복/재전송
			return null;
		}
		session.removeAttribute("QNA_FORM_TOKEN");

		// (C) 너무 빠른 제출 차단 (2초)
		Long openAt = (Long) session.getAttribute("QNA_FORM_OPEN_AT");
		if (openAt != null && (System.currentTimeMillis() - openAt) < 2000) {
			response.sendError(429);
			return null;
		}
		session.removeAttribute("QNA_FORM_OPEN_AT");

		// =========================
		// ✅ 본문 로직 시작
		// =========================

		BoardPostVO vo = new BoardPostVO();
		vo.setTitle(title);
		vo.setContent(content);

		// ✅ 무조건 비공개로 서버에서 강제
		vo.setSecretYn("Y");

		vo.setNoticeYn("N");
		vo.setAnsweredYn("N");
		vo.setUseYn("Y");
		vo.setDelYn("N");

		// QNA
		vo.setBoardCode("QNA");

		Object loginUser = session.getAttribute(SessionConst.LOGIN_USER);

		String ip = extractClientIp(request);
		String userId = null;

		if ("member".equals(mode) && loginUser != null) {
			UserVO user = (UserVO) loginUser;
			userId = user.getUserId();
			vo.setWriterId(user.getUserId());
			vo.setWriterName(user.getUserName());
			vo.setPassword(null);
		} else {
			// 비회원
			vo.setWriterId(null);
			vo.setWriterName(writerName);
			vo.setPassword(password); // 서비스에서 BCrypt 해시 저장
		}

		// ✅ 레이트리밋 체크 + 로그
		boolean ok = qnaRateLimitService.allowAndLog(ip, userId);
		if (!ok) {
			return "redirect:/board/qna/write.do?mode=" + mode + "&rate=1";
		}

		// ===== 스팸/광고 최소 방어 =====
		String t = (title == null ? "" : title);
		String ctt = (content == null ? "" : content);

		int linkCnt = countLinks(t) + countLinks(ctt);
		if (linkCnt > MAX_LINKS) {
			return "redirect:/board/qna/write.do?mode=" + mode + "&spam=link";
		}

		if (hasBadWords(t) || hasBadWords(ctt)) {
			return "redirect:/board/qna/write.do?mode=" + mode + "&spam=word";
		}

		if (t.length() > 200 || ctt.length() > 5000) {
			return "redirect:/board/qna/write.do?mode=" + mode + "&spam=len";
		}

		boardService.insertQnaPost(vo);

		try {
			mailService.sendQnaCreatedToAdminWithLog(vo, request.getRemoteAddr());
		} catch (Exception ignore) {
		}

		return "redirect:/board/qna/complete.do?postId=" + vo.getPostId();
	}

	@RequestMapping("/complete.do")
	public String complete(@RequestParam("postId") long postId, HttpSession session, Model model) throws Exception {

		BoardPostVO vo = boardService.selectPostDetail("QNA", postId, false);
		model.addAttribute("vo", vo);

		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		boolean isMember = (loginUser != null);
		model.addAttribute("isMember", isMember);

		LayoutUtil.apply(model, LayoutPage.QNA_COMPLETE);
		return "layout/subLayout";
	}

	@RequestMapping("/answer/insert.do")
	public String insertAnswer(@RequestParam("postId") long postId, @RequestParam("content") String content,
			HttpSession session, HttpServletRequest request) throws Exception {

		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		if (loginUser == null || !"ADMIN".equals(loginUser.getRole())) {
			return "redirect:/board/qna/detail.do?postId=" + postId;
		}

		// 1) 답변 등록
		boardService.insertAnswer(postId, content, loginUser);

		// 2) 회원이면 답변 메일 발송 + 발송로그
		try {
			BoardPostVO post = boardService.selectPostDetail("QNA", postId, false);

			if (post != null && post.getWriterId() != null && post.getWriterId().length() > 0) {

				String toEmail = userService.selectEmailByUserId(post.getWriterId());

				if (toEmail != null && toEmail.length() > 0) {

					mailService.sendQnaAnsweredToMember(toEmail, post, content);

					String emailHash = userService.selectEmailHashByUserId(post.getWriterId());
					if (emailHash != null && emailHash.length() > 0) {

						String ipAddr = extractClientIp(request);

						Map<String, Object> p = new HashMap<String, Object>();
						p.put("emailHash", emailHash);
						p.put("ipAddr", ipAddr);

						mailSendLogMapper.insertQnaAnswerMailLog(p);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return "redirect:/board/qna/detail.do?postId=" + postId;
	}

	@RequestMapping("/guestLookup.do")
	public String guestLookup(Model model) {
		LayoutUtil.apply(model, LayoutPage.QNA_GUEST_LOOKUP);
		return "layout/subLayout";
	}

	@RequestMapping("/edit.do")
	public String edit(@RequestParam("postId") long postId, HttpSession session, Model model) throws Exception {

		BoardPostVO vo = boardService.selectPostDetail("QNA", postId, false);
		if (vo == null) {
			LayoutUtil.apply(model, LayoutPage.QNA_FORBIDDEN);
			return "layout/subLayout";
		}

		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);

		boolean isMemberPost = (vo.getWriterId() != null && vo.getWriterId().length() > 0);

		// =========================
		// 권한 체크
		// =========================
		if (isMemberPost) {
			// 회원 글: 본인만
			if (loginUser == null || !loginUser.getUserId().equals(vo.getWriterId())) {
				LayoutUtil.apply(model, LayoutPage.QNA_FORBIDDEN);
				return "layout/subLayout";
			}
			vo.setMine(true);

		} else {
			// 비회원 글: 세션 인증 필요
			if (!isAuthed(session, postId)) {
				model.addAttribute("postId", postId);
				model.addAttribute("next", "/board/qna/edit.do?postId=" + postId);
				LayoutUtil.apply(model, LayoutPage.QNA_PW);
				return "layout/subLayout";
			}
		}

		// =========================
		// write.jsp 재사용용 모델 세팅
		// =========================
		model.addAttribute("vo", vo);
		model.addAttribute("isEdit", true);

		// write.jsp가 기존 mode(member/guest)를 쓰고 있으니 그대로 맞춰줌
		String mode = isMemberPost ? "member" : "guest";
		model.addAttribute("mode", mode);

		// write.jsp 폼 action을 분기하기 위한 값
		model.addAttribute("formAction", "/board/qna/update.do");

		// write.jsp는 비번 입력칸이 있을 수 있으니, edit에서는 숨기거나 비활성화하도록 힌트
		model.addAttribute("hidePassword", true);

		// 레이아웃은 QNA_WRITE 재사용
		LayoutUtil.apply(model, LayoutPage.QNA_WRITE);
		return "layout/subLayout";
	}

	@RequestMapping("/update.do")
	public String update(@RequestParam("postId") long postId, @RequestParam("title") String title,
			@RequestParam("content") String content,
			@RequestParam(value = "secretYn", required = false) String secretYn, HttpSession session, Model model)
			throws Exception {

		if (secretYn == null || secretYn.isEmpty())
			secretYn = "Y";

		BoardPostVO old = boardService.selectPostDetail("QNA", postId, false);
		if (old == null) {
			LayoutUtil.apply(model, LayoutPage.QNA_FORBIDDEN);
			return "layout/subLayout";
		}

		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);

		// 회원 글
		if (old.getWriterId() != null && old.getWriterId().length() > 0) {
			if (loginUser == null || !loginUser.getUserId().equals(old.getWriterId())) {
				LayoutUtil.apply(model, LayoutPage.QNA_FORBIDDEN);
				return "layout/subLayout";
			}
		} else {
			// 비회원 글
			if (!isAuthed(session, postId)) {
				model.addAttribute("postId", postId);
				model.addAttribute("next", "/board/qna/edit.do?postId=" + postId);
				LayoutUtil.apply(model, LayoutPage.QNA_PW);
				return "layout/subLayout";
			}
		}

		// 업데이트 VO 구성
		BoardPostVO vo = new BoardPostVO();
		vo.setPostId(postId);
		vo.setTitle(title);
		vo.setContent(content);
		vo.setSecretYn(secretYn);

		boardService.updateQnaPost(vo);

		return "redirect:/board/qna/detail.do?postId=" + postId;
	}

	@RequestMapping("/delete.do")
	public String delete(@RequestParam("postId") long postId, HttpSession session, Model model) throws Exception {

		BoardPostVO old = boardService.selectPostDetail("QNA", postId, false);
		if (old == null) {
			LayoutUtil.apply(model, LayoutPage.QNA_FORBIDDEN);
			return "layout/subLayout";
		}

		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);

		// 회원 글
		if (old.getWriterId() != null && old.getWriterId().length() > 0) {
			if (loginUser == null || !loginUser.getUserId().equals(old.getWriterId())) {
				LayoutUtil.apply(model, LayoutPage.QNA_FORBIDDEN);
				return "layout/subLayout";
			}
		} else {
			// 비회원 글
			if (!isAuthed(session, postId)) {
				model.addAttribute("postId", postId);
				model.addAttribute("next", "/board/qna/detail.do?postId=" + postId);
				LayoutUtil.apply(model, LayoutPage.QNA_PW);
				return "layout/subLayout";
			}
		}

		boardService.deletePost(postId);

		// 삭제 후 인증 제거
		clearAuth(session, postId);

		return "redirect:/board/qna/list.do?tab=qna";
	}

	@RequestMapping("/pw.do")
	public String pw(@RequestParam("postId") long postId, @RequestParam(value = "next", required = false) String next,
			Model model) {

		model.addAttribute("postId", postId);
		model.addAttribute("next", next);
		LayoutUtil.apply(model, LayoutPage.QNA_PW);
		return "layout/subLayout";
	}
	
	private String extractClientIp(HttpServletRequest request) {
	    String cfIp = request.getHeader("CF-Connecting-IP");
	    if (cfIp != null && !cfIp.trim().isEmpty()) return cfIp.trim();
	    String xff = request.getHeader("X-Forwarded-For");
	    if (xff != null && !xff.trim().isEmpty()) return xff.split(",")[0].trim();
	    return request.getRemoteAddr();
	}
}
