package egovframework.hoprestaurant.vo;

public class SitePopupVO {

	private Long popupId;
	private String title;
	private String badgeText;
	private String imgPath;
	private String origFileName;
	private String imgViewUrl; // 화면 출력용 (DB 컬럼 아님)
	private String linkUrl;
	private String linkTarget; // SELF / BLANK
	private String startAt;    // YYYY-MM-DD
	private String endAt;      // YYYY-MM-DD
	private Integer sortNo;
	private String activeYn;   // Y / N
	private String delYn;      // Y / N
	private String regAdminId;
	private String updAdminId;
	private String createdAt;
	private String updatedAt;

	public Long getPopupId() {
		return popupId;
	}
	public void setPopupId(Long popupId) {
		this.popupId = popupId;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getBadgeText() {
		return badgeText;
	}
	public void setBadgeText(String badgeText) {
		this.badgeText = badgeText;
	}
	public String getImgPath() {
		return imgPath;
	}
	public void setImgPath(String imgPath) {
		this.imgPath = imgPath;
	}
	public String getOrigFileName() {
		return origFileName;
	}
	public void setOrigFileName(String origFileName) {
		this.origFileName = origFileName;
	}
	public String getImgViewUrl() {
		return imgViewUrl;
	}
	public void setImgViewUrl(String imgViewUrl) {
		this.imgViewUrl = imgViewUrl;
	}
	public String getLinkUrl() {
		return linkUrl;
	}
	public void setLinkUrl(String linkUrl) {
		this.linkUrl = linkUrl;
	}
	public String getLinkTarget() {
		return linkTarget;
	}
	public void setLinkTarget(String linkTarget) {
		this.linkTarget = linkTarget;
	}
	public String getStartAt() {
		return startAt;
	}
	public void setStartAt(String startAt) {
		this.startAt = startAt;
	}
	public String getEndAt() {
		return endAt;
	}
	public void setEndAt(String endAt) {
		this.endAt = endAt;
	}
	public Integer getSortNo() {
		return sortNo;
	}
	public void setSortNo(Integer sortNo) {
		this.sortNo = sortNo;
	}
	public String getActiveYn() {
		return activeYn;
	}
	public void setActiveYn(String activeYn) {
		this.activeYn = activeYn;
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
	public String getUpdAdminId() {
		return updAdminId;
	}
	public void setUpdAdminId(String updAdminId) {
		this.updAdminId = updAdminId;
	}
	public String getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(String createdAt) {
		this.createdAt = createdAt;
	}
	public String getUpdatedAt() {
		return updatedAt;
	}
	public void setUpdatedAt(String updatedAt) {
		this.updatedAt = updatedAt;
	}
}