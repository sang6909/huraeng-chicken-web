package egovframework.hoprestaurant.user.service;

import javax.servlet.http.HttpServletRequest;

import egovframework.hoprestaurant.vo.UserVO;

public interface UserService {
	/** 가입 처리 + 인증 메일 발송 시도 (반환값: 인증 메일 발송 성공 여부) */
	boolean join(UserVO vo, HttpServletRequest req) throws Exception;

	boolean verifyEmail(String tokenRaw) throws Exception;

	void resendVerify(String email, HttpServletRequest req) throws Exception;

	String isUserIdAvailable(String userId) throws Exception;

	boolean isEmailAvailable(String email) throws Exception;

	UserVO login(String userId, String password, HttpServletRequest req);

	void resendVerifyEmailByEmail(String email, HttpServletRequest req);

	void resendVerifyEmailPending(HttpServletRequest req);

	void sendPasswordReset(String email, HttpServletRequest req);

	UserVO findUserForPwdReset(String tokenRaw);

	void resetPassword(String tokenRaw, String newPw) throws RuntimeException;

	void findIdByEmail(String email, HttpServletRequest req);

	String selectEmailByUserId(String userId) throws Exception;

	String selectEmailHashByUserId(String userId) throws Exception;
}