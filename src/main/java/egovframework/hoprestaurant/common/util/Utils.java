package egovframework.hoprestaurant.common.util;

public class Utils {

	public static String buildMenuImageUrl(String imgPath) {
		if (imgPath == null)
			return null;

		// 기대: /uploads/menu/yyyy/mm/dd/name
		String[] arr = imgPath.split("/");
		// ["", "uploads", "menu", "2026", "01", "06", "xxx.jpg"]
		if (arr.length < 7)
			return imgPath; // 예상 형식 아니면 원본 반환

		String yyyy = arr[3];
		String mm = arr[4];
		String dd = arr[5];
		String name = arr[6];

		return "/file/menuImage.do?yyyy=" + yyyy + "&mm=" + mm + "&dd=" + dd + "&name=" + name;
	}

}
