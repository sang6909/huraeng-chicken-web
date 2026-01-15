package egovframework.hoprestaurant.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import egovframework.hoprestaurant.vo.AdminUserVO;

public interface AdminUserMapper {

	List<AdminUserVO> selectAdminUserList(Map<String, Object> param) throws Exception;

	int selectAdminUserCount(Map<String, Object> param) throws Exception;

	int updateUserRole(@Param("userId") String userId, @Param("role") String role) throws Exception;

	int updateUserUseYn(@Param("userId") String userId, @Param("useYn") String useYn) throws Exception;

	int unlockUser(@Param("userId") String userId) throws Exception;

}
