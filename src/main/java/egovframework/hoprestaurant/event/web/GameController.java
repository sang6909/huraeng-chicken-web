package egovframework.hoprestaurant.event.web;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.event.service.GameScoreService;
import egovframework.hoprestaurant.user.service.OAuthService;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
public class GameController {

    private static final String SESSION_TOKEN_KEY = "HR_GAME_START_MS";
    private static final String SESSION_LAST_SUBMIT_KEY = "HR_GAME_LAST_SUBMIT_MS";

    @Resource(name = "gameScoreService")
    private GameScoreService gameScoreService;

    @Resource(name = "oauthService")
    private OAuthService oauthService;

    @GetMapping("/event/game.do")
    public String gamePage(
            @RequestParam(value = "scoreSaved", required = false) String scoreSaved,
            HttpSession session,
            Model model) {

        session.setAttribute(SESSION_TOKEN_KEY, Long.valueOf(System.currentTimeMillis()));

        UserVO loginUser = getLoginUser(session);
        boolean isLogin = (loginUser != null);

        model.addAttribute("isLogin", Boolean.valueOf(isLogin));
        model.addAttribute("loginUser", loginUser);
        model.addAttribute("topScores", gameScoreService.selectTopScores());
        model.addAttribute("myScore", isLogin ? gameScoreService.selectMyRankInfo(loginUser.getUserId()) : null);
        model.addAttribute("scoreSaved", "Y".equals(scoreSaved) ? Boolean.TRUE : Boolean.FALSE);

        boolean kakaoEnabled = (oauthService != null && oauthService.isKakaoEnabled());
        boolean naverEnabled = (oauthService != null && oauthService.isNaverEnabled());
        model.addAttribute("kakaoLoginEnabled", Boolean.valueOf(kakaoEnabled));
        model.addAttribute("naverLoginEnabled", Boolean.valueOf(naverEnabled));

        LayoutUtil.apply(model, LayoutPage.EVENT_GAME);
        return "layout/subLayout";
    }

    @GetMapping("/event/game/start.do")
    @ResponseBody
    public Map<String, Object> startGame(HttpSession session) {
        long now = System.currentTimeMillis();
        session.setAttribute(SESSION_TOKEN_KEY, Long.valueOf(now));

        Map<String, Object> res = new LinkedHashMap<String, Object>();
        res.put("ok", Boolean.TRUE);
        res.put("startedAt", Long.valueOf(now));
        return res;
    }

    /**
     * 게임 종료 기록 처리
     * - 회원: USER_ID 기준 최고 점수 UPSERT + 전체 순위/TOP 20 반환
     * - 비회원: 랜덤 닉네임으로 즉시 랭킹 등록 + 세션(PENDING_GAME_SCORE) 보관(로그인 시 본인 계정으로 승계)
     */
    @PostMapping("/event/game/score.do")
    @ResponseBody
    @SuppressWarnings("rawtypes")
    public Map<String, Object> finishGame(
            @RequestParam("score") int score,
            @RequestParam("playTimeMs") long playTimeMs,
            @RequestParam(value = "stage", required = false, defaultValue = "1") int stage,
            HttpServletRequest request,
            HttpSession session) {

        Map<String, Object> res = new LinkedHashMap<String, Object>();
        long now = System.currentTimeMillis();

        Object startObj = session.getAttribute(SESSION_TOKEN_KEY);
        Object lastObj = session.getAttribute(SESSION_LAST_SUBMIT_KEY);

        if (startObj == null) {
            res.put("ok", Boolean.FALSE);
            res.put("message", "게임 시작 정보가 없습니다. 다시 플레이해 주세요.");
            return res;
        }

        if (lastObj != null && (now - ((Long) lastObj).longValue()) < 3000L) {
            res.put("ok", Boolean.FALSE);
            res.put("message", "잠시 후 다시 시도해 주세요.");
            return res;
        }

        long startedAt = ((Long) startObj).longValue();
        long elapsed = Math.max(playTimeMs, now - startedAt);
        long safeElapsed = Math.min(elapsed, 600000L);

        if (elapsed < 1500L || score < 0 || score > 200000) {
            res.put("ok", Boolean.FALSE);
            res.put("message", "유효하지 않은 기록입니다.");
            return res;
        }

        String ipHash = sha256(extractClientIp(request));
        UserVO loginUser = getLoginUser(session);

        session.setAttribute(SESSION_LAST_SUBMIT_KEY, Long.valueOf(now));
        session.removeAttribute(SESSION_TOKEN_KEY);

        if (loginUser != null) {
            boolean isNewBest = gameScoreService.saveHighScore(loginUser, score, safeElapsed, ipHash);
            int expectedRank = gameScoreService.selectExpectedRank(score, safeElapsed);

            res.put("ok", Boolean.TRUE);
            res.put("loggedIn", Boolean.TRUE);
            res.put("newBest", Boolean.valueOf(isNewBest));
            res.put("expectedRank", Integer.valueOf(expectedRank));
            res.put("myScore", gameScoreService.selectMyRankInfo(loginUser.getUserId()));
            res.put("topScores", gameScoreService.selectTopScores());
        } else {
            Map guestResult = gameScoreService.saveGuestScore(score, safeElapsed, ipHash);
            boolean guestSaved = Boolean.TRUE.equals(guestResult.get("saved"));

            if (guestSaved) {
                Map<String, Object> pending = new HashMap<String, Object>();
                pending.put("guestScoreId", guestResult.get("scoreId"));
                pending.put("score", Integer.valueOf(score));
                pending.put("playTimeMs", Long.valueOf(safeElapsed));
                pending.put("stage", Integer.valueOf(Math.max(1, stage)));
                pending.put("ipHash", ipHash);
                pending.put("savedAt", Long.valueOf(now));
                session.setAttribute(GameScoreService.SESSION_PENDING_KEY, pending);
            }

            res.put("ok", Boolean.TRUE);
            res.put("loggedIn", Boolean.FALSE);
            res.put("guestSaved", Boolean.valueOf(guestSaved));
            res.put("guestNickname", guestResult.get("nickname"));
            res.put("expectedRank", guestResult.get("rank"));
            res.put("topScores", gameScoreService.selectTopScores());
        }

        return res;
    }

    private UserVO getLoginUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object obj = session.getAttribute(SessionConst.LOGIN_USER);
        return (obj instanceof UserVO) ? (UserVO) obj : null;
    }

    private String extractClientIp(HttpServletRequest request) {
        String cfIp = request.getHeader("CF-Connecting-IP");
        if (cfIp != null && !cfIp.trim().isEmpty()) {
            return cfIp.trim();
        }
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.trim().isEmpty()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((input == null ? "" : input).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < digest.length; i++) {
                sb.append(String.format("%02x", digest[i] & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
}