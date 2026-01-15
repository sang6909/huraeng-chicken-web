package egovframework.hoprestaurant.common.advice;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import egovframework.hoprestaurant.menu.service.MenuService;
import egovframework.hoprestaurant.vo.MenuCategoryVO;

@ControllerAdvice
public class GlobalHeaderAdvice {

	@Autowired
	private MenuService menuService;

	/**
	 * 헤더에서 사용하는 메뉴 카테고리 (PC / 모바일 공통)
	 */
	@ModelAttribute("categoryList")
	public List<MenuCategoryVO> categoryList() throws Exception {
		return menuService.selectMenuCategoryList();
	}
}
