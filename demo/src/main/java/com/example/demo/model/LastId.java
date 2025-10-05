package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "last_id")
public class LastId {

	@Id
	@Enumerated(EnumType.STRING)
	@Column(name = "id_type", updatable = false, nullable = false, unique = true)
	private IdType idType;

	@Column(name = "last_id", nullable = false)
	private long lastId;

	public LastId() {
	}

	public LastId(IdType idType, long lastId) {
		this.idType = idType;
		this.lastId = lastId;
	}

	public IdType getIdType() {
		return idType;
	}

	public void setIdType(IdType idType) {
		this.idType = idType;
	}

	public long getLastId() {
		return lastId;
	}

	public void setLastId(long lastId) {
		this.lastId = lastId;
	}

}
