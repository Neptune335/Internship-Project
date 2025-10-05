package com.example.demo.model;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

	@Id
	@Column(name = "id", unique = true, updatable = false, nullable = false)
	private Long id;

	@Column(name = "username", unique = true, nullable = false, length = 16)
	private String username;

	@Column(name = "password", nullable = false, length = 60)
	private String password;

	@Column(name = "biography", length = 100)
	private String biography;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private UserRole userRole = UserRole.USER;

	public User() {
	}

	public User(String username, String password) {
		this.username = username;
		this.password = password;
		this.userRole = UserRole.USER;
		this.biography = "";
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public UserRole getRole() {
		return userRole;
	}

	public void setRole(UserRole role) {
		this.userRole = role;
	}

	public String getBiography() {
		return biography;
	}

	public void setBiography(String biography) {
		this.biography = biography;
	}

	public boolean isAdmin() {
		return (userRole == UserRole.ADMIN);
	}

	@Override
	public String toString() {
		return "User{" + "id=" + id + '\'' + ", username='" + username + '\'' + ", password='" + password + '\''
				+ ", role='" + userRole + '\'' + '}';
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		User user = (User) o;
		return Objects.equals(id, user.id);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}
}