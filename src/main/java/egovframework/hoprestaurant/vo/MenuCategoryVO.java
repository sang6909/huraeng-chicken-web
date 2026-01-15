package egovframework.hoprestaurant.vo;

public class MenuCategoryVO {
	private Long categoryId;
	private String categoryName;
	private Integer sortNo;
	private String useYn;

	private String regAdminId;
	private String updAdminId;

	// getter/setter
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

	public Integer getSortNo() {
		return sortNo;
	}

	public void setSortNo(Integer sortNo) {
		this.sortNo = sortNo;
	}

	public String getUseYn() {
		return useYn;
	}

	public void setUseYn(String useYn) {
		this.useYn = useYn;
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
}
