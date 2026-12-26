package egovframework.hoprestaurant.user.web;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.event.service.GameScoreService;
import egovframework.hoprestaurant.user.service.OAuthService;
import egovframework.hoprestaurant.user.util.VerifyUtil;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
@RequestMapping("/oauth")
public class OAuthController {

	private static final String OAUTH_STATE_KEY = "OAUTH_STATE";
	private static final String OAUTH_PROVIDER_KEY = "OAUTH_PROVIDER";

	@Resource(name = "oauthService")
	private OAuthService oauthService;

	@Resource(name = "gameScoreService")
	private GameScoreService gameScoreService;

	// =========================
	// 카카오 로그인 시작
	// =========================
	@RequestMapping(value = "/kakao/login.do", method = RequestMethod.GET)
	public String kakaoLogin(@RequestParam(value = "returnUrl", required = false) String returnUrl,
			HttpServletRequest req, RedirectAttributes ra) {

		if (isLoggedIn(req)) {
			return "redirect:/main.do";
		}
		if (!oauthService.isKakaoEnabled()) {
			ra.addFlashAttribute("errorMsg", "현재 카카오 간편 로그인을 준비 중입니다.");
			return "redirect:/user/loginView.do";
		}

		try {
			String state = prepareOAuthState(req, "KAKAO", returnUrl);
			return "redirect:" + oauthService.buildKakaoAuthorizeUrl(req, state);
		} catch (Exception e) {
			e.printStackTrace();
			ra.addFlashAttribute("errorMsg", "카카오 로그인 요청 중 오류가 발생했습니다.");
			return "redirect:/user/loginView.do";
		}
	}

	// =========================
	// 카카오 콜백
	// =========================
	@RequestMapping(value = "/kakao/callback.do", method = RequestMethod.GET)
	public String kakaoCallback(@RequestParam(value = "code", required = false) String code,
			@RequestParam(value = "state", required = false) String state,
			@RequestParam(value = "error", required = false) String error,
			HttpServletRequest req, RedirectAttributes ra) {

		if (error != null && !error.trim().isEmpty()) {
			ra.addFlashAttribute("errorMsg", "카카오 로그인이 취소되었습니다.");
			return "redirect:/user/loginView.do";
		}
		if (code == null || code.trim().isEmpty() || !verifyAndConsumeState(req, "KAKAO", state)) {
			ra.addFlashAttribute("errorMsg", "보안 검증에 실패했습니다. 다시 시도해주세요.");
			return "redirect:/user/loginView.do";
		}

		try {
			UserVO loginUser = oauthService.loginWithKakao(code.trim(), req);
			return completeSocialLogin(loginUser, req, ra);
		} catch (RuntimeException re) {
			return handleOAuthError(re, "카카오", ra);
		} catch (Exception e) {
			e.printStackTrace();
			ra.addFlashAttribute("errorMsg", "카카오 로그인 처리 중 오류가 발생했습니다.");
			return "redirect:/user/loginView.do";
		}
	}

	// =========================
	// 네이버 로그인 시작
	// =========================
	@RequestMapping(value = "/naver/login.do", method = RequestMethod.GET)
	public String naverLogin(@RequestParam(value = "returnUrl", required = false) String returnUrl,
			HttpServletRequest req, RedirectAttributes ra) {

		if (isLoggedIn(req)) {
			return "redirect:/main.do";
		}
		if (!oauthService.isNaverEnabled()) {
			ra.addFlashAttribute("errorMsg", "현재 네이버 간편 로그인을 준비 중입니다.");
			return "redirect:/user/loginView.do";
		}

		try {
			String state = prepareOAuthState(req, "NAVER", returnUrl);
			return "redirect:" + oauthService.buildNaverAuthorizeUrl(req, state);
		} catch (Exception e) {
			e.printStackTrace();
			ra.addFlashAttribute("errorMsg", "네이버 로그인 요청 중 오류가 발생했습니다.");
			return "redirect:/user/loginView.do";
		}
	}

	// =========================
	// 네이버 콜백
	// =========================
	@RequestMapping(value = "/naver/callback.do", method = RequestMethod.GET)
	public String naverCallback(@RequestParam(value = "code", required = false) String code,
			@RequestParam(value = "state", required = false) String state,
			@RequestParam(value = "error", required = false) String error,
			HttpServletRequest req, RedirectAttributes ra) {

		if (error != null && !error.trim().isEmpty()) {
			ra.addFlashAttribute("errorMsg", "네이버 로그인이 취소되었습니다.");
			return "redirect:/user/loginView.do";
		}
		if (code == null || code.trim().isEmpty() || !verifyAndConsumeState(req, "NAVER", state)) {
			ra.addFlashAttribute("errorMsg", "보안 검증에 실패했습니다. 다시 시도해주세요.");
			return "redirect:/user/loginView.do";
		}

		try {
			UserVO loginUser = oauthService.loginWithNaver(code.trim(), state.trim(), req);
			return completeSocialLogin(loginUser, req, ra);
		} catch (RuntimeException re) {
			return handleOAuthError(re, "네이버", ra);
		} catch (Exception e) {
			e.printStackTrace();
			ra.addFlashAttribute("errorMsg", "네이버 로그인 처리 중 오류가 발생했습니다.");
			return "redirect:/user/loginView.do";
		}
	}

	private boolean isLoggedIn(HttpServletRequest req) {
		HttpSession session = req.getSession(false);
		return session != null && session.getAttribute(SessionConst.LOGIN_USER) != null;
	}

	private String prepareOAuthState(HttpServletRequest req, String provider, String returnUrl) {
		HttpSession session = req.getSession(true);
		String state = VerifyUtil.generateTokenRawHex(16);
		session.setAttribute(OAUTH_STATE_KEY, state);
		session.setAttribute(OAUTH_PROVIDER_KEY, provider);
		if (isSafeInternalUrl(returnUrl)) {
			session.setAttribute("RETURN_URL", returnUrl.trim());
		}
		return state;
	}

	private boolean verifyAndConsumeState(HttpServletRequest req, String expectedProvider, String incomingState) {
		HttpSession session = req.getSession(false);
		if (session == null) {
			return false;
		}
		String savedState = (String) session.getAttribute(OAUTH_STATE_KEY);
		String savedProvider = (String) session.getAttribute(OAUTH_PROVIDER_KEY);
		session.removeAttribute(OAUTH_STATE_KEY);
		session.removeAttribute(OAUTH_PROVIDER_KEY);

		if (savedState == null || incomingState == null || !expectedProvider.equals(savedProvider)) {
			return false;
		}
		return MessageDigest.isEqual(
				savedState.getBytes(StandardCharsets.UTF_8),
				incomingState.getBytes(StandardCharsets.UTF_8));
	}

	private String completeSocialLogin(UserVO loginUser, HttpServletRequest req, RedirectAttributes ra) {
		if (loginUser == null) {
			ra.addFlashAttribute("errorMsg", "간편 로그인에 실패했습니다. 다시 시도해주세요.");
			return "redirect:/user/loginView.do";
		}

		// 세션 고정 방어: RETURN_URL + PENDING_GAME_SCORE 백업 후 세션 재발급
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

		String ctx = req.getContextPath();
		if (sessionReturnUrl != null && ctx != null && !ctx.isEmpty() && sessionReturnUrl.startsWith(ctx + "/")) {
			sessionReturnUrl = sessionReturnUrl.substring(ctx.length());
		}
		if (isSafeInternalUrl(sessionReturnUrl)) {
			return "redirect:" + sessionReturnUrl.trim();
		}
		return "redirect:/main.do";
	}

	private String handleOAuthError(RuntimeException re, String label, RedirectAttributes ra) {
		String msg = re.getMessage();
		if ("ACCOUNT_LOCKED".equals(msg)) {
			ra.addFlashAttribute("errorMsg", "계정이 일시적으로 잠겨 있습니다. 잠시 후 다시 시도해주세요.");
		} else {
			ra.addFlashAttribute("errorMsg", label + " 로그인에 실패했습니다. 잠시 후 다시 시도해주세요.");
		}
		return "redirect:/user/loginView.do";
	}

	private boolean isSafeInternalUrl(String url) {
		if (url == null) {
			return false;
		}
		String trimmed = url.trim();
		if (trimmed.isEmpty()) {
			return false;
		}
		return trimmed.startsWith("/")
				&& !trimmed.startsWith("//")
				&& trimmed.indexOf('\\') == -1
				&& trimmed.indexOf('\r') == -1
				&& trimmed.indexOf('\n') == -1;
	}
}