package egovframework.hoprestaurant.event.service.impl;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Service;

import egovframework.hoprestaurant.event.service.GameScoreService;
import egovframework.hoprestaurant.mapper.GameScoreMapper;
import egovframework.hoprestaurant.vo.UserVO;

@Service("gameScoreService")
public class GameScoreServiceImpl implements GameScoreService {

    private static final String[] GUEST_ADJECTIVES = {
        "바삭한", "황금빛", "겉바속촉", "시원한", "따끈한",
        "갓튀긴", "고소한", "담백한", "만수6동", "퇴근길"
    };

    private static final String[] GUEST_NOUNS = {
        "닭다리", "치킨왕", "튀김장인", "생맥주", "후라이드",
        "양념치킨", "치맥러", "단골손님", "수족관손님", "호프마스터"
    };

    @Resource(name = "gameScoreMapper")
    private GameScoreMapper gameScoreMapper;

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public List selectTopScores() {
        List list = gameScoreMapper.selectTopScores(GAME_CODE);
        if (list != null) {
            for (Object obj : list) {
                if (obj instanceof Map) {
                    Map row = (Map) obj;
                    String memberYn = String.valueOf(row.get("memberYn"));
                    Object rawNick = row.get("nickname");
                    String nickStr = (rawNick == null) ? "" : String.valueOf(rawNick);

                    // 회원만 가운데 익명 마스킹 (비회원 랜덤 닉네임은 그대로 노출)
                    if ("Y".equals(memberYn)) {
                        row.put("nickname", maskNickname(nickStr));
                    }
                }
            }
        }
        return list;
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public Map selectMyRankInfo(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return null;
        }
        Map my = gameScoreMapper.selectMyScore(GAME_CODE, userId);
        if (my == null) {
            return null;
        }

        int score = toInt(my.get("score"));
        long playTimeMs = toLong(my.get("playTimeMs"));
        int rank = gameScoreMapper.selectExpectedRank(GAME_CODE, score, playTimeMs);

        Map result = new LinkedHashMap();
        result.put("score", Integer.valueOf(score));
        result.put("rank", Integer.valueOf(rank));
        result.put("inTop20", Boolean.valueOf(rank <= 20));
        result.put("regDt", my.get("regDt"));
        return result;
    }

    @Override
    public int selectExpectedRank(int score, long playTimeMs) {
        long safeTime = Math.min(Math.max(playTimeMs, 0L), 600000L);
        return gameScoreMapper.selectExpectedRank(GAME_CODE, score, safeTime);
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public Map saveGuestScore(int score, long playTimeMs, String ipHash) {
        Map res = new LinkedHashMap();
        long safeTime = Math.min(Math.max(playTimeMs, 0L), 600000L);

        if (score <= 0 || score > 200000) {
            res.put("saved", Boolean.FALSE);
            res.put("rank", Integer.valueOf(selectExpectedRank(Math.max(0, score), safeTime)));
            return res;
        }

        String randomNick = generateGuestNickname();
        Map param = new HashMap();
        param.put("gameCode", GAME_CODE);
        param.put("nickname", randomNick);
        param.put("score", Integer.valueOf(score));
        param.put("playTimeMs", Long.valueOf(safeTime));
        param.put("ipHash", ipHash == null ? "" : ipHash);

        gameScoreMapper.insertGuestScore(param);
        gameScoreMapper.deleteOldGuestScores(GAME_CODE);

        int rank = gameScoreMapper.selectExpectedRank(GAME_CODE, score, safeTime);
        res.put("saved", Boolean.TRUE);
        res.put("scoreId", param.get("scoreId"));
        res.put("nickname", randomNick);
        res.put("rank", Integer.valueOf(rank));
        return res;
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public boolean saveHighScore(UserVO user, int score, long playTimeMs, String ipHash) {
        if (user == null || user.getUserId() == null || user.getUserId().trim().isEmpty()) {
            return false;
        }
        if (score < 0 || score > 200000) {
            return false;
        }

        String nick = user.getUserName();
        if (nick == null || nick.trim().isEmpty()) {
            nick = "후랭크회원";
        }
        nick = nick.trim().replaceAll("[\\r\\n\\t]", "");
        if (nick.length() > 12) {
            nick = nick.substring(0, 12);
        }

        Map param = new HashMap();
        param.put("gameCode", GAME_CODE);
        param.put("userId", user.getUserId());
        param.put("nickname", nick);
        param.put("score", Integer.valueOf(score));
        param.put("playTimeMs", Long.valueOf(Math.min(Math.max(playTimeMs, 0L), 600000L)));
        param.put("ipHash", ipHash == null ? "" : ipHash);

        int affected = gameScoreMapper.mergeHighScore(param);
        return affected > 0;
    }

    @Override
    @SuppressWarnings("rawtypes")
    public boolean consumePendingScore(Object pendingObj, UserVO loginUser) {
        if (!(pendingObj instanceof Map) || loginUser == null) {
            return false;
        }
        try {
            Map p = (Map) pendingObj;
            Object scoreObj = p.get("score");
            Object timeObj = p.get("playTimeMs");
            Object ipHashObj = p.get("ipHash");
            Object guestIdObj = p.get("guestScoreId");

            if (!(scoreObj instanceof Number) || !(timeObj instanceof Number)) {
                return false;
            }
            int score = ((Number) scoreObj).intValue();
            long playTimeMs = ((Number) timeObj).longValue();
            String ipHash = (ipHashObj instanceof String) ? (String) ipHashObj : "";

            saveHighScore(loginUser, score, playTimeMs, ipHash);

            // 방금 등록된 비회원 임시 기록이 있으면 삭제해 중복 노출 방지
            if (guestIdObj instanceof Number) {
                gameScoreMapper.deleteGuestScoreById(Long.valueOf(((Number) guestIdObj).longValue()));
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Object extractPendingScore(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object pending = session.getAttribute(SESSION_PENDING_KEY);
        session.removeAttribute(SESSION_PENDING_KEY);
        return pending;
    }

    private String generateGuestNickname() {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        String adj = GUEST_ADJECTIVES[rnd.nextInt(GUEST_ADJECTIVES.length)];
        String noun = GUEST_NOUNS[rnd.nextInt(GUEST_NOUNS.length)];
        int num = rnd.nextInt(10, 100);
        return adj + " " + noun + " #" + num;
    }

    private String maskNickname(String raw) {
        if (raw == null) {
            return "***";
        }
        String s = raw.trim();
        int len = s.length();
        if (len <= 1) {
            return "*";
        }
        if (len == 2) {
            return s.charAt(0) + "*";
        }
        if (len == 3) {
            return s.charAt(0) + "*" + s.charAt(2);
        }
        if (len == 4) {
            return s.charAt(0) + "**" + s.charAt(3);
        }
        int stars = Math.min(len - 2, 4);
        StringBuilder sb = new StringBuilder();
        sb.append(s.charAt(0));
        for (int i = 0; i < stars; i++) {
            sb.append('*');
        }
        sb.append(s.charAt(len - 1));
        return sb.toString();
    }

    private int toInt(Object o) {
        return (o instanceof Number) ? ((Number) o).intValue() : 0;
    }

    private long toLong(Object o) {
        return (o instanceof Number) ? ((Number) o).longValue() : 0L;
    }
}