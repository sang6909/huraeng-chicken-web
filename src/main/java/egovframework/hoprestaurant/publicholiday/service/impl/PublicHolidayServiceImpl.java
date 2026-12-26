package egovframework.hoprestaurant.publicholiday.service.impl;

import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import java.io.InputStream;

import java.util.List;
import java.util.ArrayList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;

import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

import javax.annotation.Resource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import egovframework.hoprestaurant.mapper.PublicHolidayMapper;
import egovframework.hoprestaurant.publicholiday.service.PublicHolidayService;
import egovframework.hoprestaurant.vo.PublicHolidayVO;

@Service("publicHolidayService")
public class PublicHolidayServiceImpl implements PublicHolidayService {

	@Resource(name = "publicHolidayMapper")
	private PublicHolidayMapper publicHolidayMapper;

	@Value("${Globals.PublicHoliday.BaseUrl}")
	private String baseUrl;

	@Value("${Globals.PublicHoliday.ServiceKey}")
	private String serviceKey;

	@Override
	public List<String> selectPublicHolidayYmdListByMonth(String ym) throws Exception {
		return publicHolidayMapper.selectPublicHolidayYmdListByMonth(ym);
	}

	@Override
	public List<PublicHolidayVO> selectPublicHolidayListByMonth(String ym) throws Exception {
		return publicHolidayMapper.selectPublicHolidayListByMonth(ym);
	}

	@Override
	public List<PublicHolidayVO> selectFixedPublicHolidayList(String year) throws Exception {
		return publicHolidayMapper.selectFixedPublicHolidayList(year);
	}

	@Override
	public List<PublicHolidayVO> selectPublicHolidayListByYear(int year) throws Exception {
		return publicHolidayMapper.selectPublicHolidayListByYear(year);
	}

	@Override
	public void toggleUseYn(Long holiId) throws Exception {
		publicHolidayMapper.toggleUseYn(holiId);
	}

	@Override
	public void savePublicHoliday(String holiDate, String holiName, String isFixedYn, String adminId) throws Exception {

		// 기본값 보정
		if (isFixedYn == null || isFixedYn.isEmpty()) {
			isFixedYn = "N";
		}

		Map<String, Object> param = new HashMap<String, Object>();
		param.put("holiDate", holiDate);
		param.put("holiName", holiName);
		param.put("isFixedYn", isFixedYn);
		param.put("adminId", adminId);

		publicHolidayMapper.insertPublicHoliday(param);
	}

	/** 내년 생성 */
	@Override
	public int generateNextYear(int year, String adminId) throws Exception {
		int nextYear = year + 1;

		// 1) 기준 연도에서 고정 공휴일 목록 조회
		Map<String, Object> q = new HashMap<String, Object>();
		q.put("year", year);
		List<PublicHolidayVO> fixedList = publicHolidayMapper.selectFixedPublicHolidayListByYear(q);

		int insertCnt = 0;

		// 2) nextYear에 없는 날짜만 insert
		for (PublicHolidayVO h : fixedList) {
			if (h == null || h.getHoliDate() == null)
				continue;

			Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Seoul"));
			cal.setTime(h.getHoliDate());
			int mm = cal.get(Calendar.MONTH) + 1;
			int dd = cal.get(Calendar.DAY_OF_MONTH);

			String ymd = nextYear + "-" + pad2(mm) + "-" + pad2(dd);

			String exists = publicHolidayMapper.existsByYmd(ymd);
			if ("Y".equals(exists))
				continue;

			Map<String, Object> p = new HashMap<String, Object>();
			p.put("holiDate", ymd);
			p.put("holiName", h.getHoliName());
			p.put("isFixedYn", "Y");
			p.put("adminId", adminId);

			publicHolidayMapper.insertPublicHoliday(p);
			insertCnt++;
		}

		return insertCnt;
	}

	private String pad2(int n) {
		return (n < 10 ? "0" : "") + n;
	}

	@Override
	public int syncFromApiByYear(int year, String regId) throws Exception {
		int applied = 0;

		// 같은 날짜 중복 방지
		Set<String> seen = new HashSet<String>();

		for (int m = 1; m <= 12; m++) {
			String mm = (m < 10 ? "0" + m : String.valueOf(m));

			String url = baseUrl + "/getRestDeInfo" + "?ServiceKey=" + URLEncoder.encode(serviceKey, "UTF-8")
					+ "&solYear=" + year + "&solMonth=" + mm + "&numOfRows=50&pageNo=1";

			List<ApiHolidayItem> items = fetchAndParse(url);

			for (ApiHolidayItem it : items) {
				// 공공기관 휴일여부 Y만 반영
				if (!"Y".equals(it.isHoliday))
					continue;

				String ymd = it.locdate; // yyyymmdd
				if (ymd == null || ymd.length() != 8)
					continue;

				if (seen.contains(ymd))
					continue;
				seen.add(ymd);

				// 이미 같은 날짜가 있으면:
				// - 고정(Y)이면 이름 덮어쓰지 않고 스킵(관리자 수기 고정 보호)
				// - 아니면 이름/사용여부 업데이트
				String fixedYn = publicHolidayMapper.selectFixedYnByYmd(ymd);
				if ("Y".equals(fixedYn)) {
					continue;
				}

				int exists = publicHolidayMapper.countByYmd(ymd);
				if (exists == 0) {
					PublicHolidayVO vo = new PublicHolidayVO();
					vo.setHoliDateYmd(ymd); // mapper에서 to_date 처리할 거임
					vo.setHoliName(it.dateName);
					vo.setIsFixedYn("N");
					vo.setUseYn("Y");
					vo.setRegId(regId);
					applied += publicHolidayMapper.insertByYmd(vo);
				} else {
					PublicHolidayVO vo = new PublicHolidayVO();
					vo.setHoliDateYmd(ymd);
					vo.setHoliName(it.dateName);
					vo.setUseYn("Y");
					applied += publicHolidayMapper.updateByYmd(vo);
				}
			}
		}

		return applied;
	}

	/** API 호출 + XML 파싱 */
	private List<ApiHolidayItem> fetchAndParse(String urlStr) throws Exception {
		HttpURLConnection conn = null;
		InputStream is = null;

		try {
			URL url = new URL(urlStr);
			conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("GET");
			conn.setConnectTimeout(7000);
			conn.setReadTimeout(7000);

			int code = conn.getResponseCode();
			is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();

			DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
			dbf.setNamespaceAware(false);
			dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
			dbf.setFeature("http://xml.org/sax/features/external-general-entities", false);
			dbf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
			dbf.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
			dbf.setXIncludeAware(false);
			dbf.setExpandEntityReferences(false);
			DocumentBuilder db = dbf.newDocumentBuilder();
			Document doc = db.parse(is);

			// resultCode 체크(00이면 정상) - 필요하면 추가
			// NodeList rc = doc.getElementsByTagName("resultCode");

			NodeList itemNodes = doc.getElementsByTagName("item");
			List<ApiHolidayItem> list = new ArrayList<ApiHolidayItem>();

			for (int i = 0; i < itemNodes.getLength(); i++) {
				Element item = (Element) itemNodes.item(i);

				ApiHolidayItem it = new ApiHolidayItem();
				it.locdate = getText(item, "locdate"); // yyyymmdd
				it.dateName = getText(item, "dateName"); // 명칭
				it.isHoliday = getText(item, "isHoliday"); // Y/N
				list.add(it);
			}
			return list;

		} finally {
			if (is != null)
				try {
					is.close();
				} catch (Exception e) {
				}
			if (conn != null)
				conn.disconnect();
		}
	}

	private String getText(Element parent, String tag) {
		NodeList nl = parent.getElementsByTagName(tag);
		if (nl == null || nl.getLength() == 0)
			return null;
		Node n = nl.item(0);
		return (n == null) ? null : n.getTextContent();
	}

	private static class ApiHolidayItem {
		String locdate;
		String dateName;
		String isHoliday;
	}
}
