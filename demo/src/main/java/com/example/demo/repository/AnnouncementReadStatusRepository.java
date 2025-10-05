package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.AnnouncementReadStatus;

@Repository
public interface AnnouncementReadStatusRepository extends JpaRepository<AnnouncementReadStatus, Long> {

	long countByUserIdAndIsReadFalse(Long userId);

	@Transactional
	@Modifying
	@Query("UPDATE AnnouncementReadStatus ars SET ars.isRead = true WHERE ars.userId = :userId AND ars.isRead = false")
	void markAllAsReadForUser(Long userId);
}
