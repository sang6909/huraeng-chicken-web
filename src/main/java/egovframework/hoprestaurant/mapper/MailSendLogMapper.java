package egovframework.hoprestaurant.mapper;

import java.util.Date;
import java.util.Map;

public interface MailSendLogMapper {
	// 가입 인증 메일 횟수 카운트
	int countTodayVerifyMail(String emailHash);

	// 비밀번호 찾기 메일 횟수 카운트
	int countTodayPwdResetMail(String emailHash);

	// 가입 인증 메일 로그 저장
	int insertVerifyMailLog(Map<String, Object> param);

	// 비밀번호 찾기 메일 로그 저장
	int insertPwdResetMailLog(Map<String, Object> param);

	// 비밀번호 찾기 마지막 메일 발송일자 로그 조회
	Date selectLastPwdResetSentDt(String emailHash);

	// 아이디 찾기 메일 발송 횟수 조회
	int countTodayFindIdMail(String emailHash);

	// 마지막 메일 발송일자 로그 조회
	Date selectLastFindIdSentDt(String emailHash);

	// 아이디 찾기 메일 로그 저장
	int insertFindIdMailLog(Map<String, Object> param);

	// q&a답변 메일 횟수 조회
	int countTodayQnaAnswerMail(String emailHash);

	// q&a 답변 메일 로그 저장
	void insertQnaAnswerMailLog(Map<String, Object> param);

	// q&a 신규 게시글 등록 로그 저장
	void insertQnaNewMailLog(Map<String, Object> param);

}
