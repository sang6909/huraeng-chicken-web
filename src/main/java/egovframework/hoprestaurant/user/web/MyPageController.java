package egovframework.hoprestaurant.user.web;

import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import egovframework.hoprestaurant.board.service.BoardService;
import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.user.service.MyPageService;
import egovframework.hoprestaurant.user.service.UserService;
import egovframework.hoprestaurant.vo.BoardPostVO;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
@RequestMapping("/mypage")
public class MyPageController {

	@Resource(name = "myPageService")
	private MyPageService myPageService;

	@Resource(name = "boardService")
	private BoardService boardService;

	// 마이페이지 메인 (내 정보)
	@RequestMapping(value = "/main.do", method = RequestMethod.GET)
	public String main(Model model, HttpServletRequest req) throws Exception {

		HttpSession session = req.getSession(false);
		UserVO loginUser = (session == null) ? null : (UserVO) session.getAttribute(SessionConst.LOGIN_USER);

		if (loginUser == null) {
			// RETURN_URL 저장하고 로그인으로
			req.getSession(true).setAttribute("RETURN_URL", req.getRequestURI());
			return "redirect:/login.do";
		}

		UserVO my = myPageService.selectMyInfo(loginUser.getUserId());
		String userId = loginUser.getUserId();
		// 최근 5건
		List<BoardPostVO> myQnaList = boardService.selectMyQnaRecentList(userId, 5);
		model.addAttribute("myQnaList", myQnaList);

		LayoutUtil.apply(model, LayoutPage.MYPAGE_MAIN); // 너 프로젝트에 맞게
		model.addAttribute("my", my);

		return "layout/subLayout";
	}

	// 비밀번호 변경
	@RequestMapping(value = "/password.do", method = RequestMethod.POST)
	public String changePassword(@RequestParam("currentPassword") String currentPassword,
			@RequestParam("newPassword") String newPassword, Model model, HttpServletRequest req) {

		HttpSession session = req.getSession(false);
		UserVO loginUser = (session == null) ? null : (UserVO) session.getAttribute(SessionConst.LOGIN_USER);

		if (loginUser == null) {
			req.getSession(true).setAttribute("RETURN_URL", req.getRequestURI());
			return "redirect:/login.do";
		}

		try {
			myPageService.changePassword(loginUser.getUserId(), currentPassword, newPassword);
			return "redirect:/mypage/main.do?msg=pwChanged";
		} catch (RuntimeException e) {
			LayoutUtil.apply(model, LayoutPage.MYPAGE_MAIN);
			model.addAttribute("errorMsg", e.getMessage());

			UserVO my = myPageService.selectMyInfo(loginUser.getUserId());
			model.addAttribute("my", my);
			return "layout/subLayout";
		}
	}

	// 회원 탈퇴(비활성화)
	@RequestMapping(value = "/withdraw.do", method = RequestMethod.POST)
	public String withdraw(@RequestParam("password") String password, HttpServletRequest req) {

		HttpSession session = req.getSession(false);
		UserVO loginUser = (session == null) ? null : (UserVO) session.getAttribute(SessionConst.LOGIN_USER);

		if (loginUser == null)
			return "redirect:/login.do";

		myPageService.withdraw(loginUser.getUserId(), password);

		// 세션 종료
		session.invalidate();
		return "redirect:/main.do?msg=withdrawn";
	}
}
