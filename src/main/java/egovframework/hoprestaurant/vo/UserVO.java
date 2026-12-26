package egovframework.hoprestaurant.vo;

import java.util.Date;

public class UserVO {
	private String userId;
	private String userName;

	private String email; // 화면 입력용(평문)
	private String emailEnc; // DB 저장용
	private String emailHash; // DB 저장용(CHAR64)

	private String phone; // 화면 입력용(평문, 선택)
	private String phoneEnc;
	private String phoneHash;

	private String password; // 화면 입력용(평문)
	private String passwordHash; // DB 저장용

	private String role;
	private String useYn;

	// 소셜 로그인 구분 (LOCAL / KAKAO / NAVER)
	private String oauthProvider;
	private String oauthId;

	private String emailVerifiedYn;
	private String emailVerifyTokenHash;
	private String pwdResetTokenHash;
	private Date emailVerifyExpiresDt;
	private Date pwdResetExpiresDt;
	private Date emailVerifySentDt;
	private Date emailVerifiedDt;

	private Date regDt;
	private Date updDt;

	// 로그인 보안/운영
	private Integer loginFailCnt;
	private Date loginLockUntilDt;
	private Date lastLoginDt;
	private String lastLoginIp;

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getEmailEnc() {
		return emailEnc;
	}

	public void setEmailEnc(String emailEnc) {
		this.emailEnc = emailEnc;
	}

	public String getEmailHash() {
		return emailHash;
	}

	public void setEmailHash(String emailHash) {
		this.emailHash = emailHash;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getPhoneEnc() {
		return phoneEnc;
	}

	public void setPhoneEnc(String phoneEnc) {
		this.phoneEnc = phoneEnc;
	}

	public String getPhoneHash() {
		return phoneHash;
	}

	public void setPhoneHash(String phoneHash) {
		this.phoneHash = phoneHash;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public String getUseYn() {
		return useYn;
	}

	public void setUseYn(String useYn) {
		this.useYn = useYn;
	}

	public String getOauthProvider() {
		return oauthProvider;
	}

	public void setOauthProvider(String oauthProvider) {
		this.oauthProvider = oauthProvider;
	}

	public String getOauthId() {
		return oauthId;
	}

	public void setOauthId(String oauthId) {
		this.oauthId = oauthId;
	}

	public String getEmailVerifiedYn() {
		return emailVerifiedYn;
	}

	public void setEmailVerifiedYn(String emailVerifiedYn) {
		this.emailVerifiedYn = emailVerifiedYn;
	}

	public String getEmailVerifyTokenHash() {
		return emailVerifyTokenHash;
	}

	public void setEmailVerifyTokenHash(String emailVerifyTokenHash) {
		this.emailVerifyTokenHash = emailVerifyTokenHash;
	}

	public Date getEmailVerifyExpiresDt() {
		return emailVerifyExpiresDt;
	}

	public void setEmailVerifyExpiresDt(Date emailVerifyExpiresDt) {
		this.emailVerifyExpiresDt = emailVerifyExpiresDt;
	}

	public Date getEmailVerifySentDt() {
		return emailVerifySentDt;
	}

	public void setEmailVerifySentDt(Date emailVerifySentDt) {
		this.emailVerifySentDt = emailVerifySentDt;
	}

	public Date getEmailVerifiedDt() {
		return emailVerifiedDt;
	}

	public void setEmailVerifiedDt(Date emailVerifiedDt) {
		this.emailVerifiedDt = emailVerifiedDt;
	}

	public Date getRegDt() {
		return regDt;
	}

	public void setRegDt(Date regDt) {
		this.regDt = regDt;
	}

	public Date getUpdDt() {
		return updDt;
	}

	public void setUpdDt(Date updDt) {
		this.updDt = updDt;
	}

	public Integer getLoginFailCnt() {
		return loginFailCnt;
	}

	public void setLoginFailCnt(Integer loginFailCnt) {
		this.loginFailCnt = loginFailCnt;
	}

	public Date getLoginLockUntilDt() {
		return loginLockUntilDt;
	}

	public void setLoginLockUntilDt(Date loginLockUntilDt) {
		this.loginLockUntilDt = loginLockUntilDt;
	}

	public Date getLastLoginDt() {
		return lastLoginDt;
	}

	public void setLastLoginDt(Date lastLoginDt) {
		this.lastLoginDt = lastLoginDt;
	}

	public String getLastLoginIp() {
		return lastLoginIp;
	}

	public void setLastLoginIp(String lastLoginIp) {
		this.lastLoginIp = lastLoginIp;
	}

	public String getPwdResetTokenHash() {
		return pwdResetTokenHash;
	}

	public void setPwdResetTokenHash(String pwdResetTokenHash) {
		this.pwdResetTokenHash = pwdResetTokenHash;
	}

	public Date getPwdResetExpiresDt() {
		return pwdResetExpiresDt;
	}

	public void setPwdResetExpiresDt(Date pwdResetExpiresDt) {
		this.pwdResetExpiresDt = pwdResetExpiresDt;
	}
}