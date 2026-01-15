package egovframework.hoprestaurant.board.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import egovframework.hoprestaurant.board.service.QnaRateLimitService;
import egovframework.hoprestaurant.mapper.QnaRateLimitMapper;

@Service("qnaRateLimitService")
public class QnaRateLimitServiceImpl implements QnaRateLimitService {

	@Resource(name = "qnaRateLimitMapper")
	private QnaRateLimitMapper qnaRateLimitMapper;

	// 정책값: "60초 내 3개" 같은 식으로 조절
	private static final int WINDOW_SECONDS = 60;
	private static final int MAX_COUNT = 3;

	@Override
	public boolean allowAndLog(String ipAddr, String userId) {
		String ipHash = sha256Hex(ipAddr == null ? "" : ipAddr.trim());

		int cnt = qnaRateLimitMapper.countRecentWrites(ipHash, WINDOW_SECONDS);
		if (cnt >= MAX_COUNT) {
			return false;
		}

		qnaRateLimitMapper.insertWriteLog(ipHash, userId);
		return true;
	}

	@Override
	public String sha256Hex(String s) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] digest = md.digest((s == null ? "" : s).getBytes(StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder();
			for (byte b : digest)
				sb.append(String.format("%02x", b));
			return sb.toString();
		} catch (Exception e) {
			// 해시 실패하면 안전하게 원문 대신 빈값 처리
			return "";
		}
	}
}
