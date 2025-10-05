package com.example.demo.dto;

import java.time.LocalDateTime;

public class FeedComment {
	private Long commentId;
	private String content;
	private LocalDateTime creationDate;
	private String username;

	public FeedComment(Long commentId, String content, LocalDateTime creationDate, String username) {
		this.commentId = commentId;
		this.content = content;
		this.creationDate = creationDate;
		this.username = username;
	}

	public Long getId() {
		return commentId;
	}

	public String getContent() {
		return content;
	}

	public LocalDateTime getCreationDate() {
		return creationDate;
	}

	public String getUsername() {
		return username;
	}

	public void setId(Long commentId) {
		this.commentId = commentId;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public void setCreationDate(LocalDateTime creationDate) {
		this.creationDate = creationDate;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	@Override
	public String toString() {
		return "CommentDto{" + "id=" + commentId + ", content='" + content + '\'' + ", creationDate=" + creationDate
				+ ", username='" + username + '\'' + '}';
	}
}