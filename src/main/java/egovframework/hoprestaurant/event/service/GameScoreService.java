package egovframework.hoprestaurant.event.service;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import egovframework.hoprestaurant.vo.UserVO;

public interface GameScoreService {

    String GAME_CODE = "FRY_TIMER";
    String SESSION_PENDING_KEY = "PENDING_GAME_SCORE";

    @SuppressWarnings("rawtypes")
    List selectTopScores();

    /** 회원 본인 최고 점수 + 전체 순위 정보 (게임 페이지 · 마이페이지 공용) */
    @SuppressWarnings("rawtypes")
    Map selectMyRankInfo(String userId);

    int selectExpectedRank(int score, long playTimeMs);

    /** 비회원 랜덤 닉네임 즉시 등록 (생성된 scoreId, nickname, rank 반환) */
    @SuppressWarnings("rawtypes")
    Map saveGuestScore(int score, long playTimeMs, String ipHash);

    /** 회원 최고 점수 UPSERT (신기록이면 true) */
    boolean saveHighScore(UserVO user, int score, long playTimeMs, String ipHash);

    /** 세션의 PENDING_GAME_SCORE를 회원 계정으로 승계 (임시 비회원 기록은 삭제) */
    boolean consumePendingScore(Object pendingObj, UserVO loginUser);

    Object extractPendingScore(HttpSession session);
}