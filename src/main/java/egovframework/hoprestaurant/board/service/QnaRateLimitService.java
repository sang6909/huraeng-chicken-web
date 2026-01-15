package egovframework.hoprestaurant.board.service;

public interface QnaRateLimitService {

	/**
	 * 허용이면 true, 차단이면 false - 허용 시 로그를 남김
	 */
	boolean allowAndLog(String ipAddr, String userId);

	String sha256Hex(String s);
}
