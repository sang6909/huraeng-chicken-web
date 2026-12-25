package egovframework.hoprestaurant.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import egovframework.hoprestaurant.vo.SitePopupVO;

public interface SitePopupMapper {

	/** 메인 노출용 LIVE 팝업 목록 (최대 5건) */
	List<SitePopupVO> selectLivePopupList();

	/** 관리자 목록 */
	List<SitePopupVO> selectPopupList();

	/** 단건 조회 */
	SitePopupVO selectPopupById(Long popupId);

	/** 등록 */
	int insertPopup(SitePopupVO vo);

	/** 수정 */
	int updatePopup(SitePopupVO vo);

	/** 활성/비활성 즉시 토글 */
	int updateActiveYn(@Param("popupId") Long popupId,
	                   @Param("activeYn") String activeYn,
	                   @Param("updAdminId") String updAdminId);

	/** 삭제(소프트) */
	int deletePopup(@Param("popupId") Long popupId,
	                @Param("updAdminId") String updAdminId);
}