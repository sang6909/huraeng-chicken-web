package egovframework.hoprestaurant.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import egovframework.rte.psl.dataaccess.mapper.Mapper;

@Mapper("gameScoreMapper")
public interface GameScoreMapper {

    @SuppressWarnings("rawtypes")
    List selectTopScores(@Param("gameCode") String gameCode);

    @SuppressWarnings("rawtypes")
    Map selectMyScore(@Param("gameCode") String gameCode, @Param("userId") String userId);

    int selectExpectedRank(@Param("gameCode") String gameCode,
                           @Param("score") int score,
                           @Param("playTimeMs") long playTimeMs);

    @SuppressWarnings("rawtypes")
    int insertGuestScore(Map param);

    int deleteGuestScoreById(@Param("scoreId") Long scoreId);

    @SuppressWarnings("rawtypes")
    int mergeHighScore(Map param);

    int deleteOldGuestScores(@Param("gameCode") String gameCode);
}