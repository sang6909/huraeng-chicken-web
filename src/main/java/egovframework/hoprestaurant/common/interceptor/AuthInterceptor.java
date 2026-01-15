package egovframework.hoprestaurant.common.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import egovframework.hoprestaurant.common.constant.SessionConst;

public class AuthInterceptor extends HandlerInterceptorAdapter {

	// 세션에 저장할 returnUrl 키
	private static final String RETURN_URL_KEY = "RETURN_URL";

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {

		HttpSession session = request.getSession(false);
		boolean loggedIn = (session != null && session.getAttribute(SessionConst.LOGIN_USER) != null);

		if (loggedIn) {
			return true;
		}

		// ✅ 로그인 안 한 상태면: 원래 가려던 URL 저장 (GET만 저장 추천)
		if ("GET".equalsIgnoreCase(request.getMethod())) {
			String ctx = request.getContextPath();
			String uri = request.getRequestURI(); // 예: /hoprestaurant/mypage/main.do
			String query = request.getQueryString(); // 예: page=2

			// ctx 포함된 uri → ctx 제거해서 "컨텍스트 내부 경로"만 저장
			String path = uri.substring(ctx.length()); // 예: /mypage/main.do

			String returnUrl = path + (query != null ? "?" + query : "");

			// 세션이 없었을 수도 있으니 새로 만들어서 저장
			HttpSession newSession = request.getSession(true);
			newSession.setAttribute(RETURN_URL_KEY, returnUrl);
		}

		// 로그인 페이지로 이동
		response.sendRedirect(request.getContextPath() + "/user/loginView.do");
		return false;
	}
}
