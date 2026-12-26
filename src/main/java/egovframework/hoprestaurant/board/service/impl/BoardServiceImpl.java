package egovframework.hoprestaurant.board.service.impl;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;

import javax.annotation.Resource;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import egovframework.hoprestaurant.board.service.BoardService;
import egovframework.hoprestaurant.common.util.HtmlSanitizerUtil;
import egovframework.hoprestaurant.mapper.BoardMapper;
import egovframework.hoprestaurant.vo.BoardCommentVO;
import egovframework.hoprestaurant.vo.BoardFileVO;
import egovframework.hoprestaurant.vo.BoardPostVO;
import egovframework.hoprestaurant.vo.BoardSearchVO;
import egovframework.hoprestaurant.vo.UserVO;

@Service("boardService")
public class BoardServiceImpl implements BoardService {

	@Resource(name = "boardMapper")
	private BoardMapper boardMapper;

	@Value("${Globals.BoardUploadPath}")
	private String boardUploadPath;

	private String sanitizeContentIfNeeded(String boardCode, String content) {
		if ("NOTICE".equalsIgnoreCase(boardCode)) {
			return HtmlSanitizerUtil.cleanNoticeHtml(content);
		}
		return content;
	}

	private String todaySubDir() {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
		sdf.setTimeZone(TimeZone.getTimeZone("Asia/Seoul"));
		return sdf.format(new Date());
	}

	@Override
	public List<BoardPostVO> selectPostList(BoardSearchVO searchVO) throws Exception {
		return boardMapper.selectPostList(searchVO);
	}

	@Override
	public int selectPostListCnt(BoardSearchVO searchVO) throws Exception {
		return boardMapper.selectPostListCnt(searchVO);
	}

	@Override
	public BoardPostVO selectPostDetail(String boardCode, long postId, boolean incView) throws Exception {
		if (incView) {
			boardMapper.updatePostViewCnt(postId);
		}

		Map<String, Object> param = new HashMap<String, Object>();
		param.put("boardCode", boardCode);
		param.put("postId", postId);

		return boardMapper.selectPostDetail(param);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertPost(String boardCode, BoardPostVO vo, String writerName, String noticeYn) throws Exception {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("boardCode", boardCode);
		param.put("title", vo.getTitle());
		param.put("content", sanitizeContentIfNeeded(boardCode, vo.getContent()));
		param.put("writerName", writerName);
		param.put("noticeYn", noticeYn);
		boardMapper.insertPost(param);
	}

	@Override
	public List<BoardFileVO> selectFileListByPostId(long postId) throws Exception {
		return boardMapper.selectFileListByPostId(postId);
	}

	@Override
	public BoardFileVO selectFileById(long fileId) throws Exception {
		return boardMapper.selectFileById(fileId);
	}

	@Override
	public BoardFileVO selectFileByToken(String token) throws Exception {
		return boardMapper.selectFileByToken(token);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertPostWithFiles(String boardCode, BoardPostVO post, String writerName, String noticeYn,
			List<MultipartFile> files) throws Exception {

		Map<String, Object> p = new HashMap<String, Object>();
		p.put("boardCode", boardCode);
		p.put("title", post.getTitle());
		p.put("content", sanitizeContentIfNeeded(boardCode, post.getContent()));
		p.put("writerName", writerName);
		p.put("noticeYn", noticeYn);

		boardMapper.insertPost(p);

		long postId = ((Number) p.get("postId")).longValue();
		saveAttachmentFiles(postId, files);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deletePost(String boardCode, long postId) throws Exception {
		Map<String, Object> p = new HashMap<String, Object>();
		p.put("boardCode", boardCode);
		p.put("postId", postId);

		int updated = boardMapper.deletePostById(p);
		if (updated == 0) {
			throw new Exception("삭제할 게시글이 없거나 이미 삭제되었습니다.");
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updatePostWithFiles(String boardCode, long postId, BoardPostVO post, String writerName,
			List<MultipartFile> newFiles, long[] deleteFileIds) throws Exception {

		Map<String, Object> p = new HashMap<String, Object>();
		p.put("boardCode", boardCode);
		p.put("postId", postId);
		p.put("title", post.getTitle());
		p.put("content", sanitizeContentIfNeeded(boardCode, post.getContent()));
		p.put("writerName", writerName);

		int up = boardMapper.updatePost(p);
		if (up == 0) {
			throw new Exception("수정할 게시글이 없거나 삭제된 글입니다.");
		}

		if (deleteFileIds != null && deleteFileIds.length > 0) {
			Map<String, Object> fp = new HashMap<String, Object>();
			fp.put("postId", postId);
			fp.put("deleteFileIds", deleteFileIds);
			boardMapper.deleteFilesByIds(fp);
		}

		saveAttachmentFiles(postId, newFiles);
	}

	private void saveAttachmentFiles(long postId, List<MultipartFile> files) throws Exception {
		if (files == null || files.isEmpty()) {
			return;
		}

		File dir = new File(boardUploadPath, todaySubDir());
		if (!dir.exists()) {
			dir.mkdirs();
		}

		for (MultipartFile mf : files) {
			if (mf == null || mf.isEmpty()) {
				continue;
			}

			if (mf.getSize() > 5L * 1024L * 1024L) {
				throw new Exception("파일은 5MB 이하만 업로드할 수 있습니다.");
			}

			String orig = mf.getOriginalFilename();
			String ext = "";
			if (orig != null && orig.lastIndexOf('.') > -1) {
				ext = orig.substring(orig.lastIndexOf('.') + 1).toLowerCase();
			}

			if (!("jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext)
					|| "webp".equals(ext) || "pdf".equals(ext))) {
				throw new Exception("허용되지 않는 파일 형식입니다. (jpg, png, webp, pdf만 가능)");
			}

			String saveName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
			File saveFile = new File(dir, saveName);
			mf.transferTo(saveFile);

			BoardFileVO f = new BoardFileVO();
			f.setPostId(postId);
			f.setOrigFileName(orig);
			f.setSaveFileName(saveName);
			f.setSavePath(dir.getAbsolutePath());
			f.setFileExt(ext);
			f.setFileSize(mf.getSize());
			f.setMimeType(mf.getContentType());
			f.setFileToken(UUID.randomUUID().toString().replace("-", ""));

			boardMapper.insertFile(f);
		}
	}

	@Override
	public boolean checkPostPassword(long postId, String rawPw) throws Exception {
		if (rawPw == null) {
			rawPw = "";
		}

		String savedHash = boardMapper.selectPostPassword(postId);
		if (savedHash == null) {
			return false;
		}

		return BCrypt.checkpw(rawPw, savedHash);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertQnaPost(BoardPostVO vo) throws Exception {
		Long boardId = boardMapper.selectBoardIdByCode(vo.getBoardCode());
		vo.setBoardId(boardId);

		if (vo.getPassword() != null && !vo.getPassword().isEmpty()) {
			vo.setPassword(BCrypt.hashpw(vo.getPassword(), BCrypt.gensalt()));
		} else {
			vo.setPassword(null);
		}

		boardMapper.insertBoardPost(vo);
	}

	@Override
	public BoardCommentVO selectAnswerByPostId(long postId) throws Exception {
		return boardMapper.selectAnswerByPostId(postId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertAnswer(long postId, String content, UserVO admin) throws Exception {
		BoardCommentVO c = new BoardCommentVO();
		c.setPostId(postId);
		c.setContent(content);
		c.setWriterId(admin.getUserId());
		c.setWriterName(admin.getUserName());

		boardMapper.insertAnswer(c);
		boardMapper.updateAnsweredYn(postId, "Y");
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateQnaPost(BoardPostVO vo) throws Exception {
		boardMapper.updateQnaPost(vo);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deletePost(long postId) throws Exception {
		boardMapper.softDeletePost(postId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertFaqPost(BoardPostVO vo) throws Exception {
		Long boardId = boardMapper.selectBoardIdByCode("FAQ");
		vo.setBoardId(boardId);
		boardMapper.insertBoardPost(vo);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateFaqPost(BoardPostVO vo) throws Exception {
		boardMapper.updateFaqPost(vo);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteFaqPost(long postId) throws Exception {
		boardMapper.softDeletePost(postId);
	}

	@Override
	public List<BoardPostVO> selectFaqList(BoardSearchVO searchVO) throws Exception {
		return boardMapper.selectFaqList(searchVO);
	}

	@Override
	public List<BoardPostVO> selectMyQnaRecentList(String writerId, int limit) throws Exception {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("boardCode", "QNA");
		param.put("writerId", writerId);
		param.put("limit", limit);

		return boardMapper.selectMyQnaRecentList(param);
	}
}