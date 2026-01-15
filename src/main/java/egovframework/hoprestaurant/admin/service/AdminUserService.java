package egovframework.hoprestaurant.admin.service;

import java.util.List;
import java.util.Map;

import egovframework.hoprestaurant.vo.AdminUserVO;

public interface AdminUserService {
	List<AdminUserVO> selectAdminUserList(Map<String, Object> param) throws Exception;

	int selectAdminUserCount(Map<String, Object> param) throws Exception;

	void updateUserRole(String userId, String role) throws Exception;

	void updateUserUseYn(String userId, String useYn) throws Exception;

	void unlockUser(String userId) throws Exception;
}
