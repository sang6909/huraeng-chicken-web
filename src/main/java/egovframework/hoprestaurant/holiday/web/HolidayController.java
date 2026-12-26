package egovframework.hoprestaurant.holiday.web;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.holiday.service.HolidayService;
import egovframework.hoprestaurant.publicholiday.service.PublicHolidayService;
import egovframework.hoprestaurant.vo.PublicHolidayVO;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
@RequestMapping("/holiday")
public class HolidayController {

	@Resource(name = "holidayService")
	private HolidayService holidayService;

	@Resource(name = "publicHolidayService")
	private PublicHolidayService publicHolidayService;

	@RequestMapping("/view.do")
	public String holiday(@RequestParam(required = false) String ym, Model model, HttpSession session)
			throws Exception {

		// 로그인 여부(참고): 지금은 사용자페이지라서 강제할 필요는 없고,
		// 관리 기능 만들 때만 체크하면 됨
		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		model.addAttribute("loginUser", loginUser);

		// ym 없으면 현재 월
		if (ym == null || ym.length() != 7) {
			SimpleDateFormat ymSdf = new SimpleDateFormat("yyyy-MM");
			ymSdf.setTimeZone(TimeZone.getTimeZone("Asia/Seoul"));
			ym = ymSdf.format(new Date());
		}

		// ✅ 1) 매장 휴무(yyyy-mm-dd)
		List<String> holidayYmdList = holidayService.selectHolidayYmdListByMonth(ym);

		// ✅ 2) 공휴일(yyyy-mm-dd)
		List<String> publicYmdList = publicHolidayService.selectPublicHolidayYmdListByMonth(ym);

		List<PublicHolidayVO> publicList = publicHolidayService.selectPublicHolidayListByMonth(ym);
		Map<String, String> publicNameMap = new HashMap<String, String>();
		if (publicList != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			sdf.setTimeZone(TimeZone.getTimeZone("Asia/Seoul"));
			for (PublicHolidayVO v : publicList) {
				if (v != null && v.getHoliDate() != null) {
					publicNameMap.put(sdf.format(v.getHoliDate()), v.getHoliName());
				}
			}
		}
		model.addAttribute("publicNameMap", publicNameMap);

		// 달력 네비 prev/next 계산
		String[] p = ym.split("-");
		int year = Integer.parseInt(p[0]);
		int month = Integer.parseInt(p[1]); // 1~12

		Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Seoul"));
		cal.set(Calendar.YEAR, year);
		cal.set(Calendar.MONTH, month - 1);
		cal.set(Calendar.DAY_OF_MONTH, 1);

		// prevYm
		cal.add(Calendar.MONTH, -1);
		String prevYm = String.format("%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1);

		// nextYm
		cal.add(Calendar.MONTH, 2);
		String nextYm = String.format("%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1);

		model.addAttribute("ym", ym);
		model.addAttribute("year", year);
		model.addAttribute("month", month);
		model.addAttribute("prevYm", prevYm);
		model.addAttribute("nextYm", nextYm);

		// ✅ 달력 표시용 데이터 2종 내려줌
		model.addAttribute("holidayYmdList", holidayYmdList); // 매장휴무
		model.addAttribute("publicYmdList", publicYmdList); // 공휴일

		// Layout 적용 (너 프로젝트 방식)
		LayoutUtil.apply(model, LayoutPage.INFO_HOLIDAY);
		return "layout/subLayout";
	}
}