package egovframework.hoprestaurant.user.service.impl;


import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import egovframework.hoprestaurant.mapper.MailSendLogMapper;
import egovframework.hoprestaurant.mapper.UserMapper;
import egovframework.hoprestaurant.user.service.CryptoUtil;
import egovframework.hoprestaurant.user.service.MailService;
import egovframework.hoprestaurant.user.service.UserService;
import egovframework.hoprestaurant.user.util.VerifyUtil;
import egovframework.hoprestaurant.vo.LoginFailLogVO;
import egovframework.hoprestaurant.vo.UserVO;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

@Service("userService")
public class UserServiceImpl implements UserService {

	  @Resource(name="userMapper")
	  private UserMapper userMapper;

	  @Resource(name="mailService")
	  private MailService mailService;

	  @Resource(name="cryptoUtil")
	  private CryptoUtil cryptoUtil;
	  
	  @Resource(name="mailSendLogMapper")
	  private MailSendLogMapper mailSendLogMapper;	  

	// 가입 + 인증메일 발송
	  public void join(UserVO vo, HttpServletRequest req) throws Exception {

	    // 1) 입력 정규화/해시
	    String normEmail = VerifyUtil.normalizeEmail(vo.getEmail());
	    String emailHash = VerifyUtil.sha256Hex(normEmail);

	    vo.setEmailHash(emailHash);
	    vo.setEmailEnc(cryptoUtil.encrypt(normEmail));

	    if (vo.getPhone() != null && vo.getPhone().trim().length() > 0) {
	      String normPhone = vo.getPhone().trim();
	      vo.setPhoneHash(VerifyUtil.sha256Hex(normPhone));
	      vo.setPhoneEnc(cryptoUtil.encrypt(normPhone));
	    } else {
	      // 폰 미입력 시 (재가입 복구에서 기존 값이 남아있을 수도 있으니) 명시적으로 null
	      vo.setPhoneEnc(null);
	      vo.setPhoneHash(null);
	    }

	    // 2) 비번 해시
	    vo.setPasswordHash(BCrypt.hashpw(vo.getPassword(), BCrypt.gensalt()));

	    // 3) 토큰 생성
	    String tokenRaw  = VerifyUtil.generateTokenRawHex(32);
	    String tokenHash = VerifyUtil.sha256Hex(tokenRaw);

	    vo.setEmailVerifyTokenHash(tokenHash);
	    vo.setEmailVerifySentDt(new Date());
	    vo.setEmailVerifyExpiresDt(expireAfterHours(24));

	    // ✅ 4) DB 저장: 신규/재가입 분기
	    String useYn = userMapper.selectUseYnByUserId(vo.getUserId());

	    if (useYn == null) {
	      // 신규
	      userMapper.insertUser(vo);
	    } else if ("Y".equals(useYn)) {
	      // 활성 계정 존재
	      throw new RuntimeException("DUP_USERID");
	    } else {
	      // 탈퇴 계정 존재 -> 재가입(복구)
	      userMapper.reactivateUser(vo);
	    }

	    // 5) 메일 발송(원문 토큰 포함 링크)
	    String verifyLink = buildVerifyLink(req, tokenRaw);

	    try {
	      mailService.sendVerifyEmail(normEmail, verifyLink);

	      // 6) 발송 성공 로그
	      Map<String, Object> p = new HashMap<String, Object>();
	      p.put("emailHash", emailHash);
	      p.put("ipAddr", getClientIp(req));
	      mailSendLogMapper.insertVerifyMailLog(p);

	    } catch (Exception e) {
	    	//계정은 있는데 메일 인증이 안되어있을 때
	      e.printStackTrace();
	      throw new RuntimeException("MAIL_SEND_FAILED");
	    }
	  }


  // 링크 클릭 인증
  public boolean verifyEmail(String tokenRaw) throws Exception {
    if (tokenRaw == null || tokenRaw.length() < 20) return false;

    String tokenHash = VerifyUtil.sha256Hex(tokenRaw);
    int updated = userMapper.verifyEmailByTokenHash(tokenHash);
    return updated == 1;
  }

  // 재발송: 이메일 입력받아 토큰 갱신 후 발송
  public void resendVerify(String email, HttpServletRequest req) throws Exception {
    // 보안: 존재여부를 외부에 드러내지 않기 위해 "항상 성공처럼" 처리할 거라
    // 여기서도 내부적으로만 처리하고, 없으면 그냥 종료.
    String normEmail = VerifyUtil.normalizeEmail(email);
    String emailHash = VerifyUtil.sha256Hex(normEmail);

    UserVO u = userMapper.selectByEmailHash(emailHash);
    if (u == null) return;
    if ("Y".equals(u.getEmailVerifiedYn())) return;

    // (선택) 쿨타임 체크를 하고 싶으면 여기서 u.getEmailVerifySentDt() 확인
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
	  if (userId == null || userId.trim().length() == 0) return "INVALID";

      String useYn = userMapper.selectUseYnByUserId(userId.trim());

      if (useYn == null) return "NONE";      // 아예 없음
      if ("Y".equals(useYn)) return "ACTIVE"; // 사용중
      return "WITHDRAWN";                    // 탈퇴
  }

  @Override
  public boolean isEmailAvailable(String email) {
      if (email == null || email.trim().length() == 0) {
          return false;
      }

      // 이메일 정규화 + 해시
      String normEmail = VerifyUtil.normalizeEmail(email);
      String emailHash = VerifyUtil.sha256Hex(normEmail);

      int cnt = userMapper.countByEmailHash(emailHash);
      return cnt == 0;
  }
  
	  @Override
	  public void resendVerifyEmailByEmail(String email, HttpServletRequest req) {
		  if (email == null) return;

		  String normEmail = email.trim().toLowerCase();
		  if (normEmail.length() == 0) return;

		  String emailHash = VerifyUtil.sha256Hex(normEmail);

		  // 공통 로직 호출
		  resendVerifyEmailByEmailHash(emailHash, normEmail, req);
	  }
	  
	  @Override
	  public void resendVerifyEmailPending(HttpServletRequest req) {
	    HttpSession session = req.getSession(false);
	    if (session == null) throw new RuntimeException("NO_PENDING");

	    String emailHash = (String) session.getAttribute("PENDING_VERIFY_EMAIL_HASH");
	    if (emailHash == null || emailHash.length() == 0) throw new RuntimeException("NO_PENDING");

	    // DB에서 이메일 꺼내기(클라에서 안 받으니까)
	    UserVO u = userMapper.selectByEmailHash(emailHash);
	    if (u == null) throw new RuntimeException("NO_PENDING");

	    String toEmail;
	    try {
	      toEmail = cryptoUtil.decrypt(u.getEmailEnc());
	    } catch (Exception e) {
	      throw new RuntimeException("NO_PENDING");
	    }

	    // 공통 로직 호출
	    resendVerifyEmailByEmailHash(emailHash, toEmail, req);
	  }	  
	  
	  private void resendVerifyEmailByEmailHash(String emailHash, String toEmail, HttpServletRequest req) {
		  if (emailHash == null || emailHash.length() == 0) return;

		  // 1) 하루 5회 제한
		  int cnt = mailSendLogMapper.countTodayVerifyMail(emailHash);
		  if (cnt >= 5) throw new RuntimeException("MAIL_LIMIT_EXCEEDED");

		  // 2) 1분 쿨타임
		  Date lastSent = userMapper.selectLastVerifySentDtByEmailHash(emailHash);
		  if (lastSent != null) {
		    long elapsedSec = (System.currentTimeMillis() - lastSent.getTime()) / 1000L;
		    long remain = 60L - elapsedSec;
		    if (remain > 0) throw new RuntimeException("MAIL_COOLDOWN:" + remain);
		  }

		  // 3) 미인증/사용중 + 1분조건 포함 조회
		  UserVO u = userMapper.selectForResendByEmailHash(emailHash);
		  if (u == null) return;

		  // 4) 토큰 발급 (DB엔 해시)
		  String tokenRaw  = VerifyUtil.generateTokenRawHex(32);
		  String tokenHash = VerifyUtil.sha256Hex(tokenRaw);

		  UserVO param = new UserVO();
		  param.setEmailHash(emailHash);
		  param.setEmailVerifyTokenHash(tokenHash);

		  int updated = userMapper.updateVerifyTokenByEmailHash(param);
		  if (updated == 0) return;

		  // 5) 링크 생성
		  String verifyLink = buildVerifyLink(req, tokenRaw);

		  // 6) 메일 발송 + 로그
		  try {
		    mailService.sendVerifyEmail(toEmail, verifyLink);

		    Map<String, Object> p = new HashMap<>();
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

	    if (email == null) return;

	    String normEmail = VerifyUtil.normalizeEmail(email);
	    if (normEmail.length() == 0) return;

	    String emailHash = VerifyUtil.sha256Hex(normEmail);

	    // 🔥 계정 존재 여부 노출 금지
	    UserVO u = userMapper.selectByEmailHash(emailHash);
	    if (u == null) return;

	    // 사용중 계정만
	    if (!"Y".equals(u.getUseYn())) return;

	    sendPasswordResetByEmailHash(emailHash, u, normEmail, req);
	  }	  
	  
	  private void sendPasswordResetByEmailHash(String emailHash, UserVO u, String toEmail, HttpServletRequest req) {

		// 1) 하루 5회 제한 (새 로그 테이블 or 공용)
		int cnt = mailSendLogMapper.countTodayPwdResetMail(emailHash);
		if (cnt >= 5) return; // 🔥 예외 던지지 않음 (존재 숨김)
		
		// 2) 쿨타임 1분
		Date lastSent = mailSendLogMapper.selectLastPwdResetSentDt(emailHash);
		if (lastSent != null) {
		long elapsed = (System.currentTimeMillis() - lastSent.getTime()) / 1000L;
		if (elapsed < 60) return;
		}
		
		// 3) 토큰 발급
		String tokenRaw  = VerifyUtil.generateTokenRawHex(32);
		String tokenHash = VerifyUtil.sha256Hex(tokenRaw);
		
		// 4) 만료시간 (30분)
		Date expireDt = new Date(System.currentTimeMillis() + 30 * 60 * 1000L);
		
		// 5) DB 저장
		Map<String, Object> p = new HashMap<>();
		p.put("userId", u.getUserId());
		p.put("tokenHash", tokenHash);
		p.put("expireDt", expireDt);
		
		int updated = userMapper.updatePasswordResetToken(p);
		if (updated == 0) return;
		
		// 6) 링크 생성
		String resetLink = buildResetPwLink(req, tokenRaw);
		
		// 7) 메일 발송 + 로그
		try {
		mailService.sendResetPasswordMail(toEmail, resetLink);
		
		Map<String, Object> log = new HashMap<>();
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
		  String scheme = req.getScheme();
		  String serverName = req.getServerName();
		  int serverPort = req.getServerPort();
		  String contextPath = req.getContextPath();

		  boolean isDefaultPort =
		      ("http".equalsIgnoreCase(scheme) && serverPort == 80) ||
		      ("https".equalsIgnoreCase(scheme) && serverPort == 443);

		  String baseUrl = isDefaultPort
		      ? scheme + "://" + serverName
		      : scheme + "://" + serverName + ":" + serverPort;

		  return baseUrl + contextPath + pathWithQuery;
		}
  
	  private void sendFindIdByEmailHash(String emailHash, String toEmail, HttpServletRequest req) {
		  if (emailHash == null || emailHash.length() == 0) return;

		  // 1) 하루 5회 제한
		  int cnt = mailSendLogMapper.countTodayFindIdMail(emailHash);
		  if (cnt >= 5) throw new RuntimeException("MAIL_LIMIT_EXCEEDED");

		  // 2) 1분 쿨타임 (메일로그 기준)
		  Date lastSent = mailSendLogMapper.selectLastFindIdSentDt(emailHash);
		  if (lastSent != null) {
		    long elapsedSec = (System.currentTimeMillis() - lastSent.getTime()) / 1000L;
		    long remain = 60L - elapsedSec;
		    if (remain > 0) throw new RuntimeException("MAIL_COOLDOWN:" + remain);
		  }

		  // 3) 사용자 조회 (없으면 조용히 return: 존재여부 숨김)
		  String userId = userMapper.selectUserIdByEmailHash(emailHash);
		  if (userId == null) return;

		  // 4) 아이디 마스킹해서 발송(전체 노출 X)
		  String masked = maskUserId(userId);

		  try {
		    mailService.sendFindIdEmail(toEmail, masked);

		    Map<String, Object> p = new HashMap<>();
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
	    if (email == null) return;

	    String normEmail = VerifyUtil.normalizeEmail(email);
	    if (normEmail.length() == 0) return;

	    String emailHash = VerifyUtil.sha256Hex(normEmail);
	    // toEmail은 입력값 그대로 사용(정규화된 이메일로)
	    sendFindIdByEmailHash(emailHash, normEmail, req);
	  }
	  
	  private String maskUserId(String id){
		  if (id == null) return "";
		  int n = id.length();
		  if (n <= 3) return id.charAt(0) + "**";
		  int head = Math.min(2, n);
		  int tail = Math.min(3, n - head);
		  String a = id.substring(0, head);
		  String b = id.substring(n - tail);
		  return a + "****" + b;
		}	  
	 
	  // 로그인
	  @Override
	  public UserVO login(String userId, String password, HttpServletRequest req) {
	    if (userId == null || userId.trim().length() == 0) return null;
	    if (password == null || password.length() == 0) return null;

	    String uid = userId.trim();

	    UserVO u = userMapper.selectLoginUserById(uid);

	    // 1) 아이디 없음
	    if (u == null) {
	      logLoginFail(uid, null, "NO_USER", req);
	      return null;
	    }

	    // 2) 탈퇴/비활성
	    if (!"Y".equals(u.getUseYn())) {
	      // 탈퇴면 개인정보 null 처리할 거라 emailHash도 없을 수 있음. userId만 남기면 충분.
	      logLoginFail(uid, u.getUserId(), "WITHDRAWN", req);
	      return null;
	    }

	    // 3) 잠금 체크
	    Date now = new Date();
	    if (u.getLoginLockUntilDt() != null && u.getLoginLockUntilDt().after(now)) {
	      logLoginFail(uid, u.getUserId(), "LOCKED", req);
	      throw new RuntimeException("ACCOUNT_LOCKED");
	    }

	    // 4) 비밀번호 체크
	    if (!BCrypt.checkpw(password, u.getPasswordHash())) {
	      userMapper.increaseLoginFailAndLock(uid);
	      logLoginFail(uid, u.getUserId(), "BAD_PW", req);
	      return null;
	    }

	    // 비밀번호는 맞았음 -> 실패정보 초기화
	    userMapper.resetLoginFail(uid);

	    // 5) 이메일 인증 전이면 로그인 막기(정책)
	    if (!"Y".equals(u.getEmailVerifiedYn())) {
	      req.getSession(true).setAttribute("PENDING_VERIFY_EMAIL_HASH", u.getEmailHash());
	      logLoginFail(uid, u.getUserId(), "NOT_VERIFIED", req);
	      throw new RuntimeException("EMAIL_NOT_VERIFIED");
	    }

	    // 최근 로그인 기록
	    String ip = getClientIp(req);
	    java.util.Map<String, Object> p = new java.util.HashMap<String, Object>();
	    p.put("userId", uid);
	    p.put("lastLoginIp", ip);
	    userMapper.updateLastLogin(p);

	    // 보안상 passwordHash는 세션에 들고가지 않기
	    u.setPasswordHash(null);
	    u.setEmailVerifyTokenHash(null);
	    req.getSession(true).removeAttribute("PENDING_VERIFY_EMAIL_HASH");

	    return u;
	  }
	
	  //IP조회
	  private String getClientIp(HttpServletRequest req) {
	    String[] headers = {
	        "X-Forwarded-For",
	        "X-Real-IP",
	        "Forwarded",
	        "Proxy-Client-IP",
	        "WL-Proxy-Client-IP"
	    };

	    for (String h : headers) {
	        String ip = req.getHeader(h);
	        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) continue;

	        // Forwarded: for=1.2.3.4;proto=https;by=...
	        if ("Forwarded".equalsIgnoreCase(h)) {
	            int idx = ip.toLowerCase().indexOf("for=");
	            if (idx >= 0) {
	                ip = ip.substring(idx + 4);
	                int semi = ip.indexOf(';');
	                if (semi > -1) ip = ip.substring(0, semi);
	                ip = ip.replace("\"", "").trim();
	                if (ip.startsWith("[") && ip.endsWith("]")) ip = ip.substring(1, ip.length()-1); // IPv6 [::1]
	            }
	        }

	        int comma = ip.indexOf(',');
	        ip = (comma > -1 ? ip.substring(0, comma) : ip).trim();

	        // IPv6 loopback 표기 정리
	        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) ip = "127.0.0.1";
	        return ip;
	    }

	    String ip = req.getRemoteAddr();
	    if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) ip = "127.0.0.1";
	    return ip;
	}
  
  @Override
  public UserVO findUserForPwdReset(String tokenRaw) {

    if (tokenRaw == null || tokenRaw.trim().length() == 0) return null;

    String tokenHash = VerifyUtil.sha256Hex(tokenRaw.trim());

    UserVO u = userMapper.selectByPwdResetTokenHash(tokenHash);
    if (u == null) return null;

    // 만료 체크
    Date exp = u.getPwdResetExpiresDt();
    if (exp == null) return null;
    if (exp.before(new Date())) return null;

    return u; // 폼 띄울 수 있는 상태
  }
  
  @Override
  public void resetPassword(String tokenRaw, String newPw) throws RuntimeException {

    if (tokenRaw == null || tokenRaw.trim().length() == 0) {
      throw new RuntimeException("RESET_INVALID");
    }
    if (newPw == null || newPw.length() == 0) {
      throw new RuntimeException("RESET_INVALID");
    }

    // 1) 토큰 검증 (hash로 조회)
    String tokenHash = VerifyUtil.sha256Hex(tokenRaw.trim());
    UserVO u = userMapper.selectByPwdResetTokenHash(tokenHash);
    if (u == null) throw new RuntimeException("RESET_INVALID");

    // 2) 만료 체크
    Date exp = u.getPwdResetExpiresDt();
    if (exp == null || exp.before(new Date())) {
      throw new RuntimeException("RESET_EXPIRED");
    }

    // 3) 비밀번호 정책(최소만)
    // 필요하면 강화 가능
    if (newPw.length() < 8) {
      throw new RuntimeException("PW_WEAK");
    }

    // 4) 비밀번호 해시 저장
    String pwHash = BCrypt.hashpw(newPw, BCrypt.gensalt());

    Map<String, Object> p = new HashMap<String, Object>();
    p.put("userId", u.getUserId());
    p.put("passwordHash", pwHash);

    int updated = userMapper.updatePasswordHashByUserId(p);
    if (updated == 0) throw new RuntimeException("RESET_INVALID");

    // 5) 토큰 무효화 (재사용 방지)
    userMapper.clearPasswordResetTokenByUserId(u.getUserId());
  }  
  
  //로그인 실패 로그 추가
  private void logLoginFail(String tryUserId, String realUserId, String reason, HttpServletRequest req) {
	  LoginFailLogVO log = new LoginFailLogVO();
	  log.setTryUserId(tryUserId);
	  log.setUserId(realUserId);  // 계정 없으면 null
	  log.setFailReason(reason);

	  log.setIpAddr(getClientIp(req));

	  String ua = req.getHeader("User-Agent");
	  if (ua != null && ua.length() > 300) ua = ua.substring(0, 300);
	  log.setUserAgent(ua);

	  userMapper.insertLoginFailLog(log);
	}
  
	  @Override
	  public String selectEmailByUserId(String userId) throws Exception{
	    String emailEnc = userMapper.selectEmailEncByUserId(userId);
	    if (emailEnc == null || emailEnc.length() == 0) return null;
	    return cryptoUtil.decrypt(emailEnc); 
	  }
	
	  @Override
	  public String selectEmailHashByUserId(String userId) {
	    return userMapper.selectEmailHashByUserId(userId);
	  }
    
}
