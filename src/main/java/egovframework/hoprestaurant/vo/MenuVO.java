package egovframework.hoprestaurant.vo;

import java.sql.Date;

public class MenuVO {
	private Long menuId;
	private Long categoryId;
	private String categoryName; // 조인 결과

	private String menuName;
	private Integer menuPrice;

	private String imgPath;
	private String menuDesc;

	private Integer sortNo;
	private String visibleYn;
	private String soldoutYn;
	private String useYn;

	private String delYn;

	private String regAdminId;
	private Date regDate;
	private String updAdminId;
	private Date updDate;

	private String signatureYn;

	private String imgViewUrl;

	private String marketPriceYn;
	private String priceText;

	public String getImgViewUrl() {
		return imgViewUrl;
	}

	public void setImgViewUrl(String imgViewUrl) {
		this.imgViewUrl = imgViewUrl;
	}

	public Long getMenuId() {
		return menuId;
	}

	public void setMenuId(Long menuId) {
		this.menuId = menuId;
	}

	public Long getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(Long categoryId) {
		this.categoryId = categoryId;
	}

	public String getCategoryName() {
		return categoryName;
	}

	public void setCategoryName(String categoryName) {
		this.categoryName = categoryName;
	}

	public String getMenuName() {
		return menuName;
	}

	public void setMenuName(String menuName) {
		this.menuName = menuName;
	}

	public Integer getMenuPrice() {
		return menuPrice;
	}

	public void setMenuPrice(Integer menuPrice) {
		this.menuPrice = menuPrice;
	}

	public String getImgPath() {
		return imgPath;
	}

	public void setImgPath(String imgPath) {
		this.imgPath = imgPath;
	}

	public String getMenuDesc() {
		return menuDesc;
	}

	public void setMenuDesc(String menuDesc) {
		this.menuDesc = menuDesc;
	}

	public Integer getSortNo() {
		return sortNo;
	}

	public void setSortNo(Integer sortNo) {
		this.sortNo = sortNo;
	}

	public String getVisibleYn() {
		return visibleYn;
	}

	public void setVisibleYn(String visibleYn) {
		this.visibleYn = visibleYn;
	}

	public String getSoldoutYn() {
		return soldoutYn;
	}

	public void setSoldoutYn(String soldoutYn) {
		this.soldoutYn = soldoutYn;
	}

	public String getUseYn() {
		return useYn;
	}

	public void setUseYn(String useYn) {
		this.useYn = useYn;
	}

	public String getDelYn() {
		return delYn;
	}

	public void setDelYn(String delYn) {
		this.delYn = delYn;
	}

	public String getRegAdminId() {
		return regAdminId;
	}

	public void setRegAdminId(String regAdminId) {
		this.regAdminId = regAdminId;
	}

	public Date getRegDate() {
		return regDate;
	}

	public void setRegDate(Date regDate) {
		this.regDate = regDate;
	}

	public String getUpdAdminId() {
		return updAdminId;
	}

	public void setUpdAdminId(String updAdminId) {
		this.updAdminId = updAdminId;
	}

	public Date getUpdDate() {
		return updDate;
	}

	public void setUpdDate(Date updDate) {
		this.updDate = updDate;
	}

	public String getSignatureYn() {
		return signatureYn;
	}

	public void setSignatureYn(String signatureYn) {
		this.signatureYn = signatureYn;
	}

	public String getMarketPriceYn() {
		return marketPriceYn;
	}

	public void setMarketPriceYn(String marketPriceYn) {
		this.marketPriceYn = marketPriceYn;
	}

	public String getPriceText() {
		return priceText;
	}

	public void setPriceText(String priceText) {
		this.priceText = priceText;
	}

}
