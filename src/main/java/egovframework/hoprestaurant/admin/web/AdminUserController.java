package egovframework.hoprestaurant.admin.web;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import egovframework.hoprestaurant.admin.service.AdminUserService;
import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.vo.AdminUserVO;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
@RequestMapping("/admin/user")
public class AdminUserController {

	@Resource(name = "adminUserService")
	private AdminUserService adminUserService;

	// 목록
	@RequestMapping("/list.do")
	public String list(@RequestParam(value = "q", required = false) String q,
			@RequestParam(value = "role", required = false) String role,
			@RequestParam(value = "useYn", required = false) String useYn,
			@RequestParam(value = "page", required = false) String pageStr, HttpSession session, Model model)
			throws Exception {

		// 1) 로그인 체크
		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		if (loginUser == null)
			return "redirect:/user/loginView.do?returnUrl=/admin/user/list.do";

		// 2) 관리자 권한 체크
		if (!"ADMIN".equals(loginUser.getRole()))
			return "redirect:/main.do";

		int page = 1;
		int size = 20;
		if (pageStr != null && pageStr.matches("\\d+"))
			page = Integer.parseInt(pageStr);

		Map<String, Object> param = new HashMap<String, Object>();
		param.put("q", q);
		param.put("role", role);
		param.put("useYn", useYn);
		param.put("page", page);
		param.put("size", size);

		int total = adminUserService.selectAdminUserCount(param);
		List<AdminUserVO> list = adminUserService.selectAdminUserList(param);

		int totalPage = (int) Math.ceil(total / (double) size);

		model.addAttribute("q", q);
		model.addAttribute("role", role);
		model.addAttribute("useYn", useYn);
		model.addAttribute("page", page);
		model.addAttribute("size", size);
		model.addAttribute("total", total);
		model.addAttribute("totalPage", totalPage);
		model.addAttribute("list", list);

		LayoutUtil.apply(model, LayoutPage.ADMIN_USER);
		return "layout/subLayout";
	}

	// 권한 변경
	@RequestMapping(value = "/updateRole.do", method = RequestMethod.POST)
	@ResponseBody
	public Map<String, Object> updateRole(@RequestParam("userId") String userId, @RequestParam("role") String role,
			HttpSession session) throws Exception {

		Map<String, Object> res = new HashMap<String, Object>();

		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		if (loginUser == null) {
			res.put("ok", false);
			res.put("msg", "로그인이 필요합니다.");
			return res;
		}
		if (!"ADMIN".equals(loginUser.getRole())) {
			res.put("ok", false);
			res.put("msg", "권한이 없습니다.");
			return res;
		}

		if (userId == null || userId.trim().equals("")) {
			res.put("ok", false);
			res.put("msg", "userId가 없습니다.");
			return res;
		}
		if (!"USER".equals(role) && !"ADMIN".equals(role)) {
			res.put("ok", false);
			res.put("msg", "role 값이 올바르지 않습니다.");
			return res;
		}

		// 자기 자신 권한 변경 방지(사고 방지)
		if (loginUser.getUserId() != null && loginUser.getUserId().equals(userId)) {
			res.put("ok", false);
			res.put("msg", "본인 권한은 변경할 수 없습니다.");
			return res;
		}

		adminUserService.updateUserRole(userId, role);

		res.put("ok", true);
		return res;
	}

	// 활성/비활성 변경
	@RequestMapping(value = "/updateUseYn.do", method = RequestMethod.POST)
	@ResponseBody
	public Map<String, Object> updateUseYn(@RequestParam("userId") String userId, @RequestParam("useYn") String useYn,
			HttpSession session) throws Exception {

		Map<String, Object> res = new HashMap<String, Object>();

		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		if (loginUser == null) {
			res.put("ok", false);
			res.put("msg", "로그인이 필요합니다.");
			return res;
		}
		if (!"ADMIN".equals(loginUser.getRole())) {
			res.put("ok", false);
			res.put("msg", "권한이 없습니다.");
			return res;
		}

		if (!"Y".equals(useYn) && !"N".equals(useYn)) {
			res.put("ok", false);
			res.put("msg", "useYn 값이 올바르지 않습니다.");
			return res;
		}

		// 본인 비활성 방지
		if (loginUser.getUserId() != null && loginUser.getUserId().equals(userId)) {
			res.put("ok", false);
			res.put("msg", "본인 계정은 비활성화할 수 없습니다.");
			return res;
		}

		adminUserService.updateUserUseYn(userId, useYn);

		res.put("ok", true);
		return res;
	}

	// 잠금 해제
	@RequestMapping(value = "/unlock.do", method = RequestMethod.POST)
	@ResponseBody
	public Map<String, Object> unlock(@RequestParam("userId") String userId, HttpSession session) throws Exception {

		Map<String, Object> res = new HashMap<String, Object>();

		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		if (loginUser == null) {
			res.put("ok", false);
			res.put("msg", "로그인이 필요합니다.");
			return res;
		}
		if (!"ADMIN".equals(loginUser.getRole())) {
			res.put("ok", false);
			res.put("msg", "권한이 없습니다.");
			return res;
		}

		adminUserService.unlockUser(userId);

		res.put("ok", true);
		return res;
	}
}
