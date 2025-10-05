package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.model.IdType;
import com.example.demo.model.User;
import com.example.demo.model.UserRole;
import com.example.demo.repository.UserRepository;
import com.example.demo.util.IdGenerator;

@Service
public class UserService {

	@Autowired
	private final PasswordEncoder passwordEncoder;

	@Autowired
	private final IdGenerator idGenerator;

	@Autowired
	private final UserRepository userRepository;

	@Autowired
	private final AnnouncementService announcementService;

	@Autowired
	private final PostService postService;

	@Autowired
	private final LikeService likeService;

	@Autowired
	private final CommentService commentService;

	public UserService(PasswordEncoder passwordEncoder, IdGenerator idGenerator, UserRepository userRepository,
			AnnouncementService announcementService, PostService postService, CommentService commentService,
			LikeService likeService) {
		this.passwordEncoder = passwordEncoder;
		this.idGenerator = idGenerator;
		this.userRepository = userRepository;
		this.announcementService = announcementService;
		this.postService = postService;
		this.likeService = likeService;
		this.commentService = commentService;
	}

	public User createUser(String username, String password, UserRole userRole) throws Exception {
		Long newId = idGenerator.generateId(IdType.USER, null);
		String encodedPassword = passwordEncoder.encode(password);
		User newUser = new User(username, encodedPassword);
		newUser.setRole(userRole);
		newUser.setId(newId);

		try {
			userRepository.save(newUser);
			System.out.println("Yeni kullanıcı başarıyla kaydedildi.");
			return newUser;
		} catch (Exception e) {
			System.err.println("Kullanıcı kaydedilirken bir hata oluştu.");
			throw e;
		}
	}

	public void deleteUser(long userId) {
		if (findUserById(userId) != null && !findUserById(userId).isAdmin()) {
			try {
				commentService.deleteUserComments(userId);
				likeService.deleteUserLikes(userId);
				postService.deleteUserPosts(userId);
				announcementService.deleteUserAnnouncements(userId);
				userRepository.deleteById(userId);
				System.out.println("Kullanıcı silme işlemi başarılı.");
			} catch (Exception e) {
				System.err.println("Kullanıcı silinirken bir hata oluştu.");
			}
		} else {
			System.out.println(
					"Bu kullanıcı silinemez. (Kullanıcı adı mevcut değil veya silinmek istenen hesap bir admin hesabı.)");
			;
		}
	}

	private User findUserByUsername(String username) {
		return userRepository.findByUsername(username);
	}

	private User findUserById(long id) {
		return userRepository.findById(id);
	}

	public List<User> getAllUsers() {
		return userRepository.findAll();
	}

	public long getUserId(String username) {
		if (userRepository.findByUsername(username) == null) {
			return -1;
		}

		return userRepository.findByUsername(username).getId();
	}

	public boolean userExistsByUsername(String username) {
		return userRepository.existsByUsername(username) ? true : false;
	}

	public boolean userExistsById(long id) {
		return userRepository.existsById(id);
	}

	public boolean isAdmin(String username) {
		if (findUserByUsername(username) != null) {
			return findUserByUsername(username).isAdmin();
		}
		return false;
	}

	public void changeUsername(String username, String newUsername) {
		User user = findUserByUsername(username);
		if (username != null) {
			user.setUsername(newUsername);
			userRepository.save(user);
		}
	}

	public void changePassword(String username, String newPassword) {
		User user = findUserByUsername(username);
		if (user != null) {
			String encodedPassword = passwordEncoder.encode(newPassword);
			user.setPassword(encodedPassword);
			userRepository.save(user);
		}
	}

	public boolean passwordMatches(String rawPassword, String username) {
		User user = findUserByUsername(username);
		return passwordEncoder.matches(rawPassword, user.getPassword());
	}
}
