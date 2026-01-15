package egovframework.hoprestaurant.mapper;

import java.util.List;

import egovframework.hoprestaurant.vo.SiteBannerVO;

public interface SiteBannerMapper {
	SiteBannerVO selectLiveBanner();

	List<SiteBannerVO> selectBannerList();

	SiteBannerVO selectBannerById(Long bannerId);

	int insertBanner(SiteBannerVO vo);

	int updateBanner(SiteBannerVO vo);

	int deleteBanner(Long bannerId);
}
