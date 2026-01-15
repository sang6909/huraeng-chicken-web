package egovframework.hoprestaurant.vo;

public class BoardSearchVO {

	private String boardCode; // NOTICE, QNA, REVIEW

	private Integer pageIndex = 1; // 1부터
	private Integer pageSize = 10;

	private Integer firstIndex; // (pageIndex-1)*pageSize
	private Integer recordCountPerPage; // pageSize

	public String getBoardCode() {
		return boardCode;
	}

	public void setBoardCode(String boardCode) {
		this.boardCode = boardCode;
	}

	public Integer getPageIndex() {
		return pageIndex;
	}

	public void setPageIndex(Integer pageIndex) {
		this.pageIndex = pageIndex;
	}

	public Integer getPageSize() {
		return pageSize;
	}

	public void setPageSize(Integer pageSize) {
		this.pageSize = pageSize;
	}

	public Integer getFirstIndex() {
		return firstIndex;
	}

	public void setFirstIndex(Integer firstIndex) {
		this.firstIndex = firstIndex;
	}

	public Integer getRecordCountPerPage() {
		return recordCountPerPage;
	}

	public void setRecordCountPerPage(Integer recordCountPerPage) {
		this.recordCountPerPage = recordCountPerPage;
	}
}