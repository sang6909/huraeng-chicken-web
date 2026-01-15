package egovframework.hoprestaurant.policy.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.util.LayoutUtil;

@Controller
@RequestMapping("/policy")
public class PolicyController {

	@RequestMapping("/terms.do")
	public String terms(Model model) {
		LayoutUtil.apply(model, LayoutPage.POLICY_TERMS);
		return "layout/subLayout";
	}

	@RequestMapping("/privacy.do")
	public String privacy(Model model) {
		LayoutUtil.apply(model, LayoutPage.POLICY_PRIVACY);
		return "layout/subLayout";
	}
}