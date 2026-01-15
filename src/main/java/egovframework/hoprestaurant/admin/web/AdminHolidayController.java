package egovframework.hoprestaurant.admin.web;

import java.text.SimpleDateFormat;
import java.util.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.holiday.service.HolidayService;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
@RequestMapping("/admin/holiday")
public class AdminHolidayController {

	@Resource(name = "holidayService")
	private HolidayService holidayService;

	@RequestMapping("/view.do")
	public String view(@RequestParam(required = false) String ym, Model model, HttpSession session) throws Exception {

		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		if (loginUser == null) {
			return "redirect:/user/login.do"; // 너 로그인 경로
		}

		if (ym == null || ym.length() != 7) {
			ym = new SimpleDateFormat("yyyy-MM").format(new Date());
		}

		// 달력 네비(이전/다음 월)
		String[] p = ym.split("-");
		int year = Integer.parseInt(p[0]);
		int month = Integer.parseInt(p[1]);

		Calendar cal = Calendar.getInstance();
		cal.set(year, month - 1, 1);

		cal.add(Calendar.MONTH, -1);
		String prevYm = String.format("%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1);

		cal.add(Calendar.MONTH, 2);
		String nextYm = String.format("%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1);

		// 이번달 휴무(yyyy-mm-dd 리스트)
		List<String> closedYmdList = holidayService.selectHolidayYmdListByMonth(ym);

		model.addAttribute("ym", ym);
		model.addAttribute("year", year);
		model.addAttribute("month", month);
		model.addAttribute("prevYm", prevYm);
		model.addAttribute("nextYm", nextYm);
		model.addAttribute("closedYmdList", closedYmdList);

		// (선택) 아래 리스트도 같이 보여주고 싶으면
		model.addAttribute("holidayList", holidayService.selectHolidayListByMonth(ym));

		LayoutUtil.addAsset(model, "/css/admin/holiday.css", "/js/admin/holiday.js");
		LayoutUtil.apply(model, LayoutPage.ADMIN_HOLIDAY);
		return "layout/subLayout";
	}

	@PostMapping("/toggle.do")
	@ResponseBody
	public Map<String, Object> toggle(@RequestParam String ymd, @RequestParam(required = false) String title,
			@RequestParam(required = false) String memo, HttpSession session) throws Exception {

		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		if (loginUser == null)
			return resp(false, "LOGIN_REQUIRED");

		// ✅ ymd 형식 검증 (중요)
		if (ymd == null || !ymd.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
			Map<String, Object> r = resp(false, "INVALID_YMD");
			r.put("ymd", ymd);
			return r;
		}

		if (title == null || title.trim().isEmpty())
			title = "휴무";

		boolean closed = holidayService.toggleClosedByYmd(ymd, "TEMP", title, memo, loginUser.getUserId());

		Map<String, Object> r = resp(true, "OK");
		r.put("closed", closed ? "Y" : "N");
		return r;
	}

	private Map<String, Object> resp(boolean ok, String msg) {
		Map<String, Object> m = new HashMap<String, Object>();
		m.put("ok", ok);
		m.put("msg", msg);
		return m;
	}
}
