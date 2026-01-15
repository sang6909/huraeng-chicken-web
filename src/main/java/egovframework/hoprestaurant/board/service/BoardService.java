package egovframework.hoprestaurant.board.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import egovframework.hoprestaurant.vo.BoardCommentVO;
import egovframework.hoprestaurant.vo.BoardFileVO;
import egovframework.hoprestaurant.vo.BoardPostVO;
import egovframework.hoprestaurant.vo.BoardSearchVO;
import egovframework.hoprestaurant.vo.UserVO;

public interface BoardService {
	List<BoardPostVO> selectPostList(BoardSearchVO searchVO) throws Exception;

	int selectPostListCnt(BoardSearchVO searchVO) throws Exception;

	BoardPostVO selectPostDetail(String boardCode, long postId, boolean incView) throws Exception;

	void insertPost(String boardCode, BoardPostVO vo, String writerName, String noticeYn) throws Exception;

	List<BoardFileVO> selectFileListByPostId(long postId) throws Exception;

	BoardFileVO selectFileById(long fileId) throws Exception;

	BoardFileVO selectFileByToken(String token) throws Exception;;

	void insertPostWithFiles(String boardCode, BoardPostVO post, String writerName, String noticeYn,
			List<MultipartFile> files) throws Exception;

	void deletePost(String boardCode, long postId) throws Exception;

	void updatePostWithFiles(String boardCode, long postId, BoardPostVO post, String writerName,
			java.util.List<MultipartFile> newFiles, long[] deleteFileIds) throws Exception;

	boolean checkPostPassword(long postId, String rawPw) throws Exception;

	void insertQnaPost(BoardPostVO vo) throws Exception;

	BoardCommentVO selectAnswerByPostId(long postId) throws Exception;

	void insertAnswer(long postId, String content, UserVO admin) throws Exception;

	void updateQnaPost(BoardPostVO vo) throws Exception;

	void deletePost(long postId) throws Exception;

	void insertFaqPost(BoardPostVO vo) throws Exception;

	void updateFaqPost(BoardPostVO vo) throws Exception;

	void deleteFaqPost(long postId) throws Exception;

	List<BoardPostVO> selectFaqList(BoardSearchVO searchVO) throws Exception;

	List<BoardPostVO> selectMyQnaRecentList(String writerId, int limit) throws Exception;
}
