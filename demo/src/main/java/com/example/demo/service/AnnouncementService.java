package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.example.demo.dto.FeedAnnouncement;
import com.example.demo.model.Announcement;
import com.example.demo.model.AnnouncementReadStatus;
import com.example.demo.model.IdType;
import com.example.demo.model.User;
import com.example.demo.repository.AnnouncementReadStatusRepository;
import com.example.demo.repository.AnnouncementRepository;
import com.example.demo.util.IdGenerator;

@Service
public class AnnouncementService {
	@Autowired
	private IdGenerator idGenerator;

	@Autowired
	private AnnouncementRepository announcementRepository;

	@Autowired
	private AnnouncementReadStatusRepository readStatusRepository;

	@Autowired
	private UserService userService;

	@Autowired
	private SimpMessagingTemplate messagingTemplate;

	public Announcement createAnnouncement(String content, long userId) throws Exception {
		Long newId = idGenerator.generateId(IdType.ANNOUNCEMENT, userId);
		Announcement newAnnouncement = new Announcement(content, userId);
		newAnnouncement.setId(newId);

		try {
			announcementRepository.save(newAnnouncement);
			messagingTemplate.convertAndSend("/topic/announcements", "Yeni bir duyuru eklendi.");
			System.out.println("Yeni duyuru başarıyla kaydedildi.");

			List<User> allUsers = userService.getAllUsers();

			if (allUsers != null) {
				for (User user : allUsers) {
					AnnouncementReadStatus status = new AnnouncementReadStatus(user.getId(), newAnnouncement.getId());
					readStatusRepository.save(status);

					long unreadCount = readStatusRepository.countByUserIdAndIsReadFalse(user.getId());

					messagingTemplate.convertAndSendToUser(user.getUsername(), "/queue/notifications",
							"Yeni bir duyuru var! Toplam okunmamış: " + unreadCount);
				}
			}

			return newAnnouncement;
		} catch (Exception e) {
			System.err.println("Duyuru kaydedilirken bir hata oluştu.");
			throw e;
		}

	}

	public Announcement findAnnouncementById(long announcementId) {
		return announcementRepository.findByAnnouncementId(announcementId);
	}

	public void deleteAnnouncement(Announcement announcement) {
		if (announcement == null) {
			System.out.println("Kullanıcı bulunamadı.");
		} else {
			announcementRepository.deleteById(announcement.getId());
		}
	}

	public List<FeedAnnouncement> getAnnouncements() {
		return announcementRepository.findAllAnnouncementsWithUsernamesOrderedByCreationDateDesc();
	}

	public List<FeedAnnouncement> getUserAnnouncements(long id) {
		return announcementRepository.findUserAnnouncementsWithUsernameOrderedByCreationDateDesc(id);
	}

	public void deleteUserAnnouncements(long userId) {
		announcementRepository.deleteByUserId(userId);
	}

}
