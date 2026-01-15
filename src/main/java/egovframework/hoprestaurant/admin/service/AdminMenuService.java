package egovframework.hoprestaurant.admin.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import egovframework.hoprestaurant.vo.AdminStatVO;
import egovframework.hoprestaurant.vo.MenuCategoryVO;
import egovframework.hoprestaurant.vo.MenuSearchVO;
import egovframework.hoprestaurant.vo.MenuVO;

public interface AdminMenuService {
	// 목록 + 페이징
	List<MenuVO> selectMenuList(MenuSearchVO search) throws Exception;

	int selectMenuListCnt(MenuSearchVO search) throws Exception;

	// 단건(수정 폼)
	MenuVO selectMenuById(Long menuId) throws Exception;

	// 저장(등록/수정)
	void saveMenu(MenuVO vo) throws Exception;

	// 토글/정렬(Ajax용)
	int updateVisibleYn(Long menuId, String useYn) throws Exception;

	int updateSoldoutYn(Long menuId, String soldoutYn) throws Exception;

	int updateSortNo(Long menuId, int sortNo) throws Exception;

	// 폼 셀렉트용(사용중 카테고리만)
	List<MenuCategoryVO> selectCategoryListForSelect() throws Exception;

	AdminStatVO selectAdminStat() throws Exception;

	int countSignatureMenu() throws Exception;

	void updateSignatureYn(Long menuId, String signatureYn, String updAdminId) throws Exception;

	void saveMenuWithImage(MenuVO vo, String adminId, String deleteMenuImg, MultipartFile menuImage) throws Exception;

}
