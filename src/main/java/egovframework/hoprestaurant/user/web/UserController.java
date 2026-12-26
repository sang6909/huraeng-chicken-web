package egovframework.hoprestaurant.user.web;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.event.service.GameScoreService;
import egovframework.hoprestaurant.mapper.UserMapper;
import egovframework.hoprestaurant.user.service.OAuthService;
import egovframework.hoprestaurant.user.service.UserService;
import egovframework.hoprestaurant.user.util.VerifyUtil;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
@RequestMapping("/user")
public class UserController {

	private static final String JOIN_FORM_TOKEN_KEY = "JOIN_FORM_TOKEN";
	private static final String JOIN_FORM_OPEN_AT_KEY = "JOIN_FORM_OPEN_AT";

	@Resource(name = "userService")
	private UserService userService;

	@Resource(name = "oauthService")
	private OAuthService oauthService;

	@Resource(name = "gameScoreService")
	private GameScoreService gameScoreService;

	@Autowired
	private UserMapper userMapper;

	private void applySocialFlags(Model model) {
		boolean kakao = oauthService != null && oauthService.isKakaoEnabled();
		boolean naver = oauthService != null && oauthService.isNaverEnabled();
		model.addAttribute("kakaoLoginEnabled", Boolean.valueOf(kakao));
		model.addAttribute("naverLoginEnabled", Boolean.valueOf(naver));
		model.addAttribute("socialLoginEnabled", Boolean.valueOf(kakao || naver));
	}

	/* 기존 약관 URL 호환: 1페이지 회원가입 화면으로 바로 이동 */
	@RequestMapping(value = "/joinAgree.do", method = RequestMethod.GET)
	public String joinAgree() {
		return "redirect:/user/joinView.do";
	}

	@RequestMapping(value = "/joinAgree.do", method = RequestMethod.POST)
	public String joinAgreeSubmit() {
		return "redirect:/user/joinView.do";
	}

	/* 1페이지 통합 회원가입 화면 */
	@RequestMapping(value = "/joinView.do", method = RequestMethod.GET)
	public String joinView(HttpSession session, Model model) {
		issueJoinFormToken(session, model);
		applySocialFlags(model);
		LayoutUtil.apply(model, LayoutPage.USER_JOIN);
		return "layout/subLayout";
	}

	private void issueJoinFormToken(HttpSession session, Model model) {
		String formToken = UUID.randomUUID().toString().replace("-", "");
		session.setAttribute(JOIN_FORM_TOKEN_KEY, formToken);
		session.setAttribute(JOIN_FORM_OPEN_AT_KEY, Long.valueOf(System.currentTimeMillis()));
		model.addAttribute("formToken", formToken);
	}

	private String returnJoinWithError(Model model, HttpSession session, UserVO vo,
			String agreeTerms, String agreePrivacy, String errorMsg) {
		if (vo != null) {
			vo.setPassword(null);
		}
		issueJoinFormToken(session, model);
		applySocialFlags(model);
		model.addAttribute("form", vo);
		model.addAttribute("agreeTerms", agreeTerms);
		model.addAttribute("agreePrivacy", agreePrivacy);
		model.addAttribute("errorMsg", errorMsg);
		LayoutUtil.apply(model, LayoutPage.USER_JOIN);
		return "layout/subLayout";
	}

	// 로그인 화면
	@RequestMapping(value = "/loginView.do", method = RequestMethod.GET)
	public String loginView(@RequestParam(value = "msg", required = false) String msg, Model model) {
		if ("needLogin".equals(msg)) {
			model.addAttribute("errorMsg", "로그인이 필요합니다.");
		} else if ("sessionExpired".equals(msg)) {
			model.addAttribute("errorMsg", "세션이 만료되었습니다. 다시 로그인해주세요.");
		}

		applySocialFlags(model);
		LayoutUtil.apply(model, LayoutPage.USER_LOGIN);
		return "layout/subLayout";
	}

	// 가입 처리 (POST)
	@RequestMapping(value = "/join.do", method = RequestMethod.POST)
	public String join(@ModelAttribute UserVO vo,
			@RequestParam(value = "passwordConfirm", required = false) String passwordConfirm,
			@RequestParam(value = "agreeTerms", required = false) String agreeTerms,
			@RequestParam(value = "agreePrivacy", required = false) String agreePrivacy,
			@RequestParam(value = "formToken", required = false) String formToken,
			@RequestParam(value = "hp_email", required = false) String hpEmail,
			Model model,
			HttpServletRequest req,
			HttpServletResponse response,
			HttpSession session) throws Exception {

		if (hpEmail != null && !hpEmail.trim().isEmpty()) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST);
			return null;
		}

		String savedToken = (String) session.getAttribute(JOIN_FORM_TOKEN_KEY);
		Long openAt = (Long) session.getAttribute(JOIN_FORM_OPEN_AT_KEY);
		session.removeAttribute(JOIN_FORM_TOKEN_KEY);
		session.removeAttribute(JOIN_FORM_OPEN_AT_KEY);

		if (savedToken == null || formToken == null || !savedToken.equals(formToken)) {
			return returnJoinWithError(model, session, vo, agreeTerms, agreePrivacy,
					"잘못된 요청이거나 이미 처리되었습니다. 다시 시도해주세요.");
		}

		if (openAt != null && (System.currentTimeMillis() - openAt.longValue()) < 2000L) {
			return returnJoinWithError(model, session, vo, agreeTerms, agreePrivacy,
					"요청이 너무 빠릅니다. 잠시 후 다시 시도해주세요.");
		}

		if (!"Y".equals(agreeTerms) || !"Y".equals(agreePrivacy)) {
			return returnJoinWithError(model, session, vo, agreeTerms, agreePrivacy,
					"필수 약관에 모두 동의해주세요.");
		}

		if (vo.getPassword() == null || passwordConfirm == null || !vo.getPassword().equals(passwordConfirm)) {
			return returnJoinWithError(model, session, vo, agreeTerms, agreePrivacy,
					"비밀번호가 일치하지 않습니다.");
		}

		String rawEmail = vo.getEmail();

		try {
			boolean mailSent = userService.join(vo, req);

			// 세션 고정 방어: RETURN_URL + PENDING_GAME_SCORE 백업
			Object savedReturn = session.getAttribute("RETURN_URL");
			Object pendingScore = gameScoreService.extractPendingScore(session);
			session.invalidate();

			HttpSession newSession = req.getSession(true);
			UserVO loginUser = userMapper.selectLoginUserById(vo.getUserId());
			if (loginUser != null) {
				loginUser.setPasswordHash(null);
				loginUser.setEmailVerifyTokenHash(null);
				newSession.setAttribute(SessionConst.LOGIN_USER, loginUser);
			}
			if (savedReturn instanceof String) {
				newSession.setAttribute("RETURN_URL", savedReturn);
			}

			// 아케이드 비회원 기록 자동 승계 시 바로 게임 화면으로 이동
			if (loginUser != null && gameScoreService.consumePendingScore(pendingScore, loginUser)) {
				return "redirect:/event/game.do?scoreSaved=Y";
			}

			LayoutUtil.apply(model, LayoutPage.USER_JOIN_SUCCESS);
			model.addAttribute("emailMasked", maskEmail(rawEmail));
			model.addAttribute("email", rawEmail);
			model.addAttribute("userName", vo.getUserName());
			model.addAttribute("mailSent", Boolean.valueOf(mailSent));
			model.addAttribute("autoLoggedIn", Boolean.valueOf(loginUser != null));
			return "layout/subLayout";

		} catch (RuntimeException re) {
			String msg = re.getMessage();
			String errorText;

			if ("DUP_USERID".equals(msg)) {
				errorText = "이미 사용 중인 아이디입니다.";
			} else if ("DUP_EMAIL".equals(msg)) {
				errorText = "이미 가입된 이메일입니다. 로그인 또는 아이디/비밀번호 찾기를 이용해주세요.";
			} else if ("INVALID_USERID".equals(msg)) {
				errorText = "아이디는 영문 소문자와 숫자 4~20자로 입력해주세요.";
			} else if ("INVALID_USERNAME".equals(msg)) {
				errorText = "이름(닉네임)은 1~20자로 입력해주세요.";
			} else if ("INVALID_EMAIL".equals(msg)) {
				errorText = "올바른 이메일 주소를 입력해주세요.";
			} else if ("PW_WEAK".equals(msg)) {
				errorText = "비밀번호는 공백 없이 8~50자로 입력해주세요.";
			} else if ("JOIN_RATE_LIMIT".equals(msg)) {
				errorText = "가입 요청이 많습니다. 잠시 후 다시 시도해주세요.";
			} else {
				errorText = "가입 처리 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.";
			}

			return returnJoinWithError(model, session, vo, agreeTerms, agreePrivacy, errorText);

		} catch (Exception e) {
			return returnJoinWithError(model, session, vo, agreeTerms, agreePrivacy,
					"가입 처리 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.");
		}
	}

	// 이메일 인증 링크 클릭(GET)
	@RequestMapping(value = "/verifyEmail.do", method = RequestMethod.GET)
	public String verifyEmail(@RequestParam("token") String token, HttpServletRequest req, Model model) {
		boolean ok = false;
		try {
			ok = userService.verifyEmail(token);
		} catch (Exception e) {
			ok = false;
		}

		HttpSession session = req.getSession(false);
		boolean isLoggedIn = (session != null && session.getAttribute(SessionConst.LOGIN_USER) instanceof UserVO);
		if (ok && isLoggedIn) {
			UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
			loginUser.setEmailVerifiedYn("Y");
			session.setAttribute(SessionConst.LOGIN_USER, loginUser);
		}

		LayoutUtil.apply(model, LayoutPage.USER_VERIFY_RESULT);
		model.addAttribute("verified", ok ? "Y" : "N");
		model.addAttribute("isLoggedIn", Boolean.valueOf(isLoggedIn));
		return "layout/subLayout";
	}

	// 인증 메일 재발송(POST)
	@RequestMapping(value = "/resendVerify.do", method = RequestMethod.POST)
	public String resendVerify(@RequestParam("email") String email, Model model, HttpServletRequest req) {
		try {
			userService.resendVerify(email, req);
		} catch (Exception e) {
		}

		LayoutUtil.apply(model, LayoutPage.USER_JOIN_SUCCESS);
		model.addAttribute("emailMasked", maskEmail(email));
		model.addAttribute("email", email);
		model.addAttribute("mailSent", Boolean.TRUE);
		model.addAttribute("resendMsg", "해당 이메일로 가입 정보가 존재하면 인증 메일을 발송했습니다.");
		return "layout/subLayout";
	}

	// 아이디 중복체크(JSON)
	@RequestMapping(value = "/checkUserId.do", method = RequestMethod.GET)
	@ResponseBody
	public Map<String, Object> checkUserId(@RequestParam("userId") String userId) {
		Map<String, Object> res = new HashMap<String, Object>();

		try {
			String status = userService.isUserIdAvailable(userId);

			if ("NONE".equals(status)) {
				res.put("available", true);
				res.put("status", "NONE");
			} else if ("WITHDRAWN".equals(status)) {
				res.put("available", true);
				res.put("status", "WITHDRAWN");
				res.put("message", "탈퇴한 아이디입니다. 재가입이 가능합니다.");
			} else if ("ACTIVE".equals(status)) {
				res.put("available", false);
				res.put("status", "ACTIVE");
				res.put("message", "이미 사용 중인 아이디입니다.");
			} else {
				res.put("available", false);
				res.put("status", "INVALID");
				res.put("message", "영문 소문자와 숫자 4~20자로 입력해주세요.");
			}
		} catch (Exception e) {
			res.put("available", false);
			res.put("status", "ERROR");
		}

		return res;
	}

	// 이메일 중복체크(JSON)
	@RequestMapping(value = "/checkEmail.do", method = RequestMethod.GET)
	@ResponseBody
	public Map<String, Object> checkEmail(@RequestParam("email") String email) {
		Map<String, Object> res = new HashMap<String, Object>();
		String normEmail = VerifyUtil.normalizeEmail(email);

		if (normEmail == null || normEmail.isEmpty()) {
			res.put("available", false);
			res.put("reason", "INVALID");
			return res;
		}

		String emailHash = VerifyUtil.sha256Hex(normEmail);
		String verifiedYn = userMapper.selectEmailVerifiedYnByEmailHash(emailHash);

		if (verifiedYn == null) {
			res.put("available", true);
			return res;
		}

		res.put("available", false);
		res.put("reason", "Y".equals(verifiedYn) ? "VERIFIED" : "UNVERIFIED");
		return res;
	}

	private String maskEmail(String email) {
		if (email == null)
			return "";
		int at = email.indexOf("@");
		if (at <= 1)
			return "***";
		String left = email.substring(0, at);
		String domain = email.substring(at);
		return left.substring(0, 1) + "***" + left.substring(left.length() - 1) + domain;
	}

	private boolean isSafeInternalUrl(String url) {
		if (url == null)
			return false;
		String trimmed = url.trim();
		if (trimmed.isEmpty())
			return false;
		return trimmed.startsWith("/")
				&& !trimmed.startsWith("//")
				&& trimmed.indexOf('\\') == -1
				&& trimmed.indexOf('\r') == -1
				&& trimmed.indexOf('\n') == -1;
	}

	// 로그인 처리
	@RequestMapping(value = "/login.do", method = RequestMethod.POST)
	public String login(@RequestParam("userId") String userId,
			@RequestParam("password") String password,
			@RequestParam(value = "returnUrl", required = false) String returnUrlParam,
			Model model,
			HttpServletRequest req) {

		try {
			UserVO loginUser = userService.login(userId, password, req);

			if (loginUser == null) {
				applySocialFlags(model);
				LayoutUtil.apply(model, LayoutPage.USER_LOGIN);
				model.addAttribute("errorMsg", "아이디 또는 비밀번호가 올바르지 않습니다.");
				model.addAttribute("userId", userId);
				return "layout/subLayout";
			}

			// 세션 고정 방어: RETURN_URL + PENDING_GAME_SCORE 백업
			HttpSession oldSession = req.getSession(false);
			String sessionReturnUrl = null;
			Object pendingScore = null;
			if (oldSession != null) {
				Object r = oldSession.getAttribute("RETURN_URL");
				if (r instanceof String) {
					sessionReturnUrl = (String) r;
				}
				pendingScore = gameScoreService.extractPendingScore(oldSession);
				oldSession.invalidate();
			}

			HttpSession newSession = req.getSession(true);
			newSession.setAttribute(SessionConst.LOGIN_USER, loginUser);

			// 아케이드 비회원 기록 자동 승계
			if (gameScoreService.consumePendingScore(pendingScore, loginUser)) {
				return "redirect:/event/game.do?scoreSaved=Y";
			}

			String returnUrl = (sessionReturnUrl != null && !sessionReturnUrl.trim().isEmpty())
					? sessionReturnUrl : returnUrlParam;

			String ctx = req.getContextPath();
			if (returnUrl != null && ctx != null && !ctx.isEmpty() && returnUrl.startsWith(ctx + "/")) {
				returnUrl = returnUrl.substring(ctx.length());
			}

			String safeReturn = (returnUrl == null) ? null : returnUrl.trim();
			if (isSafeInternalUrl(safeReturn)) {
				return "redirect:" + safeReturn;
			}

			return "redirect:/main.do";

		} catch (RuntimeException re) {
			applySocialFlags(model);
			LayoutUtil.apply(model, LayoutPage.USER_LOGIN);
			model.addAttribute("userId", userId);

			if ("ACCOUNT_LOCKED".equals(re.getMessage())) {
				model.addAttribute("errorMsg", "로그인 실패가 누적되어 30분간 잠겼습니다. 잠시 후 다시 시도해주세요.");
			} else {
				model.addAttribute("errorMsg", "아이디 또는 비밀번호가 올바르지 않습니다.");
			}
			return "layout/subLayout";
		}
	}

	@RequestMapping(value = "/logout.do", method = RequestMethod.GET)
	public String logout(HttpServletRequest req) {
		HttpSession session = req.getSession(false);
		if (session != null)
			session.invalidate();
		return "redirect:/main.do";
	}

	@RequestMapping(value = "/resendVerifyByEmail.do", method = RequestMethod.POST)
	@ResponseBody
	public Map<String, Object> resendVerifyByEmail(@RequestParam("email") String email, HttpServletRequest req) {
		Map<String, Object> res = new HashMap<String, Object>();

		try {
			userService.resendVerifyEmailByEmail(email, req);
			res.put("ok", true);
			res.put("msg", "인증 메일을 발송했습니다. 메일함을 확인해주세요.");
		} catch (RuntimeException re) {
			String m = re.getMessage();
			res.put("ok", false);

			if ("MAIL_LIMIT_EXCEEDED".equals(m)) {
				res.put("errorMsg", "인증 메일은 하루 최대 5회까지 발송할 수 있습니다.");
			} else if (m != null && m.startsWith("MAIL_COOLDOWN:")) {
				long sec = 60;
				try {
					sec = Long.parseLong(m.substring("MAIL_COOLDOWN:".length()));
				} catch (Exception ignore) {
				}
				res.put("errorSec", Long.valueOf(sec));
				res.put("errorMsg", "너무 자주 요청했습니다. " + sec + "초 후 다시 시도해주세요.");
			} else if ("MAIL_SEND_FAILED".equals(m)) {
				res.put("errorMsg", "메일 발송에 실패했습니다. 잠시 후 다시 시도해주세요.");
			} else {
				res.put("errorMsg", "요청 처리 중 오류가 발생했습니다.");
			}
		}

		return res;
	}

	@RequestMapping(value = "/resendVerifyPending.do", method = RequestMethod.POST)
	@ResponseBody
	public Map<String, Object> resendVerifyPending(HttpServletRequest req) {
		Map<String, Object> res = new HashMap<String, Object>();
		try {
			userService.resendVerifyEmailPending(req);
			res.put("ok", true);
			res.put("msg", "인증 메일을 다시 발송했습니다. 메일함(스팸함 포함)을 확인해주세요.");
			return res;
		} catch (RuntimeException re) {
			res.put("ok", false);
			String m = re.getMessage();

			if ("ALREADY_VERIFIED".equals(m)) {
				res.put("errorMsg", "이미 이메일 인증이 완료되었습니다.");
				return res;
			}
			if ("MAIL_LIMIT_EXCEEDED".equals(m)) {
				res.put("errorMsg", "오늘은 인증 메일을 더 이상 보낼 수 없습니다. 내일 다시 시도해주세요.");
				return res;
			}
			if (m != null && m.startsWith("MAIL_COOLDOWN:")) {
				long sec = 60;
				try {
					sec = Long.parseLong(m.substring("MAIL_COOLDOWN:".length()));
				} catch (Exception ignore) {
				}
				res.put("errorSec", Long.valueOf(sec));
				res.put("errorMsg", sec + "초 후에 다시 시도해주세요.");
				return res;
			}
			if ("MAIL_SEND_FAILED".equals(m)) {
				res.put("errorMsg", "메일 발송에 실패했습니다. 잠시 후 다시 시도해주세요.");
				return res;
			}
			if ("NO_PENDING".equals(m)) {
				res.put("errorMsg", "재전송 대상이 없습니다. 다시 로그인 후 이용해주세요.");
				return res;
			}
			res.put("errorMsg", "요청을 처리할 수 없습니다.");
			return res;
		}
	}

	// 비밀번호 찾기 화면
	@RequestMapping(value = "/findPwView.do", method = RequestMethod.GET)
	public String findPwView(Model model) {
		LayoutUtil.apply(model, LayoutPage.USER_FIND_PW);
		return "layout/subLayout";
	}

	// 비밀번호 재설정 메일 발송
	@RequestMapping(value = "/findPw.do", method = RequestMethod.POST)
	public String findPw(@RequestParam("email") String email, Model model, HttpServletRequest req) {
		userService.sendPasswordReset(email, req);

		LayoutUtil.apply(model, LayoutPage.USER_FIND_PW_RESULT);
		model.addAttribute("msg", "입력하신 이메일로 가입된 일반 계정이 있다면 비밀번호 재설정 안내를 발송했습니다.");
		return "layout/subLayout";
	}

	// 비밀번호 재설정 페이지
	@RequestMapping(value = "/resetPwView.do", method = RequestMethod.GET)
	public String resetPwView(@RequestParam(value = "token", required = false) String token, Model model) {
		UserVO u = userService.findUserForPwdReset(token);

		if (u == null) {
			LayoutUtil.apply(model, LayoutPage.USER_RESET_PW_ERROR);
			model.addAttribute("errorMsg", "유효하지 않거나 만료된 링크입니다.");
			return "layout/subLayout";
		}

		LayoutUtil.apply(model, LayoutPage.USER_RESET_PW);
		model.addAttribute("token", token);
		return "layout/subLayout";
	}

	@RequestMapping(value = "/resetPw.do", method = RequestMethod.POST)
	public String resetPw(@RequestParam("token") String token,
			@RequestParam("password") String password,
			@RequestParam("password2") String password2,
			Model model) {

		if (password == null || password2 == null || !password.equals(password2)) {
			LayoutUtil.apply(model, LayoutPage.USER_RESET_PW);
			model.addAttribute("token", token);
			model.addAttribute("errorMsg", "비밀번호가 일치하지 않습니다.");
			return "layout/subLayout";
		}

		try {
			userService.resetPassword(token, password);

			LayoutUtil.apply(model, LayoutPage.USER_RESET_PW_SUCCESS);
			model.addAttribute("msg", "비밀번호가 변경되었습니다. 새 비밀번호로 로그인해주세요.");
			return "layout/subLayout";
		} catch (RuntimeException re) {
			if ("PW_WEAK".equals(re.getMessage())) {
				LayoutUtil.apply(model, LayoutPage.USER_RESET_PW);
				model.addAttribute("token", token);
				model.addAttribute("errorMsg", "비밀번호는 공백 없이 8~50자로 설정해주세요.");
				return "layout/subLayout";
			}

			LayoutUtil.apply(model, LayoutPage.USER_RESET_PW_ERROR);
			model.addAttribute("errorMsg", "유효하지 않거나 만료된 링크입니다.");
			return "layout/subLayout";
		}
	}

	// 아이디 찾기 화면 (GET)
	@RequestMapping(value = "/findIdView.do", method = RequestMethod.GET)
	public String findIdView(Model model) {
		LayoutUtil.apply(model, LayoutPage.USER_FIND_ID);
		return "layout/subLayout";
	}

	// 아이디 찾기 처리 (POST)
	@RequestMapping(value = "/findId.do", method = RequestMethod.POST)
	public String findId(@RequestParam("email") String email, HttpServletRequest req, RedirectAttributes ra) {
		try {
			userService.findIdByEmail(email, req);

			ra.addFlashAttribute("okMsg", "입력하신 이메일로 인증된 일반 계정이 있다면 아이디 안내 메일을 발송했습니다.");
			return "redirect:/user/findIdView.do";
		} catch (RuntimeException e) {
			String msg = e.getMessage();

			if ("MAIL_LIMIT_EXCEEDED".equals(msg)) {
				ra.addFlashAttribute("errorMsg", "요청이 많아 오늘은 더 이상 발송할 수 없습니다. 내일 다시 시도해주세요.");
			} else if (msg != null && msg.startsWith("MAIL_COOLDOWN:")) {
				String sec = msg.substring("MAIL_COOLDOWN:".length());
				ra.addFlashAttribute("errorMsg", "잠시 후 다시 시도해주세요. (남은 시간: " + sec + "초)");
			} else if ("MAIL_SEND_FAILED".equals(msg)) {
				ra.addFlashAttribute("errorMsg", "메일 발송에 실패했습니다. 잠시 후 다시 시도해주세요.");
			} else {
				ra.addFlashAttribute("errorMsg", "처리 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.");
			}

			return "redirect:/user/findIdView.do";
		}
	}
}