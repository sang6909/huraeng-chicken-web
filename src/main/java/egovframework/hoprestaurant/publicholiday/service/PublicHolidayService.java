package egovframework.hoprestaurant.publicholiday.service;

import java.util.List;

import egovframework.hoprestaurant.vo.PublicHolidayVO;

public interface PublicHolidayService {

	/*
	 * ========================= 사용자/달력 표시용 =========================
	 */

	/** 월별 공휴일 yyyy-mm-dd 리스트 (달력 표시용) */
	List<String> selectPublicHolidayYmdListByMonth(String ym) throws Exception;

	/** 월별 공휴일 상세 */
	List<PublicHolidayVO> selectPublicHolidayListByMonth(String ym) throws Exception;

	/** 연도별 고정 공휴일 (정기휴무 생성용) */
	List<PublicHolidayVO> selectFixedPublicHolidayList(String year) throws Exception;

	/*
	 * ========================= 관리자 관리용 =========================
	 */

	/** 연도별 공휴일 리스트 (관리자 화면) */
	List<PublicHolidayVO> selectPublicHolidayListByYear(int year) throws Exception;

	/** 공휴일 등록 */
	void savePublicHoliday(String holiDate, String holiName, String isFixedYn, String adminId) throws Exception;

	/** 공휴일 사용여부 토글 */
	void toggleUseYn(Long holiId) throws Exception;

	/** 내년 생성(고정 공휴일 기반) */
	int generateNextYear(int year, String adminId) throws Exception;

	int syncFromApiByYear(int year, String regId) throws Exception;
}
