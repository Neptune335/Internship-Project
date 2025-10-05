package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.dto.FeedAnnouncement;
import com.example.demo.model.Announcement;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

	@Query("SELECT new com.example.demo.dto.FeedAnnouncement(u.username, a.announcementId, a.content, a.creationDate) "
			+ "FROM Announcement a JOIN User u ON a.userId = u.id " + "ORDER BY a.creationDate DESC")
	List<FeedAnnouncement> findAllAnnouncementsWithUsernamesOrderedByCreationDateDesc();

	@Query("SELECT new com.example.demo.dto.FeedAnnouncement(u.username, a.announcementId, a.content, a.creationDate) "
			+ "FROM Announcement a JOIN User u ON a.userId = u.id " + "WHERE a.userId = :targetUserId "
			+ "ORDER BY a.creationDate DESC")
	List<FeedAnnouncement> findUserAnnouncementsWithUsernameOrderedByCreationDateDesc(Long targetUserId);

	Announcement findByAnnouncementId(Long announcementId);

	void deleteByAnnouncementId(Long announcementId);

	void deleteByUserId(Long userId);

}
