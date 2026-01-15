package egovframework.hoprestaurant.board.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.transaction.Transactional;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import egovframework.hoprestaurant.board.service.BoardService;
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
	public void insertPost(String boardCode, BoardPostVO vo, String writerName, String noticeYn) throws Exception {
		Map<String, Object> param = new HashMap<String, Object>();
		param.put("boardCode", boardCode);
		param.put("title", vo.getTitle());
		param.put("content", vo.getContent());
		param.put("writerName", writerName);
		param.put("noticeYn", noticeYn); // 공지는 'Y' 가능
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
	public void insertPostWithFiles(String boardCode, BoardPostVO post, String writerName, String noticeYn,
			List<MultipartFile> files) throws Exception {

		Map<String, Object> p = new HashMap<String, Object>();
		p.put("boardCode", boardCode);
		p.put("title", post.getTitle());
		p.put("content", post.getContent());
		p.put("writerName", writerName);
		p.put("noticeYn", noticeYn);

		boardMapper.insertPost(p);

		long postId = ((Number) p.get("postId")).longValue();

		if (files == null || files.isEmpty())
			return;

		String basePath = boardUploadPath;

		// 날짜 폴더: yyyy/MM/dd
		java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy/MM/dd");
		String subDir = sdf.format(new java.util.Date());

		java.io.File dir = new java.io.File(basePath, subDir);
		if (!dir.exists())
			dir.mkdirs();

		for (MultipartFile mf : files) {
			if (mf == null || mf.isEmpty())
				continue;

			// 1) 용량 제한(추가 안전장치)
			if (mf.getSize() > 5L * 1024 * 1024) {
				throw new Exception("파일은 5MB 이하만 업로드할 수 있습니다.");
			}

			// 2) 확장자 제한
			String orig = mf.getOriginalFilename();
			String ext = "";
			if (orig != null && orig.lastIndexOf('.') > -1) {
				ext = orig.substring(orig.lastIndexOf('.') + 1).toLowerCase();
			}

			// 허용 확장자 (필요하면 더 추가)
			if (!("jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext) || "webp".equals(ext)
					|| "pdf".equals(ext))) {
				throw new Exception("허용되지 않는 파일 형식입니다. (jpg, png, webp, pdf만 가능)");
			}

			// 3) 저장 파일명(충돌 방지)
			String saveName = java.util.UUID.randomUUID().toString().replace("-", "") + "." + ext;

			java.io.File saveFile = new java.io.File(dir, saveName);
			mf.transferTo(saveFile);

			// 4) DB 저장
			BoardFileVO f = new BoardFileVO();
			f.setPostId(postId);
			f.setOrigFileName(orig);
			f.setSaveFileName(saveName);
			f.setSavePath(dir.getAbsolutePath()); // 절대경로 저장 (MVP)
			f.setFileExt(ext);
			f.setFileSize(mf.getSize());
			f.setMimeType(mf.getContentType());

			String fileToken = java.util.UUID.randomUUID().toString().replace("-", "");
			f.setFileToken(fileToken);

			boardMapper.insertFile(f);
		}
	}

	@Override
	@Transactional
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
	@org.springframework.transaction.annotation.Transactional
	public void updatePostWithFiles(String boardCode, long postId, BoardPostVO post, String writerName,
			java.util.List<org.springframework.web.multipart.MultipartFile> newFiles, long[] deleteFileIds)
			throws Exception {

		// 1) 게시글 업데이트
		java.util.Map<String, Object> p = new java.util.HashMap<String, Object>();
		p.put("boardCode", boardCode);
		p.put("postId", postId);
		p.put("title", post.getTitle());
		p.put("content", post.getContent());
		p.put("writerName", writerName);

		int up = boardMapper.updatePost(p);
		if (up == 0) {
			throw new Exception("수정할 게시글이 없거나 삭제된 글입니다.");
		}

		// 2) 기존 첨부파일 삭제(soft delete) - 선택
		if (deleteFileIds != null && deleteFileIds.length > 0) {
			java.util.Map<String, Object> fp = new java.util.HashMap<String, Object>();
			fp.put("postId", postId);
			fp.put("deleteFileIds", deleteFileIds);
			boardMapper.deleteFilesByIds(fp);
		}

		// 3) 새 파일 업로드 - 기존 insert 로직 재사용
		if (newFiles == null || newFiles.isEmpty())
			return;

		String basePath = boardUploadPath;

		java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy/MM/dd");
		String subDir = sdf.format(new java.util.Date());

		java.io.File dir = new java.io.File(basePath, subDir);
		if (!dir.exists())
			dir.mkdirs();

		for (org.springframework.web.multipart.MultipartFile mf : newFiles) {
			if (mf == null || mf.isEmpty())
				continue;

			if (mf.getSize() > 5L * 1024 * 1024) {
				throw new Exception("파일은 5MB 이하만 업로드할 수 있습니다.");
			}

			String orig = mf.getOriginalFilename();
			String ext = "";
			if (orig != null && orig.lastIndexOf('.') > -1) {
				ext = orig.substring(orig.lastIndexOf('.') + 1).toLowerCase();
			}

			if (!("jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext) || "webp".equals(ext)
					|| "pdf".equals(ext))) {
				throw new Exception("허용되지 않는 파일 형식입니다. (jpg, png, webp, pdf만 가능)");
			}

			String saveName = java.util.UUID.randomUUID().toString().replace("-", "") + "." + ext;

			java.io.File saveFile = new java.io.File(dir, saveName);
			mf.transferTo(saveFile);

			egovframework.hoprestaurant.vo.BoardFileVO f = new egovframework.hoprestaurant.vo.BoardFileVO();
			f.setPostId(postId);
			f.setOrigFileName(orig);
			f.setSaveFileName(saveName);
			f.setSavePath(dir.getAbsolutePath());
			f.setFileExt(ext);
			f.setFileSize(mf.getSize());
			f.setMimeType(mf.getContentType());

			// FILE_TOKEN 쓰는 중이라면 유지
			String fileToken = java.util.UUID.randomUUID().toString().replace("-", "");
			f.setFileToken(fileToken);

			boardMapper.insertFile(f);
		}
	}

	@Override
	public boolean checkPostPassword(long postId, String rawPw) throws Exception {
		if (rawPw == null)
			rawPw = "";

		String savedHash = boardMapper.selectPostPassword(postId);
		if (savedHash == null)
			return false;

		return BCrypt.checkpw(rawPw, savedHash);
	}

	@Override
	public void insertQnaPost(BoardPostVO vo) throws Exception {
		// boardId 조회(BOARD_CODE로)
		Long boardId = boardMapper.selectBoardIdByCode(vo.getBoardCode());
		vo.setBoardId(boardId);

		// 🔐 비회원 비밀번호 해시 저장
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
	public void updateQnaPost(BoardPostVO vo) throws Exception {
		boardMapper.updateQnaPost(vo);
	}

	@Override
	public void deletePost(long postId) throws Exception {
		boardMapper.softDeletePost(postId);
	}

	@Override
	public void insertFaqPost(BoardPostVO vo) throws Exception {
		Long boardId = boardMapper.selectBoardIdByCode("FAQ");
		vo.setBoardId(boardId);
		boardMapper.insertBoardPost(vo);
	}

	@Override
	public void updateFaqPost(BoardPostVO vo) throws Exception {
		boardMapper.updateFaqPost(vo);
	}

	@Override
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
		param.put("boardCode", "QNA"); // TODO: 너 보드 코드에 맞게 수정
		param.put("writerId", writerId);
		param.put("limit", limit);

		return boardMapper.selectMyQnaRecentList(param);
	}
}
