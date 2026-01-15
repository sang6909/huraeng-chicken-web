package egovframework.hoprestaurant.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import egovframework.hoprestaurant.vo.BoardCommentVO;
import egovframework.hoprestaurant.vo.BoardFileVO;
import egovframework.hoprestaurant.vo.BoardPostVO;
import egovframework.hoprestaurant.vo.BoardSearchVO;

public interface BoardMapper {

	List<BoardPostVO> selectPostList(BoardSearchVO searchVO) throws Exception;

	int selectPostListCnt(BoardSearchVO searchVO) throws Exception;

	BoardPostVO selectPostDetail(Map<String, Object> param) throws Exception;

	int updatePostViewCnt(long postId) throws Exception;

	int insertPost(Map<String, Object> param) throws Exception;

	int insertFile(BoardFileVO file) throws Exception;

	List<BoardFileVO> selectFileListByPostId(long postId) throws Exception;

	BoardFileVO selectFileById(long fileId) throws Exception;

	BoardFileVO selectFileByToken(String fileId) throws Exception;

	int deletePostById(Map<String, Object> p) throws Exception;

	int updatePost(Map<String, Object> p) throws Exception;

	int deleteFilesByIds(Map<String, Object> p) throws Exception;

	String selectPostPassword(@Param("postId") long postId);

	Long selectBoardIdByCode(@Param("boardCode") String boardCode);

	int insertBoardPost(BoardPostVO vo);

	BoardCommentVO selectAnswerByPostId(@Param("postId") long postId);

	int insertAnswer(BoardCommentVO vo);

	int updateAnsweredYn(@Param("postId") long postId, @Param("answeredYn") String answeredYn);

	int updateQnaPost(BoardPostVO vo);

	int softDeletePost(@Param("postId") long postId);

	int updateFaqPost(BoardPostVO vo);

	List<BoardPostVO> selectFaqList(BoardSearchVO searchVO);

	List<BoardPostVO> selectMyQnaRecentList(Map<String, Object> p);

}
