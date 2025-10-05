package com.example.demo.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "announcements")
public class Announcement {

	@Id
	@Column(name = "announcement_id", updatable = false, nullable = false)
	private Long announcementId;

	@Column(name = "content", columnDefinition = "TEXT", nullable = false)
	private String content;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "creation_date", nullable = false, updatable = false)
	private LocalDateTime creationDate;

	public Announcement() {
	}

	public Announcement(String content, long userId) {
		this.content = content;
		this.userId = userId;

	}

	@PrePersist
	protected void onCreate() {
		this.creationDate = LocalDateTime.now();
	}

	public Long getId() {
		return announcementId;
	}

	public void setId(Long announcementId) {
		this.announcementId = announcementId;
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
		return "Announcement{" + "id=" + announcementId + '\'' + ", content='" + content + '\'' + ", userId=" + userId
				+ '\'' + ", creationDate=" + creationDate + '\'' + '}';
	}
}
