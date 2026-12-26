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
import egovframework.hoprestaurant.event.service.GameScoreService;
import egovframework.hoprestaurant.user.service.MyPageService;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
@RequestMapping("/mypage")
public class MyPageController {

	@Resource(name = "myPageService")
	private MyPageService myPageService;

	@Resource(name = "boardService")
	private BoardService boardService;

	@Resource(name = "gameScoreService")
	private GameScoreService gameScoreService;

	// 마이페이지 메인 (내 정보)
	@RequestMapping(value = "/main.do", method = RequestMethod.GET)
	@SuppressWarnings("rawtypes")
	public String main(Model model, HttpServletRequest req) throws Exception {

		HttpSession session = req.getSession(false);
		UserVO loginUser = (session == null) ? null : (UserVO) session.getAttribute(SessionConst.LOGIN_USER);

		if (loginUser == null) {
			return "redirect:/user/loginView.do";
		}

		UserVO my = myPageService.selectMyInfo(loginUser.getUserId());
		if (my == null || !"Y".equals(my.getUseYn())) {
			session.invalidate();
			return "redirect:/user/loginView.do";
		}

		if (my.getEmailVerifiedYn() != null && !my.getEmailVerifiedYn().equals(loginUser.getEmailVerifiedYn())) {
			loginUser.setEmailVerifiedYn(my.getEmailVerifiedYn());
			session.setAttribute(SessionConst.LOGIN_USER, loginUser);
		}

		List myQnaList = boardService.selectMyQnaRecentList(loginUser.getUserId(), 5);
		model.addAttribute("myQnaList", myQnaList);
		model.addAttribute("myGameRank", gameScoreService.selectMyRankInfo(loginUser.getUserId()));
		model.addAttribute("my", my);

		LayoutUtil.apply(model, LayoutPage.MYPAGE_MAIN);
		return "layout/subLayout";
	}

	// 비밀번호 변경
	@RequestMapping(value = "/password.do", method = RequestMethod.POST)
	public String changePassword(@RequestParam("currentPassword") String currentPassword,
			@RequestParam("newPassword") String newPassword,
			@RequestParam(value = "newPassword2", required = false) String newPassword2,
			Model model,
			HttpServletRequest req) {

		HttpSession session = req.getSession(false);
		UserVO loginUser = (session == null) ? null : (UserVO) session.getAttribute(SessionConst.LOGIN_USER);

		if (loginUser == null) {
			return "redirect:/user/loginView.do";
		}

		try {
			if (newPassword == null || newPassword.length() < 8 || newPassword.length() > 50
					|| newPassword.matches(".*\\s+.*")) {
				throw new RuntimeException("새 비밀번호는 공백 없이 8~50자로 입력해주세요.");
			}
			if (newPassword2 != null && !newPassword.equals(newPassword2)) {
				throw new RuntimeException("새 비밀번호가 일치하지 않습니다.");
			}
			myPageService.changePassword(loginUser.getUserId(), currentPassword, newPassword);
			return "redirect:/mypage/main.do?msg=pwChanged";
		} catch (RuntimeException e) {
			return renderMyPageWithError(model, loginUser.getUserId(), e.getMessage());
		}
	}

	// 회원 탈퇴(비활성화) - 일반 회원은 비밀번호 확인, 소셜 회원은 비밀번호 없이 확인
	@RequestMapping(value = "/withdraw.do", method = RequestMethod.POST)
	public String withdraw(@RequestParam(value = "password", required = false) String password,
			Model model,
			HttpServletRequest req) {

		HttpSession session = req.getSession(false);
		UserVO loginUser = (session == null) ? null : (UserVO) session.getAttribute(SessionConst.LOGIN_USER);

		if (loginUser == null) {
			return "redirect:/user/loginView.do";
		}

		try {
			myPageService.withdraw(loginUser.getUserId(), password);
			session.invalidate();
			return "redirect:/main.do?msg=withdrawn";
		} catch (RuntimeException e) {
			return renderMyPageWithError(model, loginUser.getUserId(), e.getMessage());
		}
	}

	private String renderMyPageWithError(Model model, String userId, String errorMsg) {
		LayoutUtil.apply(model, LayoutPage.MYPAGE_MAIN);
		model.addAttribute("errorMsg", errorMsg);
		model.addAttribute("my", myPageService.selectMyInfo(userId));
		model.addAttribute("myGameRank", gameScoreService.selectMyRankInfo(userId));
		try {
			model.addAttribute("myQnaList", boardService.selectMyQnaRecentList(userId, 5));
		} catch (Exception ignore) {
		}
		return "layout/subLayout";
	}
}