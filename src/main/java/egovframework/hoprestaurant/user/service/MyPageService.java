package egovframework.hoprestaurant.user.service;

import egovframework.hoprestaurant.vo.UserVO;

public interface MyPageService {
	UserVO selectMyInfo(String userId);

	void changePassword(String userId, String currentPassword, String newPassword);

	void withdraw(String userId, String password);
}