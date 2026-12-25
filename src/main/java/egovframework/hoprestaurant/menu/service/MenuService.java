package egovframework.hoprestaurant.menu.service;

import java.util.List;

import javax.annotation.Resource;

import egovframework.hoprestaurant.vo.MenuCategoryVO;
import egovframework.hoprestaurant.vo.MenuVO;

@Resource(name = "menuService")
public interface MenuService {
	List<MenuVO> selectMenuList() throws Exception;

	List<MenuVO> selectMenuList(Long categoryId) throws Exception;

	// 추가 (카테고리 + 검색어)
	List<MenuVO> selectMenuList(Long categoryId, String keyword) throws Exception;

	List<MenuVO> selectMenuPreviewList() throws Exception;

	List<MenuCategoryVO> selectMenuCategoryList() throws Exception;
	
	List<MenuVO> selectMenuSuggestList(String keyword) throws Exception;
}