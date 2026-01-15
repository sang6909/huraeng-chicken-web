package egovframework.hoprestaurant.admin.service.impl;

import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import egovframework.hoprestaurant.admin.service.AdminUserService;
import egovframework.hoprestaurant.mapper.AdminUserMapper;
import egovframework.hoprestaurant.vo.AdminUserVO;

@Service("adminUserService")
public class AdminUserServiceImpl implements AdminUserService {

	@Resource(name = "adminUserMapper")
	private AdminUserMapper adminUserMapper;

	@Override
	public List<AdminUserVO> selectAdminUserList(Map<String, Object> param) throws Exception {
		return adminUserMapper.selectAdminUserList(param);
	}

	@Override
	public int selectAdminUserCount(Map<String, Object> param) throws Exception {
		return adminUserMapper.selectAdminUserCount(param);
	}

	@Override
	public void updateUserRole(String userId, String role) throws Exception {
		adminUserMapper.updateUserRole(userId, role);
	}

	@Override
	public void updateUserUseYn(String userId, String useYn) throws Exception {
		adminUserMapper.updateUserUseYn(userId, useYn);
	}

	@Override
	public void unlockUser(String userId) throws Exception {
		adminUserMapper.unlockUser(userId);
	}
}
