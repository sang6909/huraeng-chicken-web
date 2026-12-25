package egovframework.hoprestaurant.admin.service;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import egovframework.hoprestaurant.vo.SitePopupVO;

public interface SitePopupService {

	/** 메인 LIVE 팝업 목록 (최대 5건, imgViewUrl 포함) */
	List<SitePopupVO> selectLivePopupList() throws Exception;

	/** 관리자 팝업 목록 (imgViewUrl 포함) */
	List<SitePopupVO> selectPopupList() throws Exception;

	/** 단건 조회 (imgViewUrl 포함) */
	SitePopupVO selectPopupById(Long popupId) throws Exception;

	/** 등록/수정 + 이미지 업로드 처리 */
	void savePopupWithImage(SitePopupVO vo, String adminId, MultipartFile popupImage) throws Exception;

	/** 활성/비활성 즉시 토글 (변경 후 값 반환: Y/N) */
	String toggleActiveYn(Long popupId, String adminId) throws Exception;

	/** 삭제(소프트) */
	void deletePopup(Long popupId, String adminId) throws Exception;
}