package com.example.demo.dto;

public class UserDto {
	private long id;
	private String username;
	private String biography;
	private final boolean isAdmin;

	public UserDto(long id, String username, boolean isAdmin) {
		this.id = id;
		this.username = username;
		this.isAdmin = isAdmin;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getBiography() {
		return biography;
	}

	public void setBiography(String biography) {
		this.biography = biography;
	}

	public boolean isAdmin() {
		return isAdmin;
	}

}
