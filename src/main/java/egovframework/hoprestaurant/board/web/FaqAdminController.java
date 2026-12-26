package egovframework.hoprestaurant.board.web;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import egovframework.hoprestaurant.board.service.BoardService;
import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.vo.BoardPostVO;
import egovframework.hoprestaurant.vo.BoardSearchVO;
import egovframework.hoprestaurant.vo.UserVO;

@Controller
@RequestMapping("/board/faq")
public class FaqAdminController {

	@Resource(name = "boardService")
	private BoardService boardService;

	private boolean isAdmin(HttpSession session) {
		UserVO u = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);
		return (u != null && "ADMIN".equals(u.getRole()));
	}

	// =========================
	// (공용) FAQ 목록
	// - 사용자도 접근 가능(읽기)
	// - 관리자면 등록/수정/삭제 버튼 노출
	// =========================
	@RequestMapping("/list.do")
	public String list(BoardSearchVO searchVO, HttpSession session, Model model) throws Exception {

		searchVO.setBoardCode("FAQ");
		searchVO.setRecordCountPerPage(200);
		searchVO.setFirstIndex(0);

		model.addAttribute("faqList", boardService.selectPostList(searchVO));
		model.addAttribute("isAdmin", isAdmin(session));

		LayoutUtil.apply(model, LayoutPage.FAQ_LIST);
		return "layout/subLayout";
	}

	// =========================
	// (관리자) 등록 화면
	// =========================
	@RequestMapping("/write.do")
	public String write(HttpSession session, Model model) throws Exception {

		if (!isAdmin(session)) {
			LayoutUtil.apply(model, LayoutPage.QNA_FORBIDDEN);
			return "layout/subLayout";
		}

		model.addAttribute("isEdit", false);
		model.addAttribute("formAction", "/board/faq/insert.do");

		LayoutUtil.apply(model, LayoutPage.FAQ_WRITE);
		return "layout/subLayout";
	}

	// =========================
	// (관리자) 등록 처리
	// =========================
	@RequestMapping(value = "/insert.do", method = RequestMethod.POST)
	public String insert(@RequestParam("title") String title, @RequestParam("content") String content,
			HttpSession session) throws Exception {

		if (!isAdmin(session)) {
			return "redirect:/board/faq/list.do";
		}

		UserVO admin = (UserVO) session.getAttribute(SessionConst.LOGIN_USER);

		BoardPostVO vo = new BoardPostVO();
		vo.setBoardCode("FAQ");
		vo.setTitle(title);
		vo.setContent(content);

		// FAQ는 공개
		vo.setSecretYn("N");
		vo.setNoticeYn("N");
		vo.setAnsweredYn("N");
		vo.setUseYn("Y");
		vo.setDelYn("N");

		vo.setWriterId(admin.getUserId());
		vo.setWriterName(admin.getUserName());

		boardService.insertFaqPost(vo);
		return "redirect:/board/qna/list.do";
	}

	// =========================
	// (관리자) 수정 화면
	// =========================
	@RequestMapping("/edit.do")
	public String edit(@RequestParam("postId") long postId, HttpSession session, Model model) throws Exception {

		if (!isAdmin(session)) {
			LayoutUtil.apply(model, LayoutPage.QNA_FORBIDDEN);
			return "layout/subLayout";
		}

		BoardPostVO vo = boardService.selectPostDetail("FAQ", postId, true);
		if (vo == null) {
			LayoutUtil.apply(model, LayoutPage.QNA_FORBIDDEN);
			return "layout/subLayout";
		}

		model.addAttribute("vo", vo);
		model.addAttribute("isEdit", true);
		model.addAttribute("formAction", "/board/faq/update.do");

		LayoutUtil.apply(model, LayoutPage.FAQ_EDIT);
		return "layout/subLayout";
	}

	// =========================
	// (관리자) 수정 처리
	// =========================
	@RequestMapping(value = "/update.do", method = RequestMethod.POST)
	public String update(@RequestParam("postId") long postId, @RequestParam("title") String title,
			@RequestParam("content") String content, HttpSession session) throws Exception {

		if (!isAdmin(session)) {
			return "redirect:/board/faq/list.do";
		}

		BoardPostVO vo = new BoardPostVO();
		vo.setPostId(postId);
		vo.setTitle(title);
		vo.setContent(content);

		boardService.updateFaqPost(vo);
		return "redirect:/board/qna/list.do";
	}

	// =========================
	// (관리자) 삭제 처리(소프트 삭제)
	// =========================
	@RequestMapping(value = "/delete.do", method = RequestMethod.POST)
	public String delete(@RequestParam("postId") long postId, HttpSession session) throws Exception {

		if (!isAdmin(session)) {
			return "redirect:/board/qna/list.do";
		}

		boardService.deleteFaqPost(postId);
		return "redirect:/board/qna/list.do";
	}
}
