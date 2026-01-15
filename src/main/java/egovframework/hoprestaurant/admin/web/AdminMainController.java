package egovframework.hoprestaurant.admin.web;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import egovframework.hoprestaurant.admin.service.AdminMenuService;
import egovframework.hoprestaurant.admin.service.SiteBannerService;
import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.vo.SiteBannerVO;

@Controller
@RequestMapping("/admin")
public class AdminMainController {

	@Resource(name = "adminMenuService")
	private AdminMenuService adminMenuService;

	@Resource(name = "siteBannerService")
	private SiteBannerService siteBannerService;

	@RequestMapping("/main.do")
	public String main(Model model) {

		try {
			model.addAttribute("adminStat", adminMenuService.selectAdminStat());
			model.addAttribute("topNotice", siteBannerService.selectLiveBanner());
		} catch (Exception e) {
			model.addAttribute("adminStat", null);
			model.addAttribute("topNotice", null);
		}

		LayoutUtil.apply(model, LayoutPage.ADMIN_MAIN);
		return "layout/subLayout";
	}
}
