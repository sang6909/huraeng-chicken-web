package egovframework.hoprestaurant.menu.web;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.common.util.Utils;
import egovframework.hoprestaurant.menu.service.MenuService;
import egovframework.hoprestaurant.vo.MenuCategoryVO;
import egovframework.hoprestaurant.vo.MenuVO;

@Controller
public class MenuController {

	@Resource
	private MenuService menuService;

	@RequestMapping("/menu/list.do")
	public String list(@RequestParam(value = "categoryId", required = false) Long categoryId,
			@RequestParam(value = "focusMenuId", required = false) Long focusMenuId, Model model) throws Exception {

		// 카테고리 탭용
		List<MenuCategoryVO> categoryList = menuService.selectMenuCategoryList();

		// 메뉴 목록 (카테고리 필터 적용)
		List<MenuVO> menuList = menuService.selectMenuList(categoryId);

		for (MenuVO m : menuList) {
			String p = m.getImgPath();
			m.setImgViewUrl(Utils.buildMenuImageUrl(p));
		}

		model.addAttribute("categoryList", categoryList);
		model.addAttribute("menuList", menuList);

		// 👉 선택: JSP에서 param으로 읽어도 되지만, 명시적으로 내려줌
		model.addAttribute("focusMenuId", focusMenuId);

		LayoutUtil.apply(model, LayoutPage.MENU_LIST);
		return "layout/subLayout";
	}
}