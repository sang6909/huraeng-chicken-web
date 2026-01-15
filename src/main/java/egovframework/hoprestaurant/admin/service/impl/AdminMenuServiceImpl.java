package egovframework.hoprestaurant.admin.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;
import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import egovframework.hoprestaurant.admin.service.AdminMenuService;
import egovframework.hoprestaurant.mapper.AdminMenuMapper;
import egovframework.hoprestaurant.vo.AdminStatVO;
import egovframework.hoprestaurant.vo.MenuCategoryVO;
import egovframework.hoprestaurant.vo.MenuSearchVO;
import egovframework.hoprestaurant.vo.MenuVO;

@Service("adminMenuService") //
public class AdminMenuServiceImpl implements AdminMenuService {

  @Resource(name="adminMenuMapper")
  private AdminMenuMapper adminMenuMapper;

  @Override
  public List<MenuVO> selectMenuList(MenuSearchVO search) throws Exception {
    return adminMenuMapper.selectMenuList(search);
  }

  @Override
  public int selectMenuListCnt(MenuSearchVO search) throws Exception {
    return adminMenuMapper.selectMenuListCnt(search);
  }

  @Override
  public MenuVO selectMenuById(Long menuId) throws Exception {
    return adminMenuMapper.selectMenuById(menuId);
  }

  @Override
  @Transactional
  public void saveMenu(MenuVO vo) throws Exception {
    if (vo.getMenuId() == null) {
      adminMenuMapper.insertMenu(vo);
    } else {
      adminMenuMapper.updateMenu(vo);
    }
  }

  @Override
  public int updateVisibleYn(Long menuId, String useYn) throws Exception {
    return adminMenuMapper.updateVisibleYn(menuId, useYn);
  }

  @Override
  public int updateSoldoutYn(Long menuId, String soldoutYn) throws Exception {
    return adminMenuMapper.updateSoldoutYn(menuId, soldoutYn);
  }

  @Override
  public int updateSortNo(Long menuId, int sortNo) throws Exception {
    return adminMenuMapper.updateSortNo(menuId, sortNo);
  }

  @Override
  public List<MenuCategoryVO> selectCategoryListForSelect() throws Exception {
    return adminMenuMapper.selectCategoryListForSelect();
  }
  
  @Override
  public AdminStatVO selectAdminStat() throws Exception {
    return adminMenuMapper.selectAdminStat();
  }
  
  @Override
  public int countSignatureMenu() throws Exception {
    return adminMenuMapper.countSignatureMenu();
  }

  @Override
  public void updateSignatureYn(Long menuId, String signatureYn, String updAdminId) throws Exception {
    adminMenuMapper.updateSignatureYn(menuId, signatureYn, updAdminId);
  }  
  
  // 예: /var/www/huraengk/uploads/menu
  @Value("${Globals.MenuUploadPath}")
  private String menuUploadPath;

  // DB에 저장할 web 경로 prefix (Nginx/서버에서 이 경로를 menuUploadPath로 매핑)
  @Value("${Globals.MenuUploadUrl}")
  private String menuWebPrefix; // 예: /uploads/menu

  @Override
  public void saveMenuWithImage(MenuVO vo, String adminId,
                                String deleteMenuImg, MultipartFile menuImage) throws Exception {

    boolean isNew = (vo.getMenuId() == null);

    if (isNew) vo.setRegAdminId(adminId);
    else      vo.setUpdAdminId(adminId);

    // ===== 기존 메뉴 조회 (수정일 때) =====
    String oldImgPath = null;
    if (!isNew) {
      MenuVO old = adminMenuMapper.selectMenuById(vo.getMenuId());
      oldImgPath = (old != null ? old.getImgPath() : null);
    }

    // ===== 1) 기존 이미지 삭제 요청 =====
    if ("Y".equalsIgnoreCase(deleteMenuImg)) {
      if (oldImgPath != null && oldImgPath.length() > 0) {
        deletePhysicalFileByWebPath(oldImgPath);
      }
      vo.setImgPath(null);
      oldImgPath = null;
    }

    // ===== 2) 새 이미지 업로드 =====
    if (menuImage != null && !menuImage.isEmpty()) {

      // --- 검증(용량/확장자) ---
      if (menuImage.getSize() > 5L * 1024 * 1024) {
        throw new Exception("이미지는 5MB 이하만 업로드할 수 있습니다.");
      }

      String orig = menuImage.getOriginalFilename();
      String ext = getExtLower(orig);
      if (!isAllowedImageExt(ext)) {
        throw new Exception("허용되지 않는 이미지 형식입니다. (jpg, jpeg, png, webp만 가능)");
      }

      // --- 기존 파일 삭제(교체) ---
      if (oldImgPath != null && oldImgPath.length() > 0) {
        deletePhysicalFileByWebPath(oldImgPath);
      }

      // --- 저장 폴더 yyyy/MM/dd ---
      java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy/MM/dd");
      String subDir = sdf.format(new java.util.Date());

      java.io.File dir = new java.io.File(menuUploadPath, subDir);
      if (!dir.exists()) dir.mkdirs();

      // --- 저장 파일명 ---
      String saveName = java.util.UUID.randomUUID().toString().replace("-", "") + "." + ext;

      java.io.File saveFile = new java.io.File(dir, saveName);
      menuImage.transferTo(saveFile);

      // DB에 저장할 webPath (예: /uploads/menu/2026/01/06/xxxx.webp)
      String webPath = normalizePrefix(menuWebPrefix) + "/" + subDir + "/" + saveName;
      vo.setImgPath(webPath);

    } else {
      // 업로드 없고 삭제도 아니면 기존 유지
      if (!isNew) vo.setImgPath(oldImgPath);
    }

    // ===== 3) DB 저장 =====
    if (isNew) {
      adminMenuMapper.insertMenu(vo);
    } else {
      adminMenuMapper.updateMenu(vo);
    }
  }

  private boolean isAllowedImageExt(String ext) {
    return "jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext) || "webp".equals(ext);
  }

  private String getExtLower(String filename) {
    if (filename == null) return "";
    int idx = filename.lastIndexOf('.');
    if (idx < 0) return "";
    return filename.substring(idx + 1).toLowerCase();
  }

  private String normalizePrefix(String p) {
    if (p == null || p.length() == 0) return "";
    // "/uploads/menu/" 같이 끝이 /면 제거
    if (p.endsWith("/")) return p.substring(0, p.length() - 1);
    return p;
  }

  private void deletePhysicalFileByWebPath(String webPath) {
    try {
      if (webPath == null || webPath.length() == 0) return;

      // webPath: /uploads/menu/yyyy/MM/dd/filename.ext
      // prefix:  /uploads/menu
      String prefix = normalizePrefix(menuWebPrefix);
      if (!webPath.startsWith(prefix)) {
        // 안전장치: prefix 밖 파일 삭제 방지
        return;
      }

      String relative = webPath.substring(prefix.length()); // "/yyyy/MM/dd/filename"
      if (relative.startsWith("/")) relative = relative.substring(1);

      java.io.File f = new java.io.File(menuUploadPath, relative);
      if (f.exists()) f.delete();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

}
