package egovframework.hoprestaurant.admin.web;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import egovframework.hoprestaurant.admin.service.AdminCategoryService;
import egovframework.hoprestaurant.admin.service.AdminMenuService;
import egovframework.hoprestaurant.common.constant.LayoutPage;
import egovframework.hoprestaurant.common.constant.SessionConst;
import egovframework.hoprestaurant.common.util.LayoutUtil;
import egovframework.hoprestaurant.common.util.Utils;
import egovframework.hoprestaurant.vo.MenuSearchVO;
import egovframework.hoprestaurant.vo.MenuVO;
import egovframework.hoprestaurant.vo.UserVO;
import egovframework.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;

@Controller
@RequestMapping("/admin/menu")
public class AdminMenuController {

  @Resource(name="adminMenuService")
  private AdminMenuService adminMenuService;

  @Resource(name="adminCategoryService")
  private AdminCategoryService adminCategoryService;

  @RequestMapping(value="/list.do", method=RequestMethod.GET)
  public String list(@ModelAttribute("search") MenuSearchVO search, Model model) throws Exception {

	  PaginationInfo paginationInfo = new PaginationInfo();
	  paginationInfo.setCurrentPageNo(search.getPageIndex());
	  paginationInfo.setRecordCountPerPage(search.getPageUnit());
	  paginationInfo.setPageSize(search.getPageSize());

	  search.setFirstIndex(paginationInfo.getFirstRecordIndex());
	  search.setLastIndex(paginationInfo.getLastRecordIndex());
	  search.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

	  int totalCnt = adminMenuService.selectMenuListCnt(search);
	  paginationInfo.setTotalRecordCount(totalCnt);

	  model.addAttribute("paginationInfo", paginationInfo);
	  model.addAttribute("list", adminMenuService.selectMenuList(search));
	  List<MenuVO> list = adminMenuService.selectMenuList(search);
	  model.addAttribute("categoryList", adminCategoryService.selectCategoryList());

	  LayoutUtil.apply(model, LayoutPage.ADMIN_MENU_LIST);
	  LayoutUtil.addAsset(model, "/css/admin/menu.css", "/js/admin/menu.js");

	  return "layout/subLayout";
  }
  
  @RequestMapping(value="/form.do", method=RequestMethod.GET)
  public String form(@RequestParam(value="menuId", required=false) Long menuId,
                     @ModelAttribute("vo") MenuVO vo,
                     Model model) throws Exception {

    // 카테고리 드롭다운
    model.addAttribute("categoryList", adminCategoryService.selectCategoryList());

    // 수정일 때 데이터 조회
    if (menuId != null) {
      // 서비스/VO 이름은 너 프로젝트에 맞춰서(여기서는 예시)
      MenuVO data = adminMenuService.selectMenuById(menuId);
      String p = data.getImgPath();
      data.setImgViewUrl(Utils.buildMenuImageUrl(p));
      model.addAttribute("data", data);
    }

    // 필요하면 vo에도 menuId 세팅(폼에서 hidden으로 쓰거나 할 때)
    // vo.setMenuId(menuId);

    // 레이아웃 적용 + 에셋
    LayoutUtil.apply(model, LayoutPage.ADMIN_MENU_FORM); // 폼용 페이지 enum/상수로 분리 추천
    LayoutUtil.addAsset(model, "/css/admin/menu.css", "/js/admin/menu.js");

    return "layout/subLayout";
  }

  @PostMapping("/save.do")
  public String save(@ModelAttribute("vo") MenuVO vo,
                     @RequestParam(value="menuImage", required=false) MultipartFile menuImage,
                     @RequestParam(value="deleteMenuImg", defaultValue="N") String deleteMenuImg,
                     HttpServletRequest req) throws Exception {

    HttpSession session = req.getSession(false);
    if (session == null) throw new RuntimeException("세션이 없습니다.");
    Object obj = session.getAttribute(SessionConst.LOGIN_USER);
    if (obj == null) throw new RuntimeException("로그인 정보가 없습니다.");

    UserVO admin = (UserVO) obj;
	String adminId = admin.getUserId();

    adminMenuService.saveMenuWithImage(vo, adminId, deleteMenuImg, menuImage);

    return "redirect:/admin/menu/list.do";
  }

  @PostMapping("/toggleVisibleYn.do")
  @ResponseBody
  public Map<String, Object> toggleVisibleYn(@RequestParam("menuId") Long menuId) throws Exception {

    MenuVO menu = adminMenuService.selectMenuById(menuId);
    String newVal = "Y".equals(menu.getVisibleYn()) ? "N" : "Y";

    adminMenuService.updateVisibleYn(menuId, newVal);

    Map<String, Object> res = new HashMap<>();
    res.put("ok", true);
    res.put("visibleYn", newVal);
    return res;
  }

  @PostMapping("/toggleSoldout.do")
  @ResponseBody
  public Map<String, Object> toggleSoldout(@RequestParam("menuId") Long menuId) throws Exception {

    MenuVO menu = adminMenuService.selectMenuById(menuId);
    String newVal = "Y".equals(menu.getSoldoutYn()) ? "N" : "Y";

    adminMenuService.updateSoldoutYn(menuId, newVal);

    Map<String, Object> res = new HashMap<>();
    res.put("ok", true);
    res.put("soldoutYn", newVal);
    return res;
  }

  @PostMapping("/updateSort.do")
  @ResponseBody
  public Map<String, Object> updateSort(@RequestParam("menuId") Long menuId,
                                        @RequestParam("sortNo") int sortNo) throws Exception {

    adminMenuService.updateSortNo(menuId, sortNo);

    Map<String, Object> res = new HashMap<>();
    res.put("ok", true);
    return res;
  }

  private Map<String,Object> ok(String k, Object v){
    Map<String,Object> m = new HashMap<String,Object>();
    m.put("ok", true);
    m.put(k, v);
    return m;
  }
  
  @PostMapping("/toggleSignature.do")
  @ResponseBody
  public Map<String,Object> toggleSignature(@RequestParam("menuId") Long menuId,
                                            HttpSession session) throws Exception {

    UserVO loginUser = (UserVO) session.getAttribute("loginUser");
    String updAdminId = (loginUser != null ? loginUser.getUserId() : "admin");

    MenuVO menu = adminMenuService.selectMenuById(menuId);
    String newVal = "Y".equals(menu.getSignatureYn()) ? "N" : "Y";
    
    int cur = adminMenuService.countSignatureMenu(); // 새로 만들 메서드
    if ("Y".equals(newVal) && cur >= 4) {
      Map<String, Object> res = new HashMap<>();
      res.put("ok", false);
      res.put("msg", "추천 메뉴는 최대 4개까지 설정할 수 있어요.");
      return res;
    }    

    adminMenuService.updateSignatureYn(menuId, newVal, updAdminId);

    Map<String,Object> res = new HashMap<>();
    res.put("ok", true);
    res.put("signatureYn", newVal);
    return res;
  }  
}
