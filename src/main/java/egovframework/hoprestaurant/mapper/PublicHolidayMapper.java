package egovframework.hoprestaurant.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import egovframework.hoprestaurant.vo.PublicHolidayVO;
import egovframework.rte.psl.dataaccess.mapper.Mapper;

@Mapper("publicHolidayMapper")
public interface PublicHolidayMapper {

	/** 월별 공휴일 yyyy-mm-dd 리스트 (달력 표시용) */
	List<String> selectPublicHolidayYmdListByMonth(@Param("ym") String ym);

	/** 월별 공휴일 상세 리스트 */
	List<PublicHolidayVO> selectPublicHolidayListByMonth(@Param("ym") String ym);

	/** 연도별 고정 공휴일 조회 (IS_FIXED_YN='Y') */
	List<PublicHolidayVO> selectFixedPublicHolidayList(@Param("year") String year);

	List<PublicHolidayVO> selectPublicHolidayListByYear(int year);

	int insertPublicHoliday(Map<String, Object> param);

	int toggleUseYn(Long holiId);

	// (선택) 날짜 중복 체크용: 있으면 'Y'
	String existsByYmd(String holiDate);

	List<PublicHolidayVO> selectFixedPublicHolidayListByYear(Map<String, Object> param) throws Exception;

	int countByYmd(String ymd) throws Exception;

	String selectFixedYnByYmd(String ymd) throws Exception;

	int insertByYmd(PublicHolidayVO vo) throws Exception;

	int updateByYmd(PublicHolidayVO vo) throws Exception;
}
