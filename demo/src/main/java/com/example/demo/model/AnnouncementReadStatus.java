package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "announcement_read_status")
public class AnnouncementReadStatus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "user_id", nullable = false)
	private Long userId;

	@Column(name = "announcement_id", nullable = false)
	private Long announcementId;

	@Column(name = "is_read", nullable = false)
	private boolean isRead = false;

	public AnnouncementReadStatus() {
	}

	public AnnouncementReadStatus(Long userId, Long announcementId) {
		this.userId = userId;
		this.announcementId = announcementId;
		this.isRead = false;
	}

	// Getters and Setters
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

	public Long getAnnouncementId() {
		return announcementId;
	}

	public void setAnnouncementId(Long announcementId) {
		this.announcementId = announcementId;
	}

	public boolean isRead() {
		return isRead;
	}

	public void setRead(boolean isRead) {
		this.isRead = isRead;
	}
}
