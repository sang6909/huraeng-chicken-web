package egovframework.hoprestaurant.user.util;

import java.security.SecureRandom;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.digest.DigestUtils;

public class VerifyUtil {
	private static final SecureRandom RND = new SecureRandom();

	public static String normalizeEmail(String email) {
		if (email == null)
			return null;
		return email.trim().toLowerCase(); // 최소 정규화
	}

	public static String sha256Hex(String s) {
		if (s == null)
			return null;
		return DigestUtils.sha256Hex(s);
	}

	// URL에 넣을 "토큰 원문" 생성(예: 32바이트 -> 64 hex chars)
	public static String generateTokenRawHex(int bytes) {
		byte[] b = new byte[bytes];
		RND.nextBytes(b);
		return Hex.encodeHexString(b);
	}
}