package egovframework.hoprestaurant.vo;

public class AdminUserVO {
	private String userId;
	private String userName;
	private String role; // USER/ADMIN
	private String useYn; // Y/N
	private String emailVerifiedYn; // Y/N
	private java.util.Date regDt;
	private java.util.Date lastLoginDt;
	private String lastLoginIp;
	private int loginFailCnt;
	private java.util.Date loginLockUntilDt;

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

	public String getEmailVerifiedYn() {
		return emailVerifiedYn;
	}

	public void setEmailVerifiedYn(String emailVerifiedYn) {
		this.emailVerifiedYn = emailVerifiedYn;
	}

	public java.util.Date getRegDt() {
		return regDt;
	}

	public void setRegDt(java.util.Date regDt) {
		this.regDt = regDt;
	}

	public java.util.Date getLastLoginDt() {
		return lastLoginDt;
	}

	public void setLastLoginDt(java.util.Date lastLoginDt) {
		this.lastLoginDt = lastLoginDt;
	}

	public String getLastLoginIp() {
		return lastLoginIp;
	}

	public void setLastLoginIp(String lastLoginIp) {
		this.lastLoginIp = lastLoginIp;
	}

	public int getLoginFailCnt() {
		return loginFailCnt;
	}

	public void setLoginFailCnt(int loginFailCnt) {
		this.loginFailCnt = loginFailCnt;
	}

	public java.util.Date getLoginLockUntilDt() {
		return loginLockUntilDt;
	}

	public void setLoginLockUntilDt(java.util.Date loginLockUntilDt) {
		this.loginLockUntilDt = loginLockUntilDt;
	}

}
