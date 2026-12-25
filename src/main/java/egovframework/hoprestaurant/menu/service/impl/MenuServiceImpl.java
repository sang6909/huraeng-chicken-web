package egovframework.hoprestaurant.menu.service.impl;

import java.util.List;
import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import egovframework.hoprestaurant.mapper.MenuMapper;
import egovframework.hoprestaurant.menu.service.MenuService;
import egovframework.hoprestaurant.vo.MenuCategoryVO;
import egovframework.hoprestaurant.vo.MenuVO;

@Service("menuService")
public class MenuServiceImpl implements MenuService {

	@Resource
	private MenuMapper menuMapper;

	@Override
	public List<MenuVO> selectMenuList() throws Exception {
		return selectMenuList(null, null);
	}

	@Override
	public List<MenuVO> selectMenuList(Long categoryId) throws Exception {
		return selectMenuList(categoryId, null);
	}

	@Override
	public List<MenuVO> selectMenuList(Long categoryId, String keyword) throws Exception {
		String escapedKeyword = escapeLikeKeyword(keyword);
		return menuMapper.selectMenuList(categoryId, escapedKeyword);
	}

	@Override
	public List<MenuVO> selectMenuPreviewList() throws Exception {
		return menuMapper.selectMenuPreviewList(true);
	}

	@Override
	public List<MenuCategoryVO> selectMenuCategoryList() throws Exception {
		return menuMapper.selectMenuCategoryList();
	}

	/**
	 * Oracle LIKE 와일드카드(%, _, \) 이스케이프 처리
	 */
	private String escapeLikeKeyword(String keyword) {
		if (keyword == null) {
			return null;
		}
		String trimmed = keyword.trim();
		if (trimmed.isEmpty()) {
			return null;
		}
		return trimmed
				.replace("\\", "\\\\")
				.replace("%", "\\%")
				.replace("_", "\\_");
	}
	
	@Override
	public List<MenuVO> selectMenuSuggestList(String keyword) throws Exception {
		String escapedKeyword = escapeLikeKeyword(keyword);
		if (escapedKeyword == null) {
			return java.util.Collections.emptyList();
		}
		return menuMapper.selectMenuSuggestList(escapedKeyword);
	}
}