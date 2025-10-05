package com.example.demo.model;

public enum IdType {
	USER(false), ADMIN(false), POST(true), ANNOUNCEMENT(true), LIKE(true), COMMENT(true);

	private boolean requiresParentId;

	private IdType(boolean requiresParentId) {
		this.requiresParentId = requiresParentId;
	}

	public boolean requiresParentId() {
		return requiresParentId;
	}
}
