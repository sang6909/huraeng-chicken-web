package egovframework.hoprestaurant.user.service.impl;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import egovframework.hoprestaurant.mapper.UserMapper;
import egovframework.hoprestaurant.user.service.CryptoUtil;
import egovframework.hoprestaurant.user.service.OAuthService;
import egovframework.hoprestaurant.user.util.VerifyUtil;
import egovframework.hoprestaurant.vo.UserVO;

@Service("oauthService")
public class OAuthServiceImpl implements OAuthService {

	private static final String PROVIDER_KAKAO = "KAKAO";
	private static final String PROVIDER_NAVER = "NAVER";
	private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Value("${Globals.BaseUrl:https://hurank.kr}")
	private String baseUrl;

	@Value("${oauth.kakao.clientId:}")
	private String kakaoClientId;

	@Value("${oauth.kakao.clientSecret:}")
	private String kakaoClientSecret;

	@Value("${oauth.naver.clientId:}")
	private String naverClientId;

	@Value("${oauth.naver.clientSecret:}")
	private String naverClientSecret;

	@Resource(name = "userMapper")
	private UserMapper userMapper;

	@Resource(name = "cryptoUtil")
	private CryptoUtil cryptoUtil;

	@Override
	public boolean isKakaoEnabled() {
		return kakaoClientId != null && !kakaoClientId.trim().isEmpty();
	}

	@Override
	public boolean isNaverEnabled() {
		return naverClientId != null && !naverClientId.trim().isEmpty()
				&& naverClientSecret != null && !naverClientSecret.trim().isEmpty();
	}

	@Override
	public String buildKakaoAuthorizeUrl(HttpServletRequest req, String state) throws Exception {
		if (!isKakaoEnabled()) {
			throw new RuntimeException("OAUTH_DISABLED");
		}
		String redirectUri = buildCallbackUrl(req, "/oauth/kakao/callback.do");
		return "https://kauth.kakao.com/oauth/authorize"
				+ "?response_type=code"
				+ "&client_id=" + urlEncode(kakaoClientId.trim())
				+ "&redirect_uri=" + urlEncode(redirectUri)
				+ "&state=" + urlEncode(state);
	}

	@Override
	public String buildNaverAuthorizeUrl(HttpServletRequest req, String state) throws Exception {
		if (!isNaverEnabled()) {
			throw new RuntimeException("OAUTH_DISABLED");
		}
		String redirectUri = buildCallbackUrl(req, "/oauth/naver/callback.do");
		return "https://nid.naver.com/oauth2.0/authorize"
				+ "?response_type=code"
				+ "&client_id=" + urlEncode(naverClientId.trim())
				+ "&redirect_uri=" + urlEncode(redirectUri)
				+ "&state=" + urlEncode(state);
	}

	@Override
	public UserVO loginWithKakao(String code, HttpServletRequest req) throws Exception {
		if (!isKakaoEnabled()) {
			throw new RuntimeException("OAUTH_DISABLED");
		}
		String redirectUri = buildCallbackUrl(req, "/oauth/kakao/callback.do");

		StringBuilder body = new StringBuilder();
		body.append("grant_type=authorization_code");
		body.append("&client_id=").append(urlEncode(kakaoClientId.trim()));
		body.append("&redirect_uri=").append(urlEncode(redirectUri));
		body.append("&code=").append(urlEncode(code));
		if (kakaoClientSecret != null && !kakaoClientSecret.trim().isEmpty()) {
			body.append("&client_secret=").append(urlEncode(kakaoClientSecret.trim()));
		}

		JsonNode tokenJson = postFormJson("https://kauth.kakao.com/oauth/token", body.toString());
		String accessToken = tokenJson.path("access_token").asText("");
		if (accessToken.isEmpty()) {
			throw new RuntimeException("OAUTH_TOKEN_FAIL");
		}

		JsonNode profileJson = getJsonWithBearer("https://kapi.kakao.com/v2/user/me", accessToken);
		String oauthId = profileJson.path("id").asText("");
		if (oauthId.isEmpty()) {
			throw new RuntimeException("OAUTH_PROFILE_FAIL");
		}

		JsonNode account = profileJson.path("kakao_account");
		String nickname = account.path("profile").path("nickname").asText("");
		if (nickname.isEmpty()) {
			nickname = profileJson.path("properties").path("nickname").asText("");
		}

		String email = null;
		boolean validEmail = !account.has("is_email_valid") || account.path("is_email_valid").asBoolean(false);
		boolean verifiedEmail = !account.has("is_email_verified") || account.path("is_email_verified").asBoolean(false);
		if (validEmail && verifiedEmail) {
			String rawEmail = account.path("email").asText("");
			if (!rawEmail.isEmpty()) {
				email = rawEmail;
			}
		}

		return loginOrJoinSocial(PROVIDER_KAKAO, oauthId, nickname, email, req);
	}

	@Override
	public UserVO loginWithNaver(String code, String state, HttpServletRequest req) throws Exception {
		if (!isNaverEnabled()) {
			throw new RuntimeException("OAUTH_DISABLED");
		}

		StringBuilder body = new StringBuilder();
		body.append("grant_type=authorization_code");
		body.append("&client_id=").append(urlEncode(naverClientId.trim()));
		body.append("&client_secret=").append(urlEncode(naverClientSecret.trim()));
		body.append("&code=").append(urlEncode(code));
		body.append("&state=").append(urlEncode(state));

		JsonNode tokenJson = postFormJson("https://nid.naver.com/oauth2.0/token", body.toString());
		String accessToken = tokenJson.path("access_token").asText("");
		if (accessToken.isEmpty()) {
			throw new RuntimeException("OAUTH_TOKEN_FAIL");
		}

		JsonNode profileJson = getJsonWithBearer("https://openapi.naver.com/v1/nid/me", accessToken);
		if (!"00".equals(profileJson.path("resultcode").asText(""))) {
			throw new RuntimeException("OAUTH_PROFILE_FAIL");
		}

		JsonNode resp = profileJson.path("response");
		String oauthId = resp.path("id").asText("");
		if (oauthId.isEmpty()) {
			throw new RuntimeException("OAUTH_PROFILE_FAIL");
		}

		String nickname = resp.path("nickname").asText("");
		if (nickname.isEmpty()) {
			nickname = resp.path("name").asText("");
		}
		String email = resp.path("email").asText("");
		if (email.isEmpty()) {
			email = null;
		}

		return loginOrJoinSocial(PROVIDER_NAVER, oauthId, nickname, email, req);
	}

	private UserVO loginOrJoinSocial(String provider, String oauthId, String rawNickname, String rawEmail,
			HttpServletRequest req) throws Exception {

		// 1) 이미 가입된 활성 소셜 계정 조회
		UserVO existing = userMapper.selectByOAuth(provider, oauthId);
		if (existing != null) {
			if (existing.getLoginLockUntilDt() != null && existing.getLoginLockUntilDt().after(new Date())) {
				throw new RuntimeException("ACCOUNT_LOCKED");
			}
			recordLastLogin(existing.getUserId(), req);
			existing.setPasswordHash(null);
			existing.setEmailVerifyTokenHash(null);
			return existing;
		}

		// 2) 신규 가입 또는 탈퇴 계정 재가입
		String prefix = provider.toLowerCase() + "_";
		String hashPart = VerifyUtil.sha256Hex(provider + ":" + oauthId).substring(0, 16);
		String socialUserId = prefix + hashPart;

		String cleanNick = normalizeNickname(rawNickname, provider);

		UserVO vo = new UserVO();
		vo.setUserId(socialUserId);
		vo.setUserName(cleanNick);
		vo.setOauthProvider(provider);
		vo.setOauthId(oauthId);

		// 일반 로그인 불가용 랜덤 BCrypt 해시
		String randomSecret = UUID.randomUUID().toString() + UUID.randomUUID().toString();
		vo.setPasswordHash(BCrypt.hashpw(randomSecret, BCrypt.gensalt()));

		// 이메일 처리: 중복 없는 유효 이메일이면 인증 완료 저장, 아니면 내부 더미 해시 저장
		String normEmail = VerifyUtil.normalizeEmail(rawEmail);
		boolean useRealEmail = false;
		if (normEmail != null && normEmail.length() <= 100 && EMAIL_PATTERN.matcher(normEmail).matches()) {
			String realHash = VerifyUtil.sha256Hex(normEmail);
			if (userMapper.countActiveByEmailHash(realHash) == 0) {
				vo.setEmailEnc(cryptoUtil.encrypt(normEmail));
				vo.setEmailHash(realHash);
				vo.setEmailVerifiedYn("Y");
				useRealEmail = true;
			}
		}

		if (!useRealEmail) {
			String dummy = "SOCIAL:" + provider + ":" + UUID.randomUUID().toString();
			vo.setEmailEnc(cryptoUtil.encrypt(dummy));
			vo.setEmailHash(VerifyUtil.sha256Hex(dummy));
			vo.setEmailVerifiedYn("N");
		}

		String useYn = userMapper.selectUseYnByUserId(socialUserId);
		if (useYn == null) {
			userMapper.insertSocialUser(vo);
		} else if ("N".equals(useYn)) {
			userMapper.reactivateSocialUser(vo);
		} else {
			// 극히 드문 해시 충돌 대비 대체 ID
			String altId = prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
			vo.setUserId(altId);
			userMapper.insertSocialUser(vo);
		}

		recordLastLogin(vo.getUserId(), req);

		UserVO loginUser = userMapper.selectLoginUserById(vo.getUserId());
		if (loginUser != null) {
			loginUser.setPasswordHash(null);
			loginUser.setEmailVerifyTokenHash(null);
		}
		return loginUser;
	}

	private void recordLastLogin(String userId, HttpServletRequest req) {
		Map<String, Object> p = new HashMap<String, Object>();
		p.put("userId", userId);
		p.put("lastLoginIp", getClientIp(req));
		userMapper.updateLastLogin(p);
	}

	private String normalizeNickname(String raw, String provider) {
		String s = (raw == null) ? "" : raw.replaceAll("[\\r\\n\\t]", " ").trim();
		if (s.isEmpty()) {
			return PROVIDER_KAKAO.equals(provider) ? "카카오회원" : "네이버회원";
		}
		return s.length() > 20 ? s.substring(0, 20) : s;
	}

	private String buildCallbackUrl(HttpServletRequest req, String callbackPath) {
		String cleanBase = (baseUrl == null || baseUrl.trim().isEmpty())
				? "https://hurank.kr"
				: baseUrl.trim().replaceAll("/+$", "");
		String ctx = (req != null && req.getContextPath() != null) ? req.getContextPath() : "";
		if ("/".equals(ctx)) {
			ctx = "";
		}
		return cleanBase + ctx + callbackPath;
	}

	private String urlEncode(String v) throws Exception {
		return URLEncoder.encode(v == null ? "" : v, "UTF-8");
	}

	private JsonNode postFormJson(String urlStr, String formBody) throws Exception {
		HttpURLConnection conn = null;
		try {
			URL url = new URL(urlStr);
			conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("POST");
			conn.setDoOutput(true);
			conn.setConnectTimeout(7000);
			conn.setReadTimeout(7000);
			conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");
			conn.setRequestProperty("Accept", "application/json");

			byte[] bytes = formBody.getBytes(StandardCharsets.UTF_8);
			try (OutputStream os = conn.getOutputStream()) {
				os.write(bytes);
				os.flush();
			}

			int status = conn.getResponseCode();
			String respBody = readStream(status >= 200 && status < 300 ? conn.getInputStream() : conn.getErrorStream());
			if (status < 200 || status >= 300) {
				System.err.println("[OAuth] Token API error (" + status + "): " + respBody);
				throw new RuntimeException("OAUTH_TOKEN_FAIL");
			}
			return objectMapper.readTree(respBody);
		} finally {
			if (conn != null) {
				conn.disconnect();
			}
		}
	}

	private JsonNode getJsonWithBearer(String urlStr, String accessToken) throws Exception {
		HttpURLConnection conn = null;
		try {
			URL url = new URL(urlStr);
			conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("GET");
			conn.setConnectTimeout(7000);
			conn.setReadTimeout(7000);
			conn.setRequestProperty("Authorization", "Bearer " + accessToken);
			conn.setRequestProperty("Accept", "application/json");

			int status = conn.getResponseCode();
			String respBody = readStream(status >= 200 && status < 300 ? conn.getInputStream() : conn.getErrorStream());
			if (status < 200 || status >= 300) {
				System.err.println("[OAuth] Profile API error (" + status + "): " + respBody);
				throw new RuntimeException("OAUTH_PROFILE_FAIL");
			}
			return objectMapper.readTree(respBody);
		} finally {
			if (conn != null) {
				conn.disconnect();
			}
		}
	}

	private String readStream(InputStream is) throws Exception {
		if (is == null) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
			String line;
			while ((line = br.readLine()) != null) {
				sb.append(line);
			}
		}
		return sb.toString();
	}

	private String getClientIp(HttpServletRequest req) {
		if (req == null) {
			return "";
		}
		String[] headers = { "CF-Connecting-IP", "X-Forwarded-For", "X-Real-IP" };
		for (String h : headers) {
			String ip = req.getHeader(h);
			if (ip == null || ip.trim().isEmpty() || "unknown".equalsIgnoreCase(ip)) {
				continue;
			}
			int comma = ip.indexOf(',');
			ip = (comma > -1 ? ip.substring(0, comma) : ip).trim();
			if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
				return "127.0.0.1";
			}
			return ip;
		}
		String ip = req.getRemoteAddr();
		if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
			return "127.0.0.1";
		}
		return ip;
	}
}