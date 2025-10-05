package com.example.demo.dto;

import java.time.LocalDateTime;

public class FeedPost {
	private String username;
	private long postId;
	private String content;
	private LocalDateTime creationDate;
	private boolean likedByCurrentUser;
	private int likeCount;

	public FeedPost(String username, long postId, String content, LocalDateTime creationDate,
			boolean likedByCurrentUser, int likeCount) {
		this.postId = postId;
		this.content = content;
		this.creationDate = creationDate;
		this.username = username;
		this.likedByCurrentUser = likedByCurrentUser;
		this.likeCount = likeCount;
	}

	public long getId() {
		return postId;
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

	public boolean isLikedByCurrentUser() {
		return likedByCurrentUser;
	}

	public void setLikedByCurrentUser(boolean likedByCurrentUser) {
		this.likedByCurrentUser = likedByCurrentUser;
	}

	public int getLikeCount() {
		return likeCount;
	}

	public void setLikeCount(int likeCount) {
		this.likeCount = likeCount;
	}

	@Override
	public String toString() {
		return "FeedPostDto{" + "id=" + postId + '\'' + ", content='" + content + '\'' + ", creationDate="
				+ creationDate + ", username='" + username + '\'' + ", likedByCurrentUser=" + likedByCurrentUser + '\''
				+ ", likeCount=" + likeCount + '\'' + '}';
	}
}
