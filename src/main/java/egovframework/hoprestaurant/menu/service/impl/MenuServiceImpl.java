package egovframework.hoprestaurant.menu.service.impl;

import java.util.List;
import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import egovframework.hoprestaurant.mapper.MenuMapper;
import egovframework.hoprestaurant.menu.service.MenuService;
import egovframework.hoprestaurant.vo.MenuCategoryVO;
import egovframework.hoprestaurant.vo.MenuVO;

@Service
public class MenuServiceImpl implements MenuService {

	@Resource
	private MenuMapper menuMapper;

	@Override
	public List<MenuVO> selectMenuList() throws Exception {
		// 전체
		return menuMapper.selectMenuList(null);
	}

	@Override
	public List<MenuVO> selectMenuList(Long categoryId) throws Exception {
		// 카테고리별
		return menuMapper.selectMenuList(categoryId);
	}

	@Override
	public List<MenuVO> selectMenuPreviewList() throws Exception {
		// 기본: 품절 제외하고 4개
		return menuMapper.selectMenuPreviewList(true);
	}

	@Override
	public List<MenuCategoryVO> selectMenuCategoryList() throws Exception {
		return menuMapper.selectMenuCategoryList();
	}
}