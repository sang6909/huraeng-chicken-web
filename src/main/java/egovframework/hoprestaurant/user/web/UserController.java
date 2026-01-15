package egovframework.hoprestaurant.user.web;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.mapper.UserMapper;
import egovframework.hoprestaurant.user.service.UserService;
import egovframework.hoprestaurant.user.util.VerifyUtil;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
@RequestMapping("/user")
public class UserController {

	@Resource(name = "userService")
	private UserService userService;

	@Autowired
	private UserMapper userMapper;

	/*
	 * ========================= 회원가입 약관 동의 화면 =========================
	 */
	@RequestMapping(value = "/joinAgree.do", method = RequestMethod.GET)
	public String joinAgree(Model model) {
		LayoutUtil.apply(model, LayoutPage.USER_JOIN_AGREE);
		return "layout/subLayout";
	}

	/*
	 * ========================= 회원가입 약관 동의 처리 =========================
	 */
	@RequestMapping(value = "/joinAgree.do", method = RequestMethod.POST)
	public String joinAgreeSubmit(@RequestParam(value = "agreeTerms", required = false) String agreeTerms,
			@RequestParam(value = "agreePrivacy", required = false) String agreePrivacy, HttpSession session,
			Model model) {

		if (!"Y".equals(agreeTerms) || !"Y".equals(agreePrivacy)) {
			LayoutUtil.apply(model, LayoutPage.USER_JOIN_AGREE);
			model.addAttribute("errorMsg", "필수 약관에 동의해주세요.");
			return "layout/subLayout";
		}

		session.setAttribute("JOIN_AGREE_YN", "Y");
		return "redirect:/user/joinView.do";
	}

	/*
	 * ========================= 회원가입 화면 =========================
	 */
	@RequestMapping(value = "/joinView.do", method = RequestMethod.GET)
	public String joinView(HttpSession session, Model model) {

		// 약관 미동의 시 접근 차단
		if (!"Y".equals(session.getAttribute("JOIN_AGREE_YN"))) {
			return "redirect:/user/joinAgree.do";
		}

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

		LayoutUtil.apply(model, LayoutPage.USER_LOGIN);
		return "layout/subLayout";
	}

	// =========================
	// 가입 처리(POST)
	// =========================
	@RequestMapping(value = "/join.do", method = RequestMethod.POST)
	public String join(@ModelAttribute UserVO vo, Model model, HttpServletRequest req, HttpSession session) {

		try {
			userService.join(vo, req);
			if (session != null)
				session.removeAttribute("JOIN_AGREE_YN");
			LayoutUtil.apply(model, LayoutPage.USER_JOIN_SUCCESS);
			model.addAttribute("emailMasked", maskEmail(vo.getEmail()));
			model.addAttribute("email", vo.getEmail()); // 재발송용 hidden
			return "layout/subLayout";

		} catch (RuntimeException re) {

			LayoutUtil.apply(model, LayoutPage.USER_JOIN);
			model.addAttribute("form", vo);

			String msg = re.getMessage();

			if ("DUP_USERID".equals(msg)) {
				model.addAttribute("errorMsg", "이미 사용 중인 아이디입니다.");
			} else if ("DUP_EMAIL".equals(msg)) {
				model.addAttribute("errorMsg", "이미 사용 중인 이메일입니다.");
			} else if ("MAIL_SEND_FAILED".equals(msg)) {
				// 계정 생성/복구는 되었는데 메일만 실패했을 수 있음
				model.addAttribute("errorMsg", "인증 메일 발송에 실패했습니다. 잠시 후 재발송을 이용해주세요.");
				// 재발송을 위해 이메일을 내려줌(이미 success 화면에서도 쓰는 방식)
				model.addAttribute("email", vo.getEmail());
			} else {
				model.addAttribute("errorMsg", "가입 처리 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.");
			}

			// 보안상 비번은 내려주지 않기
			vo.setPassword(null);
			return "layout/subLayout";

		} catch (Exception e) {

			LayoutUtil.apply(model, LayoutPage.USER_JOIN);
			model.addAttribute("errorMsg", "가입 처리 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.");
			model.addAttribute("form", vo);

			vo.setPassword(null);
			return "layout/subLayout";
		}
	}

	// =========================
	// 이메일 인증 링크 클릭(GET)
	// /user/verifyEmail.do?token=...
	// =========================
	@RequestMapping(value = "/verifyEmail.do", method = RequestMethod.GET)
	public String verifyEmail(@RequestParam("token") String token, Model model) {
		boolean ok = false;
		try {
			ok = userService.verifyEmail(token);
		} catch (Exception e) {
			ok = false;
		}

		LayoutUtil.apply(model, LayoutPage.USER_VERIFY_RESULT);
		model.addAttribute("verified", ok ? "Y" : "N");
		return "layout/subLayout";
	}

	// =========================
	// 인증 메일 재발송(POST)
	// =========================
	@RequestMapping(value = "/resendVerify.do", method = RequestMethod.POST)
	public String resendVerify(@RequestParam("email") String email, Model model, HttpServletRequest req) {
		try {
			userService.resendVerify(email, req);
		} catch (Exception e) {
			// 보안상 실패/성공을 구분해서 노출하지 않음(항상 같은 메시지)
		}

		LayoutUtil.apply(model, LayoutPage.USER_JOIN_SUCCESS);
		model.addAttribute("emailMasked", maskEmail(email));
		model.addAttribute("email", email);
		model.addAttribute("resendMsg", "해당 이메일로 가입 정보가 존재하면 인증 메일을 발송했습니다.");
		return "layout/subLayout";
	}

	// =========================
	// 아이디 중복체크(JSON)
	// =========================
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
				// ✅ 탈퇴 ID 재사용 허용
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
				res.put("message", "아이디를 입력해주세요.");
			}

		} catch (Exception e) {
			res.put("available", false);
			res.put("status", "ERROR");
		}

		return res;
	}

	// =========================
	// 이메일 중복체크(JSON)
	// =========================
	@RequestMapping(value = "/checkEmail.do", method = RequestMethod.GET)
	@ResponseBody
	public Map<String, Object> checkEmail(@RequestParam("email") String email) {

		String normEmail = email == null ? null : email.trim().toLowerCase();
		String emailHash = VerifyUtil.sha256Hex(normEmail);

		String verifiedYn = userMapper.selectEmailVerifiedYnByEmailHash(emailHash);

		Map<String, Object> res = new HashMap<String, Object>();
		if (verifiedYn == null) {
			res.put("available", true);
			return res;
		}

		res.put("available", false);
		res.put("reason", "Y".equals(verifiedYn) ? "VERIFIED" : "UNVERIFIED");
		return res;
	}

	// =========================
	// Util
	// =========================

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

	// 로그인 처리
	@RequestMapping(value = "/login.do", method = RequestMethod.POST)
	public String login(@RequestParam("userId") String userId, @RequestParam("password") String password, Model model,
			HttpServletRequest req) {

		try {
			UserVO loginUser = userService.login(userId, password, req);

			if (loginUser == null) {
				LayoutUtil.apply(model, LayoutPage.USER_LOGIN);
				model.addAttribute("errorMsg", "아이디 또는 비밀번호가 올바르지 않습니다.");
				model.addAttribute("userId", userId);
				return "layout/subLayout";
			}

			// 세션 저장 (키 통일 OK)
			HttpSession session = req.getSession(true);
			session.setAttribute(SessionConst.LOGIN_USER, loginUser);

			// returnUrl 꺼내기
			String returnUrl = (String) session.getAttribute("RETURN_URL");
			session.removeAttribute("RETURN_URL"); // 1회성

			// 혹시 returnUrl에 컨텍스트(/hoprestaurant)가 붙어 저장됐으면 제거
			String ctx = req.getContextPath(); // 예: /hoprestaurant
			if (returnUrl != null && returnUrl.startsWith(ctx + "/")) {
				returnUrl = returnUrl.substring(ctx.length()); // 예: /mypage/main.do
			}

			// 앱 내부 경로만 허용 → redirect는 contextPath 붙이지 말 것!
			if (returnUrl != null && returnUrl.startsWith("/")) {
				return "redirect:" + returnUrl;
			}

			// 기본 메인
			return "redirect:/main.do";

		} catch (RuntimeException re) {
			LayoutUtil.apply(model, LayoutPage.USER_LOGIN);
			model.addAttribute("userId", userId);

			if ("EMAIL_NOT_VERIFIED".equals(re.getMessage())) {
				model.addAttribute("errorMsg", "이메일 인증이 완료되지 않았습니다. 인증 후 로그인해주세요.");
			} else if ("ACCOUNT_LOCKED".equals(re.getMessage())) {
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
		Map<String, Object> res = new HashMap<>();
		try {
			userService.resendVerifyEmailPending(req);
			res.put("ok", true);
			res.put("msg", "인증 메일을 다시 발송했습니다. 이메일을 확인해주세요.");
			return res;
		} catch (RuntimeException re) {
			res.put("ok", false);
			String m = re.getMessage();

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
				res.put("errorSec", sec);
				res.put("errorMsg", sec + "초 후에 다시 시도해주세요.");
				return res;
			}
			if ("MAIL_SEND_FAILED".equals(m)) {
				res.put("errorMsg", "메일 발송에 실패했습니다. 잠시 후 다시 시도해주세요.");
				return res;
			}
			if ("NO_PENDING".equals(m)) {
				res.put("errorMsg", "재전송 대상이 없습니다. 다시 로그인 시도 후 이용해주세요.");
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

		// 🔥 존재 여부와 상관없이 동일 처리
		userService.sendPasswordReset(email, req);

		LayoutUtil.apply(model, LayoutPage.USER_FIND_PW_RESULT);
		model.addAttribute("msg", "입력하신 이메일로 비밀번호 재설정 안내를 발송했습니다.");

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
		model.addAttribute("token", token); // POST로 다시 보낼 원문 토큰
		return "layout/subLayout";
	}

	@RequestMapping(value = "/resetPw.do", method = RequestMethod.POST)
	public String resetPw(@RequestParam("token") String token, @RequestParam("password") String password,
			@RequestParam("password2") String password2, Model model) {

		// 1) 비번 확인 일치 체크
		if (password == null || password2 == null || !password.equals(password2)) {
			LayoutUtil.apply(model, LayoutPage.USER_RESET_PW);
			model.addAttribute("token", token);
			model.addAttribute("errorMsg", "비밀번호가 일치하지 않습니다.");
			return "layout/subLayout";
		}

		try {
			// 2) 서비스에서 토큰 재검증 + 변경 + 토큰 삭제
			userService.resetPassword(token, password);

			// 3) 성공 화면
			LayoutUtil.apply(model, LayoutPage.USER_RESET_PW_SUCCESS);
			model.addAttribute("msg", "비밀번호가 변경되었습니다. 새 비밀번호로 로그인해주세요.");
			return "layout/subLayout";

		} catch (RuntimeException re) {

			if ("PW_WEAK".equals(re.getMessage())) {
				LayoutUtil.apply(model, LayoutPage.USER_RESET_PW);
				model.addAttribute("token", token);
				model.addAttribute("errorMsg", "비밀번호는 8자 이상으로 설정해주세요.");
				return "layout/subLayout";
			}

			// 만료/유효하지 않음 → 에러 페이지로
			LayoutUtil.apply(model, LayoutPage.USER_RESET_PW_ERROR);
			model.addAttribute("errorMsg", "유효하지 않거나 만료된 링크입니다.");
			return "layout/subLayout";
		}
	}

	@RequestMapping("/findIdView.do")
	public String findIdView(Model model) {
		LayoutUtil.apply(model, LayoutPage.USER_FIND_ID);
		return "layout/subLayout";
	}

	// 아이디찾기
	@RequestMapping("/findId.do")
	public String findId(@RequestParam("email") String email, HttpServletRequest req, RedirectAttributes ra) {

		try {
			userService.findIdByEmail(email, req);

			ra.addFlashAttribute("okMsg", "입력하신 이메일로 아이디 안내 메일을 발송했습니다.");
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
				// 존재여부 숨기기 원칙이면 사실 여기서도 okMsg로 통일해도 됨
				ra.addFlashAttribute("errorMsg", "처리 중 오류가 발생했습니다. 잠시 후 다시 시도해주세요.");
			}

			return "redirect:/user/findIdView.do";
		}
	}
}
