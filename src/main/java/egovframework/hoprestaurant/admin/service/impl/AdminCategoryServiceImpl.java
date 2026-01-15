package egovframework.hoprestaurant.admin.service.impl;

import java.util.List;
import org.springframework.stereotype.Service;

import egovframework.hoprestaurant.admin.service.AdminCategoryService;
import egovframework.hoprestaurant.mapper.AdminCategoryMapper;
import egovframework.hoprestaurant.vo.MenuCategoryVO;

import javax.annotation.Resource;

@Service("adminCategoryService")
public class AdminCategoryServiceImpl implements AdminCategoryService {

  @Resource(name="adminCategoryMapper")
  private AdminCategoryMapper adminCategoryMapper;

  public List<MenuCategoryVO> selectCategoryList() {
    return adminCategoryMapper.selectCategoryList();
  }

  public void saveCategory(MenuCategoryVO vo, String adminId) {
    if (vo.getCategoryName() != null) vo.setCategoryName(vo.getCategoryName().trim());
    if (vo.getUseYn() == null || vo.getUseYn().length() == 0) vo.setUseYn("Y");
    if (vo.getSortNo() == null) vo.setSortNo(Integer.valueOf(0));

    if (vo.getCategoryId() == null) {
      vo.setRegAdminId(adminId);
      adminCategoryMapper.insertCategory(vo);
    } else {
      vo.setUpdAdminId(adminId);
      adminCategoryMapper.updateCategory(vo);
    }
  }

  public void toggleUse(Long categoryId, String useYn, String adminId) {
    MenuCategoryVO vo = new MenuCategoryVO();
    vo.setCategoryId(categoryId);
    vo.setUseYn(useYn);
    vo.setUpdAdminId(adminId);
    adminCategoryMapper.toggleUseYn(vo);
  }
}

