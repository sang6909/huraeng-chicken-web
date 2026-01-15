package egovframework.hoprestaurant.holiday.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import egovframework.hoprestaurant.holiday.service.HolidayService;
import egovframework.hoprestaurant.mapper.HolidayMapper;
import egovframework.hoprestaurant.vo.HolidayVO;
import egovframework.hoprestaurant.vo.UserVO;

@Service("holidayService")
public class HolidayServiceImpl implements HolidayService {

	@Resource(name = "holidayMapper")
	private HolidayMapper holidayMapper;

	@Override
	public List<String> selectHolidayYmdListByMonth(String ym) throws Exception {
		return holidayMapper.selectHolidayYmdListByMonth(ym);
	}

	@Override
	public List<HolidayVO> selectHolidayListByMonth(String ym) throws Exception {
		return holidayMapper.selectHolidayListByMonth(ym);
	}

	@Override
	public void upsertHolidayByYmd(String ymd, String holidayType, String title, String memo, String adminId)
			throws Exception {
		Map<String, Object> p = new HashMap<String, Object>();
		p.put("ymd", ymd);
		p.put("holidayType", holidayType);
		p.put("title", title);
		p.put("memo", memo);
		p.put("adminId", adminId);

		holidayMapper.upsertHolidayByYmd(p);
	}

	@Override
	public void disableHolidayByYmd(String ymd, String adminId) throws Exception {
		Map<String, Object> p = new HashMap<String, Object>();
		p.put("ymd", ymd);
		p.put("adminId", adminId);

		holidayMapper.disableHolidayByYmd(p);
	}

	@Override
	public String selectClosedYnByYmd(String ymd) throws Exception {
		Map<String, Object> p = new HashMap<String, Object>();
		p.put("ymd", ymd);
		return holidayMapper.selectClosedYnByYmd(p); // 'Y' or null
	}

	@Override
	public boolean toggleClosedByYmd(String ymd, String holidayType, String title, String memo, String adminId)
			throws Exception {
		// 이미 휴무인지 확인
		String closedYn = selectClosedYnByYmd(ymd); // 'Y' or null

		if (closedYn != null) {
			// 휴무 해제
			disableHolidayByYmd(ymd, adminId);
			return false;
		} else {
			// 휴무 등록
			upsertHolidayByYmd(ymd, holidayType, title, memo, adminId);
			return true;
		}
	}

}
