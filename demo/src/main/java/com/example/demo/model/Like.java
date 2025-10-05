package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(name = "likes", uniqueConstraints = { @UniqueConstraint(columnNames = { "user_id", "post_id" }) })
public class Like {

	@Id
	@Column(name = "id", updatable = false, nullable = false)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "post_id", nullable = false)
	private Long postId;

	@Column(name = "creation_date", nullable = false, updatable = false)
	private LocalDateTime creationDate;

	public Like() {
	}

	public Like(Long userId, Long postId) {
		this.userId = userId;
		this.postId = postId;
	}

	@PrePersist
	protected void onCreate() {
		this.creationDate = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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
		return "Like{" + "id=" + id + ", userId=" + userId + ", postId=" + postId + ", creationDate=" + creationDate
				+ '}';
	}
}
