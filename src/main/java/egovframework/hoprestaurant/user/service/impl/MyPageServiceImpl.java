package egovframework.hoprestaurant.user.service.impl;

import javax.annotation.Resource;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

import egovframework.hoprestaurant.mapper.UserMapper;
import egovframework.hoprestaurant.user.service.CryptoUtil;
import egovframework.hoprestaurant.user.service.MyPageService;
import egovframework.hoprestaurant.vo.UserVO;

@Service("myPageService")
public class MyPageServiceImpl implements MyPageService {

	@Resource(name = "userMapper")
	private UserMapper userMapper;

	@Resource(name = "cryptoUtil")
	private CryptoUtil cryptoUtil;

	private boolean isSocialAccount(UserVO u) {
		return u != null && u.getOauthProvider() != null && !"LOCAL".equalsIgnoreCase(u.getOauthProvider());
	}

	@Override
	public UserVO selectMyInfo(String userId) {
		UserVO u = userMapper.selectMyPageInfo(userId);
		if (u == null)
			return null;

		if (u.getEmailEnc() != null) {
			try {
				String dec = cryptoUtil.decrypt(u.getEmailEnc());
				if (dec != null && !dec.startsWith("SOCIAL:") && !dec.startsWith("WITHDRAWN:")) {
					u.setEmail(dec);
				} else {
					u.setEmail(null);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		if (u.getPhoneEnc() != null) {
			try {
				u.setPhone(cryptoUtil.decrypt(u.getPhoneEnc()));
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return u;
	}

	@Override
	public void changePassword(String userId, String currentPassword, String newPassword) {
		UserVO u = userMapper.selectByUserId(userId);
		if (u == null || !"Y".equals(u.getUseYn())) {
			throw new RuntimeException("회원 정보를 찾을 수 없습니다.");
		}
		if (isSocialAccount(u)) {
			throw new RuntimeException("소셜 간편가입 계정은 비밀번호를 변경할 수 없습니다.");
		}

		String pwHash = u.getPasswordHash();
		if (pwHash == null || currentPassword == null || !BCrypt.checkpw(currentPassword, pwHash)) {
			throw new RuntimeException("현재 비밀번호가 올바르지 않습니다.");
		}

		String newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt());
		int upd = userMapper.updatePasswordHash(userId, newHash);
		if (upd != 1) {
			throw new RuntimeException("비밀번호 변경에 실패했습니다.");
		}
	}

	@Override
	public void withdraw(String userId, String password) {
		UserVO u = userMapper.selectByUserId(userId);
		if (u == null || !"Y".equals(u.getUseYn())) {
			throw new RuntimeException("회원 정보를 찾을 수 없습니다.");
		}

		if (!isSocialAccount(u)) {
			if (password == null || password.isEmpty() || u.getPasswordHash() == null
					|| !BCrypt.checkpw(password, u.getPasswordHash())) {
				throw new RuntimeException("비밀번호가 올바르지 않습니다.");
			}
		}

		userMapper.deactivateUser(userId);
	}
}