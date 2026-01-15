package egovframework.hoprestaurant.common.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.vo.UserVO;

public class AdminInterceptor extends HandlerInterceptorAdapter {

	private String loginUrl = "/user/loginView.do";

	@Override
	public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {

		// 세션 없음
		if (req.getSession(false) == null) {
			res.sendRedirect(req.getContextPath() + "/user/loginView.do");
			return false;
		}

		Object obj = req.getSession(false).getAttribute(SessionConst.LOGIN_USER);
		if (!(obj instanceof UserVO)) {
			res.sendRedirect(req.getContextPath() + "/user/loginView.do");
			return false;
		}

		UserVO u = (UserVO) obj;

		// 탈퇴/비활성
		if (!"Y".equals(u.getUseYn())) {
			req.getSession().invalidate();
			res.sendRedirect(req.getContextPath() + "/user/loginView.do");
			return false;
		}

		// 관리자 권한
		if (!"ADMIN".equals(u.getRole())) {
			res.sendError(HttpServletResponse.SC_FORBIDDEN);
			return false;
		}

		return true;
	}
}
