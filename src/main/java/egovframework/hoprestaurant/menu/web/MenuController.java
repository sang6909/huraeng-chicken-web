package egovframework.hoprestaurant.menu.web;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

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
	public String list(
			@RequestParam(value = "categoryId", required = false) Long categoryId,
			@RequestParam(value = "keyword", required = false) String keyword,
			@RequestParam(value = "focusMenuId", required = false) Long focusMenuId,
			Model model) throws Exception {

		String cleanKeyword = sanitizeKeyword(keyword);

		List<MenuCategoryVO> categoryList = menuService.selectMenuCategoryList();
		List<MenuVO> menuList = menuService.selectMenuList(categoryId, cleanKeyword);

		for (MenuVO m : menuList) {
			m.setImgViewUrl(Utils.buildMenuImageUrl(m.getImgPath()));
		}

		model.addAttribute("categoryList", categoryList);
		model.addAttribute("menuList", menuList);
		model.addAttribute("categoryId", categoryId);
		model.addAttribute("keyword", cleanKeyword);
		model.addAttribute("focusMenuId", focusMenuId);

		LayoutUtil.apply(model, LayoutPage.MENU_LIST);
		return "layout/subLayout";
	}

	private String sanitizeKeyword(String keyword) {
		if (keyword == null) {
			return null;
		}
		// 제어문자 제거 + 연속 공백 정리
		String cleaned = keyword.replaceAll("[\\p{Cntrl}]", "").replaceAll("\\s+", " ").trim();
		if (cleaned.isEmpty()) {
			return null;
		}
		return cleaned.length() > 50 ? cleaned.substring(0, 50) : cleaned;
	}
	
	@RequestMapping(value = "/menu/suggest.do", method = RequestMethod.GET, produces = "application/json; charset=UTF-8")
	@ResponseBody
	public List<Map<String, Object>> suggest(
			@RequestParam(value = "keyword", required = false) String keyword) throws Exception {

		String cleanKeyword = sanitizeKeyword(keyword);
		if (cleanKeyword == null) {
			return Collections.emptyList();
		}

		List<MenuVO> rows = menuService.selectMenuSuggestList(cleanKeyword);
		List<Map<String, Object>> result = new ArrayList <Map<String, Object>>(rows.size());

		for (MenuVO m : rows) {
			Map<String, Object> item = new LinkedHashMap<String, Object>();
			item.put("menuId", m.getMenuId());
			item.put("menuName", m.getMenuName());
			item.put("categoryName", m.getCategoryName());
			item.put("menuPrice", m.getMenuPrice());
			item.put("marketPriceYn", m.getMarketPriceYn());
			item.put("priceText", m.getPriceText());
			item.put("soldoutYn", m.getSoldoutYn());
			item.put("imgViewUrl", Utils.buildMenuImageUrl(m.getImgPath()));
			result.add(item);
		}
		return result;
	}
}