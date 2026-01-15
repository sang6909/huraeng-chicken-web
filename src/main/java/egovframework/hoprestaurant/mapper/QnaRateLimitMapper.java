package egovframework.hoprestaurant.mapper;

import org.apache.ibatis.annotations.Param;

public interface QnaRateLimitMapper {

	int countRecentWrites(@Param("ipHash") String ipHash, @Param("seconds") int seconds);

	int insertWriteLog(@Param("ipHash") String ipHash, @Param("userId") String userId);
}
