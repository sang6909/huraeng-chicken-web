package egovframework.hoprestaurant.vo;

import java.io.Serializable;
import java.util.Date;

public class LoginFailLogVO implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long logId; // LOG_ID (시퀀스, insert에서는 보통 안씀)
	private String userId; // 실제 계정이 존재할 때만 (없으면 null)
	private String tryUserId; // 사용자가 입력한 아이디(항상 저장)
	private String failReason; // NO_USER / WITHDRAWN / LOCKED / BAD_PW / NOT_VERIFIED 등
	private String ipAddr; // IPv4/IPv6 (최대 45)
	private String userAgent; // 최대 300 추천
	private Date regDt; // REG_DT

	public Long getLogId() {
		return logId;
	}

	public void setLogId(Long logId) {
		this.logId = logId;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getTryUserId() {
		return tryUserId;
	}

	public void setTryUserId(String tryUserId) {
		this.tryUserId = tryUserId;
	}

	public String getFailReason() {
		return failReason;
	}

	public void setFailReason(String failReason) {
		this.failReason = failReason;
	}

	public String getIpAddr() {
		return ipAddr;
	}

	public void setIpAddr(String ipAddr) {
		this.ipAddr = ipAddr;
	}

	public String getUserAgent() {
		return userAgent;
	}

	public void setUserAgent(String userAgent) {
		this.userAgent = userAgent;
	}

	public Date getRegDt() {
		return regDt;
	}

	public void setRegDt(Date regDt) {
		this.regDt = regDt;
	}
}