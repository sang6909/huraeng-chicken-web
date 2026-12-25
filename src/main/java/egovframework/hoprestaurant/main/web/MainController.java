package egovframework.hoprestaurant.main.web;

import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import egovframework.hoprestaurant.admin.service.SiteBannerService;
import egovframework.hoprestaurant.admin.service.SitePopupService;
import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.common.util.Utils;
import egovframework.hoprestaurant.mapper.HolidayMapper;
import egovframework.hoprestaurant.menu.service.MenuService;
import egovframework.hoprestaurant.vo.HolidayVO;
import egovframework.hoprestaurant.vo.MenuVO;
import egovframework.hoprestaurant.vo.SiteBannerVO;
import egovframework.hoprestaurant.vo.SitePopupVO;

@Controller
public class MainController {

	@Autowired
	private MenuService menuService;

	@Autowired
	private SiteBannerService siteBannerService;

	@Autowired
	private SitePopupService sitePopupService;

	@Autowired
	private HolidayMapper holidayMapper;

	@RequestMapping("/main.do")
	public String main(Model model) throws Exception {

		// 1) 대표 메뉴 (최대 8건)
		List<MenuVO> menuPreviewList = menuService.selectMenuPreviewList();
		for (MenuVO m : menuPreviewList) {
			m.setImgViewUrl(Utils.buildMenuImageUrl(m.getImgPath()));
		}
		model.addAttribute("menuPreviewList", menuPreviewList);

		// 2) 상단 한줄 공지
		SiteBannerVO liveBanner = siteBannerService.selectLiveBanner();
		model.addAttribute("liveBanner", liveBanner);

		// 3) 메인 제철/이벤트 이미지 팝업 (최대 5장)
		List<SitePopupVO> livePopupList = sitePopupService.selectLivePopupList();
		model.addAttribute("livePopupList", livePopupList);

		// 4) 오늘 영업 상태 자동 판정 (KST 기준, 매일 14:00~24:00 / 임시휴무만 휴무)
		applyStoreStatus(model);

		// 5) 지도 앱 연결 URL
		String query = "후랭크치킨 인천 남동구 담방로21번길";
		model.addAttribute("kakaoSearchUrl", "https://map.kakao.com/link/search/" + URLEncoder.encode(query, "UTF-8"));
		model.addAttribute("naverSearchUrl", "https://map.naver.com/v5/search/" + URLEncoder.encode(query, "UTF-8"));

		LayoutUtil.apply(model, LayoutPage.MAIN);
		return "layout/mainLayout";
	}

	private void applyStoreStatus(Model model) {
		TimeZone kst = TimeZone.getTimeZone("Asia/Seoul");
		Calendar now = Calendar.getInstance(kst);
		SimpleDateFormat ymdFmt = new SimpleDateFormat("yyyy-MM-dd");
		ymdFmt.setTimeZone(kst);
		String todayYmd = ymdFmt.format(now.getTime());

		HolidayVO nextHoliday = null;
		try {
			nextHoliday = holidayMapper.selectNextHoliday();
		} catch (Exception e) {
			// 휴무 조회 오류 시 기본 영업시간 기준으로 폴백
		}

		boolean isClosedToday = false;
		String nextHolidayLabel = null;

		if (nextHoliday != null && nextHoliday.getHolidayDate() != null) {
			String holiYmd = ymdFmt.format(nextHoliday.getHolidayDate());
			if (todayYmd.equals(holiYmd)) {
				isClosedToday = true;
			} else {
				SimpleDateFormat dispFmt = new SimpleDateFormat("M월 d일(E)", Locale.KOREAN);
				dispFmt.setTimeZone(kst);
				nextHolidayLabel = dispFmt.format(nextHoliday.getHolidayDate());
			}
		}

		if (isClosedToday) {
			model.addAttribute("storeStatusCode", "CLOSED");
			model.addAttribute("storeStatusLabel", "오늘 임시휴무");
			model.addAttribute("storeStatusDetail", "휴무달력에서 다음 영업일을 확인해주세요");
		} else {
			int hour = now.get(Calendar.HOUR_OF_DAY);
			if (hour >= 14) {
				model.addAttribute("storeStatusCode", "OPEN");
				model.addAttribute("storeStatusLabel", "영업중");
				model.addAttribute("storeStatusDetail", "24:00 마감 · 만수6동 배달비 무료");
			} else {
				model.addAttribute("storeStatusCode", "BEFORE");
				model.addAttribute("storeStatusLabel", "오픈 전");
				model.addAttribute("storeStatusDetail", "오늘 14:00 오픈 · 만수6동 배달비 무료");
			}
		}

		model.addAttribute("nextHolidayLabel", nextHolidayLabel);
	}
}