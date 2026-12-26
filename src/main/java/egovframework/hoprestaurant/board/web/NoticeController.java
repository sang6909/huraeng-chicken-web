package egovframework.hoprestaurant.board.web;

import java.net.URLEncoder;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import egovframework.hoprestaurant.board.service.BoardService;
import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.vo.BoardFileVO;
import egovframework.hoprestaurant.vo.BoardPostVO;
import egovframework.hoprestaurant.vo.BoardSearchVO;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
@RequestMapping("/board/notice")
public class NoticeController {

	@Resource(name = "boardService")
	private BoardService boardService;

	@RequestMapping("/list.do")
	public String list(@ModelAttribute("searchVO") BoardSearchVO searchVO, Model model) throws Exception {

		searchVO.setBoardCode("NOTICE");

		int pageIndex = (searchVO.getPageIndex() == null ? 1 : searchVO.getPageIndex());
		int pageSize = (searchVO.getPageSize() == null ? 10 : searchVO.getPageSize());

		int firstIndex = (pageIndex - 1) * pageSize;
		searchVO.setFirstIndex(firstIndex);
		searchVO.setRecordCountPerPage(pageSize);

		List<BoardPostVO> list = boardService.selectPostList(searchVO);
		int total = boardService.selectPostListCnt(searchVO);

		model.addAttribute("list", list);
		model.addAttribute("total", total);

		// LayoutPage 적용
		LayoutUtil.apply(model, LayoutPage.NOTICE_LIST);

		return "layout/subLayout";
	}

	@RequestMapping("/detail.do")
	public String detail(@RequestParam("postId") long postId, Model model) throws Exception {

		BoardPostVO vo = boardService.selectPostDetail("NOTICE", postId, true);
		if (vo == null)
			model.addAttribute("errorMsg", "존재하지 않는 공지입니다.");
		model.addAttribute("vo", vo);

		List<BoardFileVO> fileList = boardService.selectFileListByPostId(postId);
		model.addAttribute("fileList", fileList);

		// LayoutPage 적용
		LayoutUtil.apply(model, LayoutPage.NOTICE_DETAIL);

		return "layout/subLayout";
	}

	@RequestMapping("/write.do")
	public String write(HttpSession session, Model model) throws Exception {

		UserVO login = (UserVO) session.getAttribute("loginUser");
		if (login == null) {
			session.setAttribute("RETURN_URL", "/board/notice/write.do");
			return "redirect:/user/loginView.do?msg=needLogin";
		}

		// ✅ 1회용 폼 토큰
		String formToken = java.util.UUID.randomUUID().toString().replace("-", "");
		session.setAttribute("NOTICE_FORM_TOKEN", formToken);
		model.addAttribute("formToken", formToken);

		// ✅ 작성 시작 시간(너무 빠른 제출 방지용)
		session.setAttribute("NOTICE_FORM_OPEN_AT", System.currentTimeMillis());

		LayoutUtil.apply(model, LayoutPage.NOTICE_WRITE);
		return "layout/subLayout";
	}

	@RequestMapping(value = "/insert.do", method = RequestMethod.POST)
	public String insert(@ModelAttribute("vo") BoardPostVO vo,
			@RequestParam(value = "files", required = false) MultipartFile[] files,
			@RequestParam(value = "formToken", required = false) String formToken,
			@RequestParam(value = "hp_email", required = false) String hpEmail, HttpSession session,
			HttpServletResponse response) throws Exception {

		// 1) 로그인 체크
		UserVO login = (UserVO) session.getAttribute("loginUser");
		if (login == null) {
			session.setAttribute("RETURN_URL", "/board/notice/write.do");
			return "redirect:/user/loginView.do?msg=needLogin";
		}

		// 2) ADMIN 체크
		if (!"ADMIN".equals(login.getRole())) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN);
			return null;
		}

		// =========================
		// ✅ 자동작성 / 중복 방지
		// =========================

		// (A) honeypot
		if (hpEmail != null && !hpEmail.trim().isEmpty()) {
			response.sendError(400);
			return null;
		}

		// (B) 1회용 토큰
		String savedToken = (String) session.getAttribute("NOTICE_FORM_TOKEN");
		if (savedToken == null || formToken == null || !savedToken.equals(formToken)) {
			response.sendError(409); // 중복/재전송
			return null;
		}
		session.removeAttribute("NOTICE_FORM_TOKEN");

		// (C) 너무 빠른 제출 차단 (2초)
		Long openAt = (Long) session.getAttribute("NOTICE_FORM_OPEN_AT");
		if (openAt != null && (System.currentTimeMillis() - openAt) < 2000) {
			response.sendError(429); // Too Many Requests
			return null;
		}
		session.removeAttribute("NOTICE_FORM_OPEN_AT");

		// =========================
		// 정상 등록 처리
		// =========================

		String writerName = (login.getUserName() != null && !login.getUserName().isEmpty()) ? login.getUserName()
				: "관리자";

		List<MultipartFile> list = (files == null) ? Collections.emptyList() : Arrays.asList(files);

		boardService.insertPostWithFiles("NOTICE", vo, writerName, "N", list);

		return "redirect:/board/notice/list.do";
	}

	@RequestMapping(value = "/delete.do", method = RequestMethod.POST)
	public String delete(@RequestParam("postId") long postId, HttpSession session, HttpServletResponse response)
			throws Exception {

		UserVO login = (UserVO) session.getAttribute("loginUser");
		if (login == null) {
			return "redirect:/user/loginView.do?msg=needLogin";
		}
		if (!"ADMIN".equals(login.getRole())) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN);
			return null;
		}

		boardService.deletePost("NOTICE", postId);

		return "redirect:/board/notice/list.do";
	}

	@RequestMapping("/edit.do")
	public String edit(@RequestParam("postId") long postId, HttpSession session, HttpServletResponse response,
			Model model) throws Exception {

		UserVO login = (UserVO) session.getAttribute("loginUser");
		if (login == null)
			return "redirect:/user/loginView.do?msg=needLogin";
		if (!"ADMIN".equals(login.getRole())) {
			response.sendError(403);
			return null;
		}

		BoardPostVO vo = boardService.selectPostDetail("NOTICE", postId, false);
		if (vo == null) {
			model.addAttribute("errorMsg", "존재하지 않는 공지입니다.");
		}
		model.addAttribute("vo", vo);

		List<BoardFileVO> fileList = boardService.selectFileListByPostId(postId);
		model.addAttribute("fileList", fileList);

		// 수정 토큰(중복 제출 방지)
		String formToken = java.util.UUID.randomUUID().toString().replace("-", "");
		session.setAttribute("NOTICE_EDIT_TOKEN", formToken);
		session.setAttribute("NOTICE_EDIT_OPEN_AT", System.currentTimeMillis());
		model.addAttribute("formToken", formToken);

		LayoutUtil.apply(model, LayoutPage.NOTICE_WRITE); // write 화면 재사용
		return "layout/subLayout";
	}

	@RequestMapping(value = "/update.do", method = org.springframework.web.bind.annotation.RequestMethod.POST)
	public String update(@ModelAttribute("vo") BoardPostVO vo, @RequestParam("postId") long postId,
			@RequestParam(value = "files", required = false) MultipartFile[] files,
			@RequestParam(value = "deleteFileIds", required = false) long[] deleteFileIds,
			@RequestParam(value = "formToken", required = false) String formToken,
			@RequestParam(value = "hp_email", required = false) String hpEmail, HttpSession session,
			HttpServletResponse response, Model model) throws Exception {

		UserVO login = (UserVO) session.getAttribute("loginUser");
		if (login == null)
			return "redirect:/user/loginView.do?msg=needLogin";
		if (!"ADMIN".equals(login.getRole())) {
			response.sendError(403);
			return null;
		}

		// honeypot
		if (hpEmail != null && !hpEmail.trim().isEmpty()) {
			response.sendError(400);
			return null;
		}

		// 토큰
		String saved = (String) session.getAttribute("NOTICE_EDIT_TOKEN");
		if (saved == null || formToken == null || !saved.equals(formToken)) {
			response.sendError(409);
			return null;
		}
		session.removeAttribute("NOTICE_EDIT_TOKEN");

		// 속도 제한(2초)
		Long openAt = (Long) session.getAttribute("NOTICE_EDIT_OPEN_AT");
		if (openAt != null && (System.currentTimeMillis() - openAt) < 2000) {
			response.sendError(429);
			return null;
		}
		session.removeAttribute("NOTICE_EDIT_OPEN_AT");

		String writerName = (login.getUserName() != null && !login.getUserName().isEmpty()) ? login.getUserName()
				: "관리자";

		List<MultipartFile> newFiles = (files == null) ? java.util.Collections.emptyList()
				: java.util.Arrays.asList(files);

		boardService.updatePostWithFiles("NOTICE", postId, vo, writerName, newFiles, deleteFileIds);

		return "redirect:/board/notice/detail.do?postId=" + postId;
	}

}
