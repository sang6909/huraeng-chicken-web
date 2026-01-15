package egovframework.hoprestaurant.mapper;

import java.util.List;
import java.util.Map;

import egovframework.hoprestaurant.vo.HolidayVO;
import egovframework.rte.psl.dataaccess.mapper.Mapper;

@Mapper("holidayMapper")
public interface HolidayMapper {

	HolidayVO selectNextHoliday();

	List<String> selectHolidayYmdListByMonth(String ym);

	List<HolidayVO> selectHolidayListByMonth(String ym);

	String selectClosedYnByYmd(Map<String, Object> param);

	int disableHolidayByYmd(Map<String, Object> param);

	int upsertHolidayByYmd(Map<String, Object> param);

}