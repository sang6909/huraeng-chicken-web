package egovframework.hoprestaurant.admin.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import egovframework.hoprestaurant.admin.service.SiteBannerService;
import egovframework.hoprestaurant.mapper.SiteBannerMapper;
import egovframework.hoprestaurant.vo.SiteBannerVO;

@Service("siteBannerService")
public class SiteBannerServiceImpl implements SiteBannerService {

  @Resource(name="siteBannerMapper")
  private SiteBannerMapper siteBannerMapper;

  @Override
  public SiteBannerVO selectLiveBanner() throws Exception {
    return siteBannerMapper.selectLiveBanner();
  }

  @Override
  public List<SiteBannerVO> selectBannerList() throws Exception {
    return siteBannerMapper.selectBannerList();
  }

  @Override
  public SiteBannerVO selectBannerById(Long bannerId) throws Exception {
    return siteBannerMapper.selectBannerById(bannerId);
  }

  @Override
  public void insertBanner(SiteBannerVO vo) throws Exception {
    if (vo.getActiveYn() == null || vo.getActiveYn().isEmpty()) vo.setActiveYn("Y");
    if (vo.getLinkTarget() == null || vo.getLinkTarget().isEmpty()) vo.setLinkTarget("SELF");
    if (vo.getSortNo() == null) vo.setSortNo(0);
    siteBannerMapper.insertBanner(vo);
  }

  @Override
  public void updateBanner(SiteBannerVO vo) throws Exception {
    if (vo.getLinkTarget() == null || vo.getLinkTarget().isEmpty()) vo.setLinkTarget("SELF");
    if (vo.getSortNo() == null) vo.setSortNo(0);
    siteBannerMapper.updateBanner(vo);
  }

  @Override
  public void deleteBanner(Long bannerId) throws Exception {
    siteBannerMapper.deleteBanner(bannerId);
  }
}	
