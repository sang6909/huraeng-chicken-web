package egovframework.hoprestaurant.menu.service;

import java.util.List;

import javax.annotation.Resource;

import egovframework.hoprestaurant.vo.MenuCategoryVO;
import egovframework.hoprestaurant.vo.MenuVO;

@Resource(name = "menuService")
public interface MenuService {
	// 기존 (전체)
	List<MenuVO> selectMenuList() throws Exception;

	// 추가 (카테고리 필터)
	List<MenuVO> selectMenuList(Long categoryId) throws Exception;

	// 메인 미리보기(4개)
	List<MenuVO> selectMenuPreviewList() throws Exception;

	// 추가 (카테고리 탭용)
	List<MenuCategoryVO> selectMenuCategoryList() throws Exception;
}