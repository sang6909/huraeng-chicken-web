package egovframework.hoprestaurant.vo;

import java.util.Date;

public class BoardPostVO {

	// =====================
	// 기본 PK / FK
	// =====================
	private Long postId;
	private Long boardId;
	private String boardCode;

	// =====================
	// 게시글 기본
	// =====================
	private String title;
	private String content;

	// =====================
	// 작성자 정보
	// =====================
	private String writerName;
	private String writerId; // 회원이면 userId
	private String password; // 비회원 비밀번호

	// =====================
	// 상태값
	// =====================
	private Integer viewCnt;
	private String noticeYn; // 공지 여부
	private String secretYn; // 비공개(QNA)
	private String answeredYn; // 답변 완료(QNA)
	private String useYn;
	private String delYn;

	// =====================
	// 날짜
	// =====================
	private Date createdAt;
	private Date updatedAt;

	// =====================
	// 화면용(조인/계산)
	// =====================
	private Integer commentCnt; // 답변 개수
	private boolean mine; // 로그인 사용자 본인 글 여부

	// =====================
	// getter / setter
	// =====================
	public Long getPostId() {
		return postId;
	}

	public void setPostId(Long postId) {
		this.postId = postId;
	}

	public Long getBoardId() {
		return boardId;
	}

	public void setBoardId(Long boardId) {
		this.boardId = boardId;
	}

	public String getBoardCode() {
		return boardCode;
	}

	public void setBoardCode(String boardCode) {
		this.boardCode = boardCode;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getWriterName() {
		return writerName;
	}

	public void setWriterName(String writerName) {
		this.writerName = writerName;
	}

	public String getWriterId() {
		return writerId;
	}

	public void setWriterId(String writerId) {
		this.writerId = writerId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Integer getViewCnt() {
		return viewCnt;
	}

	public void setViewCnt(Integer viewCnt) {
		this.viewCnt = viewCnt;
	}

	public String getNoticeYn() {
		return noticeYn;
	}

	public void setNoticeYn(String noticeYn) {
		this.noticeYn = noticeYn;
	}

	public String getSecretYn() {
		return secretYn;
	}

	public void setSecretYn(String secretYn) {
		this.secretYn = secretYn;
	}

	public String getAnsweredYn() {
		return answeredYn;
	}

	public void setAnsweredYn(String answeredYn) {
		this.answeredYn = answeredYn;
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

	public Date getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

	public Date getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Date updatedAt) {
		this.updatedAt = updatedAt;
	}

	public Integer getCommentCnt() {
		return commentCnt;
	}

	public void setCommentCnt(Integer commentCnt) {
		this.commentCnt = commentCnt;
	}

	public boolean isMine() {
		return mine;
	}

	public void setMine(boolean mine) {
		this.mine = mine;
	}
}
