package com.example.demo.dto;

import java.time.LocalDateTime;

public class FeedAnnouncement {
	private String username;
	private long announcementId;
	private String content;
	private LocalDateTime creationDate;

	public FeedAnnouncement(String username, long announcementId, String content, LocalDateTime creationDate) {
		this.username = username;
		this.announcementId = announcementId;
		this.content = content;
		this.creationDate = creationDate;
	}

	public long getId() {
		return announcementId;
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

	@Override
	public String toString() {
		return "FeedPostDto{" + "id=" + announcementId + '\'' + ", content='" + content + '\'' + ", creationDate="
				+ creationDate + '\'' + ", username='" + username + '\'' + '}';
	}

}
