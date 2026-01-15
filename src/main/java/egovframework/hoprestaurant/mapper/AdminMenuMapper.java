package egovframework.hoprestaurant.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import egovframework.hoprestaurant.vo.MenuVO;
import egovframework.hoprestaurant.vo.AdminStatVO;
import egovframework.hoprestaurant.vo.MenuCategoryVO;
import egovframework.hoprestaurant.vo.MenuSearchVO;

public interface AdminMenuMapper {
	List<MenuVO> selectMenuList(MenuSearchVO search);

	int selectMenuListCnt(MenuSearchVO search);

	MenuVO selectMenuById(Long menuId);

	int insertMenu(MenuVO vo);

	int updateMenu(MenuVO vo);

	int updateVisibleYn(@Param("menuId") Long menuId, @Param("visibleYn") String visibleYn);

	int updateSoldoutYn(@Param("menuId") Long menuId, @Param("soldoutYn") String soldoutYn);

	int updateSortNo(@Param("menuId") Long menuId, @Param("sortNo") int sortNo);

	int updateSignatureYn(@Param("menuId") Long menuId, @Param("signatureYn") String signatureYn,
			@Param("updAdminId") String updAdminId);

	int countSignatureMenu();

	List<MenuCategoryVO> selectCategoryListForSelect();

	AdminStatVO selectAdminStat();

}
