package com.example.demo.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "POSTS")
public class Post {
	@Id
	@Column(name = "id", updatable = false, nullable = false)
	private long postId;

	@Column(name = "user_id", nullable = false)
	private long userId;

	@Column(name = "content", columnDefinition = "TEXT", nullable = false)
	private String content;

	@Column(name = "creation_date", nullable = false, updatable = false)
	private LocalDateTime creationDate;

	public Post() {
	}

	public Post(String content, long userId) {
		this.userId = userId;
		this.content = content;
	}

	@PrePersist
	protected void onCreate() {
		this.creationDate = LocalDateTime.now();
	}

	public Long getId() {
		return postId;
	}

	public void setId(Long postId) {
		this.postId = postId;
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

	public LocalDateTime getCreationDate() {
		return creationDate;
	}

	public void setCreationDate(LocalDateTime creationDate) {
		this.creationDate = creationDate;
	}

	@Override
	public String toString() {
		return "Post{" + "id=" + postId + '\'' + ", content='" + content + '\'' + ", userId=" + userId + '\''
				+ ", postId=" + postId + '\'' + ", creationDate=" + creationDate + '}';
	}
}
