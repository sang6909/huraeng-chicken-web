package egovframework.hoprestaurant.vo;

public class MenuSearchVO {

	// ===== 검색 조건 =====
	private Long categoryId;
	private String keyword;
	private String useYn;
	private String soldoutYn;
	private String visibleYn;
	private String delYn;
	private String signatureYn;

	// ===== 페이징(eGov 표준) =====
	private int pageIndex = 1;
	private int pageUnit = 10;
	private int pageSize = 10;

	private int firstIndex;
	private int lastIndex;
	private int recordCountPerPage;

	// getter / setter
	public Long getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(Long categoryId) {
		this.categoryId = categoryId;
	}

	public String getKeyword() {
		return keyword;
	}

	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}

	public String getUseYn() {
		return useYn;
	}

	public void setUseYn(String useYn) {
		this.useYn = useYn;
	}

	public String getSoldoutYn() {
		return soldoutYn;
	}

	public void setSoldoutYn(String soldoutYn) {
		this.soldoutYn = soldoutYn;
	}

	public int getPageIndex() {
		return pageIndex;
	}

	public void setPageIndex(int pageIndex) {
		this.pageIndex = pageIndex;
	}

	public int getPageUnit() {
		return pageUnit;
	}

	public void setPageUnit(int pageUnit) {
		this.pageUnit = pageUnit;
	}

	public int getPageSize() {
		return pageSize;
	}

	public void setPageSize(int pageSize) {
		this.pageSize = pageSize;
	}

	public int getFirstIndex() {
		return firstIndex;
	}

	public void setFirstIndex(int firstIndex) {
		this.firstIndex = firstIndex;
	}

	public int getLastIndex() {
		return lastIndex;
	}

	public void setLastIndex(int lastIndex) {
		this.lastIndex = lastIndex;
	}

	public int getRecordCountPerPage() {
		return recordCountPerPage;
	}

	public void setRecordCountPerPage(int recordCountPerPage) {
		this.recordCountPerPage = recordCountPerPage;
	}

	public String getVisibleYn() {
		return visibleYn;
	}

	public void setVisibleYn(String visibleYn) {
		this.visibleYn = visibleYn;
	}

	public String getDelYn() {
		return delYn;
	}

	public void setDelYn(String delYn) {
		this.delYn = delYn;
	}

	public String getSignatureYn() {
		return signatureYn;
	}

	public void setSignatureYn(String signatureYn) {
		this.signatureYn = signatureYn;
	}

}
