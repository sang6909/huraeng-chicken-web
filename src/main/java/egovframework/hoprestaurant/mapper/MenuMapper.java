package egovframework.hoprestaurant.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import egovframework.hoprestaurant.vo.MenuCategoryVO;
import egovframework.hoprestaurant.vo.MenuVO;

public interface MenuMapper {
	// 메뉴 리스트 (카테고리 + 검색어 필터)
	List<MenuVO> selectMenuList(
			@Param("categoryId") Long categoryId,
			@Param("keyword") String keyword);

	// 메인 미리보기(4개)
	List<MenuVO> selectMenuPreviewList(@Param("excludeSoldout") Boolean excludeSoldout);

	// 카테고리 탭 목록
	List<MenuCategoryVO> selectMenuCategoryList();
	
	// 자동완성 (최대 6건)
	List<MenuVO> selectMenuSuggestList(@Param("keyword") String keyword);
}