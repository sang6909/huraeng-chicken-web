package egovframework.hoprestaurant.admin.service;

import java.util.List;

import egovframework.hoprestaurant.vo.MenuCategoryVO;

public interface AdminCategoryService {
	List<MenuCategoryVO> selectCategoryList();

	void saveCategory(MenuCategoryVO vo, String adminId);

	void toggleUse(Long categoryId, String useYn, String adminId);

}