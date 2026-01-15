package egovframework.hoprestaurant.common.util;

import org.springframework.ui.Model;
import egovframework.hoprestaurant.common.constant.LayoutPage;

public class LayoutUtil {

	private LayoutUtil() {
	}

	public static void apply(Model model, LayoutPage page) {
		model.addAttribute("pageTitle", page.getTitle());
		model.addAttribute("pageType", page.getPageType());
		model.addAttribute("contentPage", page.getContentPage());
		model.addAttribute("pageCss", page.getPageCss());
		model.addAttribute("pageJs", page.getPageJs());
	}

	public static void addAsset(Model model, String extraCss, String extraJs) {
		if (extraCss != null && extraCss.length() > 0)
			model.addAttribute("extraCss", extraCss);
		if (extraJs != null && extraJs.length() > 0)
			model.addAttribute("extraJs", extraJs);
	}
}
