package egovframework.hoprestaurant.admin.web;

import javax.annotation.Resource;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import egovframework.hoprestaurant.admin.service.SiteBannerService;
import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.vo.SiteBannerVO;

@Controller
public class AdminNoticeController {

	@Resource(name = "siteBannerService")
	private SiteBannerService siteBannerService;

	// 목록
	@RequestMapping(value = "/admin/notice/list.do")
	public String list(Model model) throws Exception {

		model.addAttribute("list", siteBannerService.selectBannerList());

		LayoutUtil.apply(model, LayoutPage.ADMIN_NOTICE_LIST);
		LayoutUtil.addAsset(model, "/css/admin/notice.css", "/js/admin/notice.js");

		return "layout/subLayout";
	}

	// 등록 화면
	@RequestMapping(value = "/admin/notice/write.do")
	public String newView(Model model) throws Exception {

		SiteBannerVO vo = new SiteBannerVO();
		vo.setActiveYn("Y");
		vo.setLinkTarget("SELF");
		vo.setSortNo(0);

		model.addAttribute("vo", vo);

		LayoutUtil.apply(model, LayoutPage.ADMIN_NOTICE_WRITE);
		LayoutUtil.addAsset(model, "/css/admin/notice.css", "/js/admin/notice.js");

		return "layout/subLayout";
	}

	// 등록 처리
	@RequestMapping(value = "/admin/notice/insert.do", method = RequestMethod.POST)
	public String insert(SiteBannerVO vo) throws Exception {
		siteBannerService.insertBanner(vo);
		return "redirect:/admin/notice/list.do";
	}

	// 수정 화면
	@RequestMapping(value = "/admin/notice/edit.do")
	public String editView(@RequestParam("id") Long id, Model model) throws Exception {

		model.addAttribute("vo", siteBannerService.selectBannerById(id));

		LayoutUtil.apply(model, LayoutPage.ADMIN_NOTICE_WRITE);
		LayoutUtil.addAsset(model, "/css/admin/notice.css", "/js/admin/notice.js");

		return "layout/subLayout";
	}

	// 수정 처리
	@RequestMapping(value = "/admin/notice/update.do", method = RequestMethod.POST)
	public String update(SiteBannerVO vo) throws Exception {
		siteBannerService.updateBanner(vo);
		return "redirect:/admin/notice/list.do";
	}

	// 삭제(소프트)
	@RequestMapping(value = "/admin/notice/delete.do", method = RequestMethod.POST)
	public String delete(@RequestParam("id") Long id) throws Exception {
		siteBannerService.deleteBanner(id);
		return "redirect:/admin/notice/list.do";
	}
}
