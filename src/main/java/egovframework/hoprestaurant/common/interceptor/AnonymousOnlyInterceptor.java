package egovframework.hoprestaurant.common.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import egovframework.hoprestaurant.common.constant.SessionConst;

public class AnonymousOnlyInterceptor extends HandlerInterceptorAdapter {

	private static final String RETURN_URL_KEY = "RETURN_URL";

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {

		HttpSession session = request.getSession(false);
		boolean loggedIn = (session != null && session.getAttribute(SessionConst.LOGIN_USER) != null);

		if (loggedIn) {
			// ✅ 이미 로그인 상태면: returnUrl 있으면 그쪽, 없으면 메인
			String returnUrl = (session != null) ? (String) session.getAttribute(RETURN_URL_KEY) : null;
			if (returnUrl != null && returnUrl.startsWith("/")) {
				session.removeAttribute(RETURN_URL_KEY);
				response.sendRedirect(request.getContextPath() + returnUrl);
			} else {
				response.sendRedirect(request.getContextPath() + "/main.do");
			}
			return false;
		}

		return true;
	}
}
