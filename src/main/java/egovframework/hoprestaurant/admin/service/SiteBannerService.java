package egovframework.hoprestaurant.admin.service;

import java.util.List;

import egovframework.hoprestaurant.vo.SiteBannerVO;

public interface SiteBannerService {
	SiteBannerVO selectLiveBanner() throws Exception;

	List<SiteBannerVO> selectBannerList() throws Exception;

	SiteBannerVO selectBannerById(Long bannerId) throws Exception;

	void insertBanner(SiteBannerVO vo) throws Exception;

	void updateBanner(SiteBannerVO vo) throws Exception;

	void deleteBanner(Long bannerId) throws Exception;
}
