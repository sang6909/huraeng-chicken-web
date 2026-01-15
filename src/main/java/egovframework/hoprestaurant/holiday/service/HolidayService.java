package egovframework.hoprestaurant.holiday.service;

import java.util.List;

import egovframework.hoprestaurant.vo.HolidayVO;
import egovframework.hoprestaurant.vo.UserVO;

public interface HolidayService {

	// 달력 표시용 (YYYY-MM)
	List<String> selectHolidayYmdListByMonth(String ym) throws Exception;

	// 리스트 표시용 (YYYY-MM)
	List<HolidayVO> selectHolidayListByMonth(String ym) throws Exception;

	// 휴무 등록/재활성 (YYYY-MM-DD)
	void upsertHolidayByYmd(String ymd, String holidayType, String title, String memo, String adminId) throws Exception;

	// 휴무 해제 (YYYY-MM-DD)
	void disableHolidayByYmd(String ymd, String adminId) throws Exception;

	// (선택) 해당 날짜 휴무 여부
	String selectClosedYnByYmd(String ymd) throws Exception;

	boolean toggleClosedByYmd(String ymd, String holidayType, String title, String memo, String adminId)
			throws Exception;

}
