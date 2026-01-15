package egovframework.hoprestaurant.mapper;

import java.util.List;

import egovframework.hoprestaurant.vo.MenuCategoryVO;

public interface AdminCategoryMapper {
	List<MenuCategoryVO> selectCategoryList();

	MenuCategoryVO selectCategoryById(Long categoryId);

	int insertCategory(MenuCategoryVO vo);

	int updateCategory(MenuCategoryVO vo);

	int toggleUseYn(MenuCategoryVO vo);
}