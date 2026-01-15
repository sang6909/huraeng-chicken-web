package egovframework.hoprestaurant.admin.web;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.publicholiday.service.PublicHolidayService;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
@RequestMapping("/admin/publicHoliday")
public class AdminPublicHolidayController {

	@Resource(name = "publicHolidayService")
	private PublicHolidayService publicHolidayService;

	@RequestMapping("/list.do")
	public String list(@RequestParam(required = false) Integer year, HttpSession session, Model model)
			throws Exception {

		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		if (loginUser == null) {
			return "redirect:/user/login.do";
		}

		if (year == null) {
			Calendar cal = Calendar.getInstance();
			year = cal.get(Calendar.YEAR);
		}

		model.addAttribute("year", year);
		model.addAttribute("holidayList", publicHolidayService.selectPublicHolidayListByYear(year));

		LayoutUtil.addAsset(model, "/css/admin/publicholiday.css", "/js/admin/publicholiday.js");
		LayoutUtil.apply(model, LayoutPage.ADMIN_PUBLIC_HOLIDAY);
		return "layout/subLayout";
	}

	@PostMapping("/save.do")
	public String save(@RequestParam String holiDate, @RequestParam String holiName,
			@RequestParam(defaultValue = "N") String isFixedYn, HttpSession session) throws Exception {

		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		if (loginUser == null)
			return "redirect:/user/login.do";

		publicHolidayService.savePublicHoliday(holiDate, holiName, isFixedYn, loginUser.getUserId());

		return "redirect:/admin/publicHoliday/list.do";
	}

	@PostMapping("/toggleUseYn.do")
	@ResponseBody
	public Map<String, Object> toggle(@RequestParam Long holiId, HttpSession session) throws Exception {

		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		if (loginUser == null)
			return resp(false, "LOGIN_REQUIRED");

		publicHolidayService.toggleUseYn(holiId);
		return resp(true, "OK");
	}

	private Map<String, Object> resp(boolean ok, String msg) {
		Map<String, Object> m = new HashMap<>();
		m.put("ok", ok);
		m.put("msg", msg);
		return m;
	}

	/** ✅ 내년 생성 (고정 공휴일 기반으로 nextYear에 없는 것만 insert) */
	@PostMapping("/generateNextYear.do")
	@ResponseBody
	public Map<String, Object> generateNextYear(@RequestParam("year") int year, HttpSession session) throws Exception {

		Map<String, Object> res = new HashMap<String, Object>();

		UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		if (loginUser == null) {
			res.put("ok", false);
			res.put("msg", "로그인이 필요합니다.");
			return res;
		}

		// ✅ 관리자만 허용
		if (!"ADMIN".equals(loginUser.getRole())) {
			res.put("ok", false);
			res.put("msg", "권한이 없습니다.");
			return res;
		}

		String adminId = loginUser.getUserId();

		int count = publicHolidayService.generateNextYear(year, adminId);

		res.put("ok", true);
		res.put("count", count);
		res.put("nextYear", year + 1);
		return res;
	}

	@RequestMapping("/syncApi.do")
	@ResponseBody
	public Map<String, Object> syncApi(@RequestParam("year") int year,
	                                   HttpSession session) throws Exception {

	    Map<String, Object> res = new HashMap<String, Object>();

	    // 1) 로그인 체크
	    UserVO loginUser = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
	    if (loginUser == null) {
	        res.put("ok", false);
	        res.put("msg", "로그인이 필요합니다.");
	        return res;
	    }

	    // 2) 관리자 권한 체크 (너 프로젝트 ROLE 기준 사용)
	    if (!"ADMIN".equals(loginUser.getRole())) {
	        res.put("ok", false);
	        res.put("msg", "권한이 없습니다.");
	        return res;
	    }

	    // 3) 연도 유효성(안전장치)
	    if (year < 2000 || year > 2100) {
	        res.put("ok", false);
	        res.put("msg", "올바르지 않은 연도입니다.");
	        return res;
	    }

	    // 4) 실행
	    String adminId = loginUser.getUserId();
	    int count = publicHolidayService.syncFromApiByYear(year, adminId);

	    res.put("ok", true);
	    res.put("count", count);
	    return res;
	}

}
