package egovframework.hoprestaurant.common.interceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import egovframework.hoprestaurant.user.util.VerifyUtil;

public class CsrfInterceptor extends HandlerInterceptorAdapter {

	public static final String SESSION_KEY = "CSRF_TOKEN";
	public static final String PARAM_NAME = "_csrf";
	public static final String HEADER_NAME = "X-CSRF-TOKEN";

	@Override
	public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
		String method = req.getMethod();

		// 조회성 메서드: 세션에 CSRF 토큰 보장
		if ("GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method)
				|| "OPTIONS".equalsIgnoreCase(method) || "TRACE".equalsIgnoreCase(method)) {
			ensureToken(req.getSession(true));
			return true;
		}

		// 변경성 메서드(POST 등): 토큰 검증
		HttpSession session = req.getSession(false);
		String expected = (session == null) ? null : (String) session.getAttribute(SESSION_KEY);

		String actual = req.getHeader(HEADER_NAME);
		if (actual == null || actual.trim().isEmpty()) {
			actual = req.getParameter(PARAM_NAME);
		}

		if (!isValidToken(expected, actual)) {
			if (isAjaxRequest(req)) {
				res.setStatus(HttpServletResponse.SC_FORBIDDEN);
				res.setContentType("application/json; charset=UTF-8");
				res.getWriter().write("{\"ok\":false,\"msg\":\"보안 토큰이 만료되었습니다. 새로고침 후 다시 시도해주세요.\"}");
			} else {
				res.sendError(HttpServletResponse.SC_FORBIDDEN);
			}
			return false;
		}

		return true;
	}

	@Override
	public void postHandle(HttpServletRequest req, HttpServletResponse res, Object handler, ModelAndView mav)
			throws Exception {
		// 로그인/가입 직후 session.invalidate() 후 forward되는 화면에도 새 토큰 보장
		HttpSession session = req.getSession(false);
		if (session != null) {
			ensureToken(session);
		}
	}

	private void ensureToken(HttpSession session) {
		Object cur = session.getAttribute(SESSION_KEY);
		if (!(cur instanceof String) || ((String) cur).trim().isEmpty()) {
			session.setAttribute(SESSION_KEY, VerifyUtil.generateTokenRawHex(32));
		}
	}

	private boolean isValidToken(String expected, String actual) {
		if (expected == null || actual == null) {
			return false;
		}
		String exp = expected.trim();
		String act = actual.trim();
		if (exp.isEmpty() || act.isEmpty()) {
			return false;
		}
		return MessageDigest.isEqual(exp.getBytes(StandardCharsets.UTF_8), act.getBytes(StandardCharsets.UTF_8));
	}

	private boolean isAjaxRequest(HttpServletRequest req) {
		String xrw = req.getHeader("X-Requested-With");
		if ("XMLHttpRequest".equalsIgnoreCase(xrw)) {
			return true;
		}
		String accept = req.getHeader("Accept");
		return accept != null && accept.toLowerCase().contains("application/json");
	}
}