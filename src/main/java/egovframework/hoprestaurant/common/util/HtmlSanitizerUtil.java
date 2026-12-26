package egovframework.hoprestaurant.common.util;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

public final class HtmlSanitizerUtil {

	private static final String BASE_URI = "https://hurank.kr";

	private static final Safelist NOTICE_SAFELIST = Safelist.relaxed()
			.addTags("span", "div", "hr", "del", "s", "pre", "code", "colgroup", "col")
			.addAttributes("a", "target", "rel")
			.addAttributes("img", "src", "alt", "title", "width", "height")
			.addAttributes("th", "colspan", "rowspan")
			.addAttributes("td", "colspan", "rowspan")
			.addProtocols("a", "href", "http", "https", "mailto", "tel")
			.addProtocols("img", "src", "http", "https")
			.preserveRelativeLinks(true);

	private HtmlSanitizerUtil() {
	}

	public static String cleanNoticeHtml(String rawHtml) {
		if (rawHtml == null) {
			return "";
		}
		return Jsoup.clean(rawHtml, BASE_URI, NOTICE_SAFELIST);
	}
}