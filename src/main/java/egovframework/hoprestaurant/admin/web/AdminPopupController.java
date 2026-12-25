package egovframework.hoprestaurant.admin.web;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.hoprestaurant.admin.service.SitePopupService;
import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.vo.SitePopupVO;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
@RequestMapping("/admin/popup")
public class AdminPopupController {

	@Resource(name = "sitePopupService")
	private SitePopupService sitePopupService;

	private String getAdminId(HttpServletRequest req) {
		HttpSession session = req.getSession(false);
		if (session == null) return null;
		Object obj = session.getAttribute(SessionConst.LOGIN_USER);
		if (!(obj instanceof UserVO)) return null;
		UserVO user = (UserVO) obj;
		if (!"ADMIN".equals(user.getRole())) return null;
		return user.getUserId();
	}

	@RequestMapping(value = "/list.do", method = RequestMethod.GET)
	public String list(Model model) throws Exception {
		model.addAttribute("list", sitePopupService.selectPopupList());

		LayoutUtil.apply(model, LayoutPage.ADMIN_POPUP_LIST);
		LayoutUtil.addAsset(model, null, "/js/admin/popup.js");
		return "layout/subLayout";
	}

	@RequestMapping(value = "/write.do", method = RequestMethod.GET)
	public String writeView(Model model) throws Exception {
		SitePopupVO vo = new SitePopupVO();
		vo.setActiveYn("Y");
		vo.setLinkTarget("SELF");
		vo.setSortNo(0);

		model.addAttribute("vo", vo);

		LayoutUtil.apply(model, LayoutPage.ADMIN_POPUP_WRITE);
		LayoutUtil.addAsset(model, null, "/js/admin/popup.js");
		return "layout/subLayout";
	}

	@RequestMapping(value = "/edit.do", method = RequestMethod.GET)
	public String editView(@RequestParam("id") Long id, Model model, RedirectAttributes ra) throws Exception {
		SitePopupVO vo = sitePopupService.selectPopupById(id);
		if (vo == null) {
			ra.addFlashAttribute("errorMsg", "존재하지 않는 팝업입니다.");
			return "redirect:/admin/popup/list.do";
		}

		model.addAttribute("vo", vo);

		LayoutUtil.apply(model, LayoutPage.ADMIN_POPUP_WRITE);
		LayoutUtil.addAsset(model, null, "/js/admin/popup.js");
		return "layout/subLayout";
	}

	@PostMapping("/save.do")
	public String save(@ModelAttribute("vo") SitePopupVO vo,
	                   @RequestParam(value = "popupImage", required = false) MultipartFile popupImage,
	                   HttpServletRequest req,
	                   RedirectAttributes ra) throws Exception {

		String adminId = getAdminId(req);
		if (adminId == null) {
			return "redirect:/user/loginView.do";
		}

		try {
			sitePopupService.savePopupWithImage(vo, adminId, popupImage);
			return "redirect:/admin/popup/list.do";
		} catch (IllegalArgumentException e) {
			ra.addFlashAttribute("errorMsg", e.getMessage());
			if (vo.getPopupId() != null) {
				return "redirect:/admin/popup/edit.do?id=" + vo.getPopupId();
			}
			return "redirect:/admin/popup/write.do";
		}
	}

	@PostMapping("/toggleActive.do")
	@ResponseBody
	public Map<String, Object> toggleActive(@RequestParam("popupId") Long popupId,
	                                        HttpServletRequest req) {
		Map<String, Object> res = new HashMap<String, Object>();
		String adminId = getAdminId(req);
		if (adminId == null) {
			res.put("ok", false);
			res.put("msg", "관리자 권한이 필요합니다.");
			return res;
		}

		try {
			String next = sitePopupService.toggleActiveYn(popupId, adminId);
			res.put("ok", true);
			res.put("activeYn", next);
		} catch (Exception e) {
			res.put("ok", false);
			res.put("msg", e.getMessage());
		}
		return res;
	}

	@PostMapping("/delete.do")
	public String delete(@RequestParam("id") Long id, HttpServletRequest req) throws Exception {
		String adminId = getAdminId(req);
		if (adminId == null) {
			return "redirect:/user/loginView.do";
		}
		sitePopupService.deletePopup(id, adminId);
		return "redirect:/admin/popup/list.do";
	}
}