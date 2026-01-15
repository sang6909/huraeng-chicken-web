package egovframework.hoprestaurant.main.web;

import java.net.URLEncoder;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import egovframework.hoprestaurant.admin.service.SiteBannerService;
import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.common.util.Utils;
import egovframework.hoprestaurant.menu.service.MenuService;
import egovframework.hoprestaurant.vo.MenuVO;
import egovframework.hoprestaurant.vo.SiteBannerVO;

@Controller
public class MainController {

	@Autowired
	private MenuService menuService;

	@Autowired
	private SiteBannerService siteBannerService;

	@RequestMapping("/main.do")
	public String main(Model model) throws Exception {

		// 전체 메뉴
		List<MenuVO> menuPreviewList = menuService.selectMenuPreviewList();
		model.addAttribute("menuPreviewList", menuPreviewList);

		for (MenuVO m : menuPreviewList) {
			String p = m.getImgPath();
			m.setImgViewUrl(Utils.buildMenuImageUrl(p));
		}

		SiteBannerVO liveBanner = siteBannerService.selectLiveBanner();
		model.addAttribute("liveBanner", liveBanner);

		String query = "후랭크치킨 인천 남동구 담방로21번길";

		model.addAttribute("kakaoSearchUrl", "https://map.kakao.com/link/search/" + URLEncoder.encode(query, "UTF-8"));

		model.addAttribute("naverSearchUrl", "https://map.naver.com/v5/search/" + URLEncoder.encode(query, "UTF-8"));

		LayoutUtil.apply(model, LayoutPage.MAIN);
		return "layout/mainLayout";
	}
}