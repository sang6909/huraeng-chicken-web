package egovframework.hoprestaurant.vo;

import java.util.Date;

public class BoardCommentVO {

	private Long cmtId;
	private Long postId;
	private String content;
	private String writerName;
	private String writerId;
	private Date createdAt;

	public Long getCmtId() {
		return cmtId;
	}

	public void setCmtId(Long cmtId) {
		this.cmtId = cmtId;
	}

	public Long getPostId() {
		return postId;
	}

	public void setPostId(Long postId) {
		this.postId = postId;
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

	public Date getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}
}
