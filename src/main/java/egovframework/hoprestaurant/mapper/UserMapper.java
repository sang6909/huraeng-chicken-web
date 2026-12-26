package egovframework.hoprestaurant.mapper;

import java.util.Date;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import egovframework.hoprestaurant.vo.LoginFailLogVO;
import egovframework.hoprestaurant.vo.UserVO;

public interface UserMapper {
	int insertUser(UserVO vo);

	int insertSocialUser(UserVO vo);

	String selectUseYnByUserId(String userId);

	void reactivateUser(UserVO vo);

	int reactivateSocialUser(UserVO vo);

	UserVO selectByUserId(String userId);

	UserVO selectByOAuth(@Param("oauthProvider") String oauthProvider, @Param("oauthId") String oauthId);

	UserVO selectByEmailHash(String emailHash);

	int countActiveByEmailHash(String emailHash);

	// 인증 링크 클릭 처리
	int verifyEmailByTokenHash(String tokenHash);

	// 재발송용(토큰 갱신)
	int updateVerifyTokenByEmailHash(UserVO vo);

	int countByUserId(String userId);

	int countByEmailHash(String emailHash);

	UserVO selectLoginUserById(String userId);

	String selectEmailVerifiedYnByEmailHash(String emailHash);

	UserVO selectForResendByEmailHash(String emailHash);

	int increaseLoginFailAndLock(String userId);

	int resetLoginFail(String userId);

	int updateLastLogin(Map<String, Object> param);

	Date selectLastVerifySentDtByEmailHash(String emailHash);

	UserVO selectMyPageInfo(String userId);

	String selectPasswordHash(String userId);

	int updatePasswordHash(@Param("userId") String userId, @Param("passwordHash") String passwordHash);

	int deactivateUser(String userId);

	int updatePasswordResetToken(Map<String, Object> p);

	UserVO selectByPwdResetTokenHash(String tokenHash);

	int updatePasswordHashByUserId(Map<String, Object> p);

	int clearPasswordResetTokenByUserId(String userId);

	void insertLoginFailLog(LoginFailLogVO vo);

	String selectUserIdByEmailHash(String emailHash);

	String selectEmailEncByUserId(@Param("userId") String userId);

	String selectEmailHashByUserId(@Param("userId") String userId);
}