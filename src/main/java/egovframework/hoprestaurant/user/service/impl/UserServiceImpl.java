package egovframework.hoprestaurant.user.service.impl;

import java.util.ArrayDeque;
import java.util.Calendar;
import java.util.Date;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.mapper.MailSendLogMapper;
import egovframework.hoprestaurant.mapper.UserMapper;
import egovframework.hoprestaurant.user.service.CryptoUtil;
import egovframework.hoprestaurant.user.service.MailService;
import egovframework.hoprestaurant.user.service.UserService;
import egovframework.hoprestaurant.user.util.VerifyUtil;
import egovframework.hoprestaurant.vo.LoginFailLogVO;
import egovframework.hoprestaurant.vo.UserVO;

@Service("userService")
public class UserServiceImpl implements UserService {

	private static final Pattern USER_ID_PATTERN = Pattern.compile("^[a-z0-9]{4,20}$");
	private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
	private static final long JOIN_LIMIT_WINDOW_MS = 10L * 60L * 1000L; // 10분
	private static final int JOIN_LIMIT_MAX = 5;

	private final ConcurrentHashMap<String, Deque<Long>> joinAttempts = new ConcurrentHashMap<String, Deque<Long>>();

	@Value("${Globals.BaseUrl:https://hurank.kr}")
	private String baseUrl;

	@Resource(name = "userMapper")
	private UserMapper userMapper;

	@Resource(name = "mailService")
	private MailService mailService;

	@Resource(name = "cryptoUtil")
	private CryptoUtil cryptoUtil;

	@Resource(name = "mailSendLogMapper")
	private MailSendLogMapper mailSendLogMapper;

	/** 가입 + 인증 메일 발송 시도 (메일 실패해도 가입은 성공 처리하고 false 반환) */
	@Override
	public boolean join(UserVO vo, HttpServletRequest req) throws Exception {

		// 1) 서버 측 입력값 검증 및 정규화
		String userId = vo.getUserId() == null ? "" : vo.getUserId().trim().toLowerCase();
		if (!USER_ID_PATTERN.matcher(userId).matches()) {
			throw new RuntimeException("INVALID_USERID");
		}
		vo.setUserId(userId);

		String userName = vo.getUserName() == null ? "" : vo.getUserName().trim();
		if (userName.isEmpty() || userName.length() > 20) {
			throw new RuntimeException("INVALID_USERNAME");
		}
		vo.setUserName(userName);

		String normEmail = VerifyUtil.normalizeEmail(vo.getEmail());
		if (normEmail == null || normEmail.length() > 100 || !EMAIL_PATTERN.matcher(normEmail).matches()) {
			throw new RuntimeException("INVALID_EMAIL");
		}
		vo.setEmail(normEmail);

		String rawPw = vo.getPassword();
		if (rawPw == null || rawPw.length() < 8 || rawPw.length() > 50 || rawPw.matches(".*\\s+.*")) {
			throw new RuntimeException("PW_WEAK");
		}

		// 2) IP당 가입 빈도 제한 (봇 방지)
		String clientIp = getClientIp(req);
		if (!checkAndRecordJoinRate(clientIp)) {
			throw new RuntimeException("JOIN_RATE_LIMIT");
		}

		// 3) 이메일 암호화/해시 (가입 단계에서 연락처는 수집하지 않음)
		String emailHash = VerifyUtil.sha256Hex(normEmail);
		vo.setEmailHash(emailHash);
		vo.setEmailEnc(cryptoUtil.encrypt(normEmail));
		vo.setPhoneEnc(null);
		vo.setPhoneHash(null);

		// 4) 활성 계정 이메일 중복 차단 (인증/미인증 포함)
		if (userMapper.countActiveByEmailHash(emailHash) > 0) {
			throw new RuntimeException("DUP_EMAIL");
		}

		// 5) 비밀번호 해시 + 인증 토큰 생성
		vo.setPasswordHash(BCrypt.hashpw(rawPw, BCrypt.gensalt()));

		String tokenRaw = VerifyUtil.generateTokenRawHex(32);
		String tokenHash = VerifyUtil.sha256Hex(tokenRaw);
		vo.setEmailVerifyTokenHash(tokenHash);
		vo.setEmailVerifySentDt(new Date());
		vo.setEmailVerifyExpiresDt(expireAfterHours(24));

		// 6) DB 저장: 신규/재가입 분기
		String useYn = userMapper.selectUseYnByUserId(userId);
		if (useYn == null) {
			userMapper.insertUser(vo);
		} else if ("Y".equals(useYn)) {
			throw new RuntimeException("DUP_USERID");
		} else {
			userMapper.reactivateUser(vo);
		}

		vo.setPassword(null);
		vo.setPasswordHash(null);
		vo.setEmailVerifyTokenHash(null);

		// 7) 인증 메일 발송 (비차단)
		String verifyLink = buildVerifyLink(req, tokenRaw);
		try {
			mailService.sendVerifyEmail(normEmail, verifyLink);

			Map<String, Object> p = new HashMap<String, Object>();
			p.put("emailHash", emailHash);
			p.put("ipAddr", clientIp);
			mailSendLogMapper.insertVerifyMailLog(p);
			return true;
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	private boolean checkAndRecordJoinRate(String ip) {
		String key = (ip == null || ip.trim().isEmpty()) ? "UNKNOWN" : ip.trim();
		long now = System.currentTimeMillis();

		if (joinAttempts.size() > 1000) {
			joinAttempts.entrySet().removeIf(entry -> {
				Deque<Long> q = entry.getValue();
				synchronized (q) {
					while (!q.isEmpty() && now - q.peekFirst() > JOIN_LIMIT_WINDOW_MS) {
						q.pollFirst();
					}
					return q.isEmpty();
				}
			});
		}

		Deque<Long> deque = joinAttempts.computeIfAbsent(key, k -> new ArrayDeque<Long>());
		synchronized (deque) {
			while (!deque.isEmpty() && now - deque.peekFirst() > JOIN_LIMIT_WINDOW_MS) {
				deque.pollFirst();
			}
			if (deque.size() >= JOIN_LIMIT_MAX) {
				return false;
			}
			deque.addLast(now);
			return true;
		}
	}

	private boolean isSocialAccount(UserVO u) {
		return u != null && u.getOauthProvider() != null && !"LOCAL".equalsIgnoreCase(u.getOauthProvider());
	}

	// 링크 클릭 인증
	@Override
	public boolean verifyEmail(String tokenRaw) throws Exception {
		if (tokenRaw == null || tokenRaw.length() < 20)
			return false;

		String tokenHash = VerifyUtil.sha256Hex(tokenRaw);
		int updated = userMapper.verifyEmailByTokenHash(tokenHash);
		return updated == 1;
	}

	// 재발송: 이메일 입력받아 토큰 갱신 후 발송
	@Override
	public void resendVerify(String email, HttpServletRequest req) throws Exception {
		String normEmail = VerifyUtil.normalizeEmail(email);
		if (normEmail == null || normEmail.isEmpty())
			return;
		String emailHash = VerifyUtil.sha256Hex(normEmail);

		UserVO u = userMapper.selectByEmailHash(emailHash);
		if (u == null || isSocialAccount(u))
			return;
		if ("Y".equals(u.getEmailVerifiedYn()))
			return;

		String tokenRaw = VerifyUtil.generateTokenRawHex(32);
		String tokenHash = VerifyUtil.sha256Hex(tokenRaw);

		UserVO up = new UserVO();
		up.setEmailHash(emailHash);
		up.setEmailVerifyTokenHash(tokenHash);
		up.setEmailVerifySentDt(new Date());
		up.setEmailVerifyExpiresDt(expireAfterHours(24));

		userMapper.updateVerifyTokenByEmailHash(up);

		String verifyLink = buildVerifyLink(req, tokenRaw);
		mailService.sendVerifyEmail(normEmail, verifyLink);
	}

	private Date expireAfterHours(int hours) {
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.HOUR_OF_DAY, hours);
		return cal.getTime();
	}

	@Override
	public String isUserIdAvailable(String userId) {
		if (userId == null || userId.trim().length() == 0)
			return "INVALID";

		String uid = userId.trim().toLowerCase();
		if (!USER_ID_PATTERN.matcher(uid).matches())
			return "INVALID";

		String useYn = userMapper.selectUseYnByUserId(uid);

		if (useYn == null)
			return "NONE";
		if ("Y".equals(useYn))
			return "ACTIVE";
		return "WITHDRAWN";
	}

	@Override
	public boolean isEmailAvailable(String email) {
		if (email == null || email.trim().length() == 0) {
			return false;
		}

		String normEmail = VerifyUtil.normalizeEmail(email);
		String emailHash = VerifyUtil.sha256Hex(normEmail);

		return userMapper.countActiveByEmailHash(emailHash) == 0;
	}

	@Override
	public void resendVerifyEmailByEmail(String email, HttpServletRequest req) {
		if (email == null)
			return;

		String normEmail = VerifyUtil.normalizeEmail(email);
		if (normEmail == null || normEmail.length() == 0)
			return;

		String emailHash = VerifyUtil.sha256Hex(normEmail);
		resendVerifyEmailByEmailHash(emailHash, normEmail, req);
	}

	@Override
	public void resendVerifyEmailPending(HttpServletRequest req) {
		HttpSession session = req.getSession(false);
		if (session == null)
			throw new RuntimeException("NO_PENDING");

		Object loginObj = session.getAttribute(SessionConst.LOGIN_USER);
		if (loginObj instanceof UserVO) {
			UserVO loginUser = (UserVO) loginObj;
			UserVO dbUser = userMapper.selectByUserId(loginUser.getUserId());
			if (dbUser == null || !"Y".equals(dbUser.getUseYn()) || isSocialAccount(dbUser))
				throw new RuntimeException("NO_PENDING");
			if ("Y".equals(dbUser.getEmailVerifiedYn()))
				throw new RuntimeException("ALREADY_VERIFIED");

			String toEmail;
			try {
				toEmail = cryptoUtil.decrypt(dbUser.getEmailEnc());
			} catch (Exception e) {
				throw new RuntimeException("NO_PENDING");
			}
			if (toEmail == null || toEmail.startsWith("SOCIAL:") || toEmail.startsWith("WITHDRAWN:")) {
				throw new RuntimeException("NO_PENDING");
			}
			resendVerifyEmailByEmailHash(dbUser.getEmailHash(), toEmail, req);
			return;
		}

		String emailHash = (String) session.getAttribute("PENDING_VERIFY_EMAIL_HASH");
		if (emailHash == null || emailHash.length() == 0)
			throw new RuntimeException("NO_PENDING");

		UserVO u = userMapper.selectByEmailHash(emailHash);
		if (u == null || isSocialAccount(u))
			throw new RuntimeException("NO_PENDING");
		if ("Y".equals(u.getEmailVerifiedYn()))
			throw new RuntimeException("ALREADY_VERIFIED");

		String toEmail;
		try {
			toEmail = cryptoUtil.decrypt(u.getEmailEnc());
		} catch (Exception e) {
			throw new RuntimeException("NO_PENDING");
		}
		if (toEmail == null || toEmail.startsWith("SOCIAL:") || toEmail.startsWith("WITHDRAWN:")) {
			throw new RuntimeException("NO_PENDING");
		}

		resendVerifyEmailByEmailHash(emailHash, toEmail, req);
	}

	private void resendVerifyEmailByEmailHash(String emailHash, String toEmail, HttpServletRequest req) {
		if (emailHash == null || emailHash.length() == 0)
			return;

		int cnt = mailSendLogMapper.countTodayVerifyMail(emailHash);
		if (cnt >= 5)
			throw new RuntimeException("MAIL_LIMIT_EXCEEDED");

		Date lastSent = userMapper.selectLastVerifySentDtByEmailHash(emailHash);
		if (lastSent != null) {
			long elapsedSec = (System.currentTimeMillis() - lastSent.getTime()) / 1000L;
			long remain = 60L - elapsedSec;
			if (remain > 0)
				throw new RuntimeException("MAIL_COOLDOWN:" + remain);
		}

		UserVO u = userMapper.selectForResendByEmailHash(emailHash);
		if (u == null)
			return;

		String tokenRaw = VerifyUtil.generateTokenRawHex(32);
		String tokenHash = VerifyUtil.sha256Hex(tokenRaw);

		UserVO param = new UserVO();
		param.setEmailHash(emailHash);
		param.setEmailVerifyTokenHash(tokenHash);

		int updated = userMapper.updateVerifyTokenByEmailHash(param);
		if (updated == 0)
			return;

		String verifyLink = buildVerifyLink(req, tokenRaw);
		try {
			mailService.sendVerifyEmail(toEmail, verifyLink);

			Map<String, Object> p = new HashMap<String, Object>();
			p.put("emailHash", emailHash);
			p.put("ipAddr", getClientIp(req));
			mailSendLogMapper.insertVerifyMailLog(p);
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("MAIL_SEND_FAILED");
		}
	}

	@Override
	public void sendPasswordReset(String email, HttpServletRequest req) {
		if (email == null)
			return;

		String normEmail = VerifyUtil.normalizeEmail(email);
		if (normEmail == null || normEmail.length() == 0)
			return;

		String emailHash = VerifyUtil.sha256Hex(normEmail);

		UserVO u = userMapper.selectByEmailHash(emailHash);
		if (u == null || !"Y".equals(u.getUseYn()) || isSocialAccount(u))
			return;

		sendPasswordResetByEmailHash(emailHash, u, normEmail, req);
	}

	private void sendPasswordResetByEmailHash(String emailHash, UserVO u, String toEmail, HttpServletRequest req) {
		int cnt = mailSendLogMapper.countTodayPwdResetMail(emailHash);
		if (cnt >= 5)
			return;

		Date lastSent = mailSendLogMapper.selectLastPwdResetSentDt(emailHash);
		if (lastSent != null) {
			long elapsed = (System.currentTimeMillis() - lastSent.getTime()) / 1000L;
			if (elapsed < 60)
				return;
		}

		String tokenRaw = VerifyUtil.generateTokenRawHex(32);
		String tokenHash = VerifyUtil.sha256Hex(tokenRaw);
		Date expireDt = new Date(System.currentTimeMillis() + 30 * 60 * 1000L);

		Map<String, Object> p = new HashMap<String, Object>();
		p.put("userId", u.getUserId());
		p.put("tokenHash", tokenHash);
		p.put("expireDt", expireDt);

		int updated = userMapper.updatePasswordResetToken(p);
		if (updated == 0)
			return;

		String resetLink = buildResetPwLink(req, tokenRaw);
		try {
			mailService.sendResetPasswordMail(toEmail, resetLink);

			Map<String, Object> log = new HashMap<String, Object>();
			log.put("emailHash", emailHash);
			log.put("ipAddr", getClientIp(req));
			mailSendLogMapper.insertPwdResetMailLog(log);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private String buildVerifyLink(HttpServletRequest req, String tokenRaw) {
		return buildLink(req, "/user/verifyEmail.do?token=" + tokenRaw);
	}

	private String buildResetPwLink(HttpServletRequest req, String tokenRaw) {
		return buildLink(req, "/user/resetPwView.do?token=" + tokenRaw);
	}

	private String buildLink(HttpServletRequest req, String pathWithQuery) {
		String cleanBase = (baseUrl == null || baseUrl.trim().isEmpty())
				? "https://hurank.kr"
				: baseUrl.trim().replaceAll("/+$", "");
		String ctx = (req != null && req.getContextPath() != null) ? req.getContextPath() : "";
		if ("/".equals(ctx))
			ctx = "";
		return cleanBase + ctx + pathWithQuery;
	}

	private void sendFindIdByEmailHash(String emailHash, String toEmail, HttpServletRequest req) {
		if (emailHash == null || emailHash.length() == 0)
			return;

		int cnt = mailSendLogMapper.countTodayFindIdMail(emailHash);
		if (cnt >= 5)
			throw new RuntimeException("MAIL_LIMIT_EXCEEDED");

		Date lastSent = mailSendLogMapper.selectLastFindIdSentDt(emailHash);
		if (lastSent != null) {
			long elapsedSec = (System.currentTimeMillis() - lastSent.getTime()) / 1000L;
			long remain = 60L - elapsedSec;
			if (remain > 0)
				throw new RuntimeException("MAIL_COOLDOWN:" + remain);
		}

		// 일반 회원 + 이메일 인증 완료 계정만 조회
		String userId = userMapper.selectUserIdByEmailHash(emailHash);
		if (userId == null)
			return;

		String masked = maskUserId(userId);
		try {
			mailService.sendFindIdEmail(toEmail, masked);

			Map<String, Object> p = new HashMap<String, Object>();
			p.put("emailHash", emailHash);
			p.put("ipAddr", getClientIp(req));
			mailSendLogMapper.insertFindIdMailLog(p);
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("MAIL_SEND_FAILED");
		}
	}

	@Override
	public void findIdByEmail(String email, HttpServletRequest req) {
		if (email == null)
			return;

		String normEmail = VerifyUtil.normalizeEmail(email);
		if (normEmail == null || normEmail.length() == 0)
			return;

		String emailHash = VerifyUtil.sha256Hex(normEmail);
		sendFindIdByEmailHash(emailHash, normEmail, req);
	}

	private String maskUserId(String id) {
		if (id == null)
			return "";
		int n = id.length();
		if (n <= 3)
			return id.charAt(0) + "**";
		int head = Math.min(2, n);
		int tail = Math.min(3, n - head);
		return id.substring(0, head) + "****" + id.substring(n - tail);
	}

	// 일반 로그인 (소셜 계정은 소셜 버튼으로만 로그인)
	@Override
	public UserVO login(String userId, String password, HttpServletRequest req) {
		if (userId == null || userId.trim().length() == 0)
			return null;
		if (password == null || password.length() == 0)
			return null;

		String uid = userId.trim().toLowerCase();

		UserVO u = userMapper.selectLoginUserById(uid);

		if (u == null) {
			logLoginFail(uid, null, "NO_USER", req);
			return null;
		}

		if (!"Y".equals(u.getUseYn())) {
			logLoginFail(uid, u.getUserId(), "WITHDRAWN", req);
			return null;
		}

		if (isSocialAccount(u)) {
			logLoginFail(uid, u.getUserId(), "SOCIAL_ONLY", req);
			return null;
		}

		Date now = new Date();
		if (u.getLoginLockUntilDt() != null && u.getLoginLockUntilDt().after(now)) {
			logLoginFail(uid, u.getUserId(), "LOCKED", req);
			throw new RuntimeException("ACCOUNT_LOCKED");
		}

		if (!BCrypt.checkpw(password, u.getPasswordHash())) {
			userMapper.increaseLoginFailAndLock(uid);
			logLoginFail(uid, u.getUserId(), "BAD_PW", req);
			return null;
		}

		userMapper.resetLoginFail(uid);

		String ip = getClientIp(req);
		Map<String, Object> p = new HashMap<String, Object>();
		p.put("userId", uid);
		p.put("lastLoginIp", ip);
		userMapper.updateLastLogin(p);

		u.setPasswordHash(null);
		u.setEmailVerifyTokenHash(null);
		HttpSession session = req.getSession(false);
		if (session != null) {
			session.removeAttribute("PENDING_VERIFY_EMAIL_HASH");
		}

		return u;
	}

	private String getClientIp(HttpServletRequest req) {
		if (req == null)
			return "";

		String[] headers = {
				"CF-Connecting-IP",
				"X-Forwarded-For",
				"X-Real-IP",
				"Forwarded",
				"Proxy-Client-IP",
				"WL-Proxy-Client-IP"
		};

		for (String h : headers) {
			String ip = req.getHeader(h);
			if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip))
				continue;

			if ("Forwarded".equalsIgnoreCase(h)) {
				int idx = ip.toLowerCase().indexOf("for=");
				if (idx >= 0) {
					ip = ip.substring(idx + 4);
					int semi = ip.indexOf(';');
					if (semi > -1)
						ip = ip.substring(0, semi);
					ip = ip.replace("\"", "").trim();
					if (ip.startsWith("[") && ip.endsWith("]"))
						ip = ip.substring(1, ip.length() - 1);
				}
			}

			int comma = ip.indexOf(',');
			ip = (comma > -1 ? ip.substring(0, comma) : ip).trim();

			if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip))
				ip = "127.0.0.1";
			return ip;
		}

		String ip = req.getRemoteAddr();
		if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip))
			ip = "127.0.0.1";
		return ip;
	}

	@Override
	public UserVO findUserForPwdReset(String tokenRaw) {
		if (tokenRaw == null || tokenRaw.trim().length() == 0)
			return null;

		String tokenHash = VerifyUtil.sha256Hex(tokenRaw.trim());
		UserVO u = userMapper.selectByPwdResetTokenHash(tokenHash);
		if (u == null || isSocialAccount(u))
			return null;

		Date exp = u.getPwdResetExpiresDt();
		if (exp == null || exp.before(new Date()))
			return null;

		return u;
	}

	@Override
	public void resetPassword(String tokenRaw, String newPw) throws RuntimeException {
		if (tokenRaw == null || tokenRaw.trim().length() == 0) {
			throw new RuntimeException("RESET_INVALID");
		}
		if (newPw == null || newPw.length() == 0) {
			throw new RuntimeException("RESET_INVALID");
		}

		String tokenHash = VerifyUtil.sha256Hex(tokenRaw.trim());
		UserVO u = userMapper.selectByPwdResetTokenHash(tokenHash);
		if (u == null || isSocialAccount(u))
			throw new RuntimeException("RESET_INVALID");

		Date exp = u.getPwdResetExpiresDt();
		if (exp == null || exp.before(new Date())) {
			throw new RuntimeException("RESET_EXPIRED");
		}

		if (newPw.length() < 8 || newPw.length() > 50 || newPw.matches(".*\\s+.*")) {
			throw new RuntimeException("PW_WEAK");
		}

		String pwHash = BCrypt.hashpw(newPw, BCrypt.gensalt());

		Map<String, Object> p = new HashMap<String, Object>();
		p.put("userId", u.getUserId());
		p.put("passwordHash", pwHash);

		int updated = userMapper.updatePasswordHashByUserId(p);
		if (updated == 0)
			throw new RuntimeException("RESET_INVALID");

		userMapper.clearPasswordResetTokenByUserId(u.getUserId());
	}

	private void logLoginFail(String tryUserId, String realUserId, String reason, HttpServletRequest req) {
		LoginFailLogVO log = new LoginFailLogVO();
		log.setTryUserId(tryUserId);
		log.setUserId(realUserId);
		log.setFailReason(reason);
		log.setIpAddr(getClientIp(req));

		String ua = req.getHeader("User-Agent");
		if (ua != null && ua.length() > 300)
			ua = ua.substring(0, 300);
		log.setUserAgent(ua);

		userMapper.insertLoginFailLog(log);
	}

	/** Q&A 답변 알림 메일 조회: 소셜 더미/탈퇴 이메일은 안전하게 제외 */
	@Override
	public String selectEmailByUserId(String userId) throws Exception {
		String emailEnc = userMapper.selectEmailEncByUserId(userId);
		if (emailEnc == null || emailEnc.length() == 0)
			return null;
		String decrypted = cryptoUtil.decrypt(emailEnc);
		if (decrypted == null || decrypted.startsWith("SOCIAL:") || decrypted.startsWith("WITHDRAWN:")) {
			return null;
		}
		return decrypted;
	}

	@Override
	public String selectEmailHashByUserId(String userId) {
		return userMapper.selectEmailHashByUserId(userId);
	}
}