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

  @Resource(name="userMapper")
  private UserMapper userMapper;

  @Resource(name="cryptoUtil")
  private CryptoUtil cryptoUtil; // 너가 쓰는 암복호화 유틸 있다고 가정

  @Override
  public UserVO selectMyInfo(String userId) {
    UserVO u = userMapper.selectMyPageInfo(userId);
    if (u == null) return null;

    // 화면 표시용 복호화 (DB는 암호문 유지)
    if (u.getEmailEnc() != null) {
      try {
		u.setEmail(cryptoUtil.decrypt(u.getEmailEnc()));
	} catch (Exception e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}
    }
    if (u.getPhoneEnc() != null) {
      try {
		u.setPhone(cryptoUtil.decrypt(u.getPhoneEnc()));
	} catch (Exception e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}
    }
    return u;
  }

  @Override
  public void changePassword(String userId, String currentPassword, String newPassword) {
    String pwHash = userMapper.selectPasswordHash(userId);
    if (pwHash == null) throw new RuntimeException("회원 정보를 찾을 수 없습니다.");

    // 너가 올린 BCrypt checkpw 사용
    if (!BCrypt.checkpw(currentPassword, pwHash)) {
      throw new RuntimeException("현재 비밀번호가 올바르지 않습니다.");
    }

    String newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt());
    int upd = userMapper.updatePasswordHash(userId, newHash);
    if (upd != 1) throw new RuntimeException("비밀번호 변경에 실패했습니다.");
  }

  @Override
  public void withdraw(String userId, String password) {
    String pwHash = userMapper.selectPasswordHash(userId);
    if (pwHash == null) throw new RuntimeException("회원 정보를 찾을 수 없습니다.");

    if (!BCrypt.checkpw(password, pwHash)) {
      throw new RuntimeException("비밀번호가 올바르지 않습니다.");
    }

    userMapper.deactivateUser(userId);
  }
}
