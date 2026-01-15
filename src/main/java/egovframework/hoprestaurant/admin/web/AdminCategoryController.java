package egovframework.hoprestaurant.admin.web;

import java.util.List;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import egovframework.hoprestaurant.admin.service.AdminCategoryService;
import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.vo.MenuCategoryVO;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
@RequestMapping("/admin/category")
public class AdminCategoryController {

	@Resource(name = "adminCategoryService")
	private AdminCategoryService adminCategoryService;

	@RequestMapping(value = "/list.do", method = RequestMethod.GET)
	public String list(Model model) {
		List<MenuCategoryVO> list = adminCategoryService.selectCategoryList();
		model.addAttribute("list", list);

		LayoutUtil.apply(model, LayoutPage.ADMIN_CATEGORY_LIST);

		LayoutUtil.addAsset(model, "/css/admin/category.css", "/js/admin/category.js");

		return "layout/subLayout"; // /WEB-INF/jsp/admin/category/list.jsp
	}

	@RequestMapping(value = "/save.do", method = RequestMethod.POST)
	public String save(MenuCategoryVO vo, HttpServletRequest req) {

		HttpSession session = req.getSession();
		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);

		if (loginUser == null) {
			throw new IllegalStateException("로그인이 필요합니다.");
		}

		if (!"ADMIN".equals(loginUser.getRole())) {
			throw new IllegalStateException("관리자 권한이 없습니다.");
		}

		String adminId = loginUser.getUserId();

		adminCategoryService.saveCategory(vo, adminId);
		return "redirect:/admin/category/list.do";
	}

	@ResponseBody
	@RequestMapping(value = "/toggleUse.do", method = RequestMethod.POST)
	public java.util.Map toggleUse(@RequestParam("categoryId") Long categoryId, @RequestParam("useYn") String useYn,
			HttpServletRequest req) {

		HttpSession session = req.getSession();
		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);

		if (loginUser == null) {
			throw new IllegalStateException("로그인이 필요합니다.");
		}

		if (!"ADMIN".equals(loginUser.getRole())) {
			throw new IllegalStateException("관리자 권한이 없습니다.");
		}

		String adminId = loginUser.getUserId();

		adminCategoryService.toggleUse(categoryId, useYn, adminId);

		java.util.Map m = new java.util.HashMap();
		m.put("ok", Boolean.TRUE);
		return m;
	}

}
