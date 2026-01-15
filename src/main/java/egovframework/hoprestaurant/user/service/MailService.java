package egovframework.hoprestaurant.user.service;

import egovframework.hoprestaurant.vo.BoardPostVO;

public interface MailService {
	void sendVerifyEmail(String toEmail, String verifyLink) throws Exception;

	void sendResetPasswordMail(String toEmail, String resetLink) throws Exception;

	void sendFindIdEmail(String toEmail, String resetLink) throws Exception;

	void sendQnaCreatedToAdmin(BoardPostVO vo) throws Exception;

	void sendQnaAnsweredToMember(String toEmail, BoardPostVO post, String answerContent) throws Exception;

	void sendQnaCreatedToAdminWithLog(BoardPostVO vo, String ipAddr);

	void sendQnaAnsweredToMemberWithLog(String userId, BoardPostVO post, String answerContent, String ipAddr);
}