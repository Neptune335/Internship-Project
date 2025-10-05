package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
public class Comment {

	@Id
	@Column(name = "comment_id", updatable = false, nullable = false)
	private Long commentId;

	@Column(name = "content", columnDefinition = "TEXT", nullable = false)
	private String content;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "post_id", nullable = false)
	private Long postId;

	@Column(name = "creation_date", nullable = false, updatable = false)
	private LocalDateTime creationDate;

	public Comment() {
	}

	public Comment(String content, Long userId, Long postId) {
		this.content = content;
		this.userId = userId;
		this.postId = postId;
	}

	@PrePersist
	protected void onCreate() {
		this.creationDate = LocalDateTime.now();
	}

	public Long getId() {
		return commentId;
	}

	public void setId(Long commentId) {
		this.commentId = commentId;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Long getPostId() {
		return postId;
	}

	public void setPostId(Long postId) {
		this.postId = postId;
	}

	public LocalDateTime getCreationDate() {
		return creationDate;
	}

	public void setCreationDate(LocalDateTime creationDate) {
		this.creationDate = creationDate;
	}

	@Override
	public String toString() {
		return "Comment{" + "id=" + commentId + '\'' + ", content='" + content + '\'' + ", userId=" + userId + '\''
				+ ", postId=" + postId + '\'' + ", creationDate=" + creationDate + '\'' + '}';
	}
}