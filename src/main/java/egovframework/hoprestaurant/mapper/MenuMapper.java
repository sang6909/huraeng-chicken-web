package egovframework.hoprestaurant.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import egovframework.hoprestaurant.vo.MenuCategoryVO;
import egovframework.hoprestaurant.vo.MenuVO;

public interface MenuMapper {
	// ✅ 메뉴 리스트(카테고리 필터 가능)
	List<MenuVO> selectMenuList(@Param("categoryId") Long categoryId);

	// 메인 미리보기(4개)
	List<MenuVO> selectMenuPreviewList(@Param("excludeSoldout") Boolean excludeSoldout);

	// ✅ 카테고리 탭 목록
	List<MenuCategoryVO> selectMenuCategoryList();
}