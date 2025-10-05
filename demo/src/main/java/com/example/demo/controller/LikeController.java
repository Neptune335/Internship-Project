package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.demo.dto.UserDto;
import com.example.demo.model.Like;
import com.example.demo.service.LikeService;
import com.example.demo.service.PostService;
import com.example.demo.service.UserService;

import java.util.HashMap;
import java.util.Map;

@Controller
public class LikeController {

	@Autowired
	private UserService userService;

	@Autowired
	private LikeService likeService;

	@Autowired
	private PostService postService;

	LikeController(UserService userService) {
		this.userService = userService;
	}

	@PostMapping("/api/likes/toggle")
	@ResponseBody
	@Transactional
	public ResponseEntity<Map<String, Object>> toggleLike(@RequestParam Long postId) {
		Map<String, Object> response = new HashMap<>();
		UserDto loggedInUser = loggedInUser();

		if (loggedInUser == null) {
			response.put("success", false);
			response.put("message", "Beğeni işlemi için giriş yapmalısınız.");
			return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED); // HTTP 401
		}

		Long userId = loggedInUser.getId();

		try {
			if (!postService.postExists(postId)) {
				response.put("success", false);
				response.put("message", "Beğenilmek istenen gönderi bulunamadı.");
				return new ResponseEntity<>(response, HttpStatus.NOT_FOUND); // HTTP 404
			}

			Like existingLike = likeService.getLike(userId, postId);

			if (existingLike != null) {
				likeService.deleteLike(existingLike);
				response.put("success", true);
				response.put("action", "unliked");
				response.put("message", "Beğeni kaldırıldı.");

			} else {
				likeService.createLike(userId, postId);
				response.put("success", true);
				response.put("action", "liked");
				response.put("message", "Gönderi beğenildi.");
			}

			long likeCount = likeService.getLikeCountForPost(postId);
			response.put("likeCount", likeCount);

			return new ResponseEntity<>(response, HttpStatus.OK); // HTTP 200

		} catch (Exception e) {
			System.err.println("Beğeni işlemi sırasında hata oluştu: " + e.getMessage());
			response.put("success", false);
			response.put("message", "Beğeni işlemi sırasında bir hata oluştu: " + e.getMessage());
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR); // HTTP 500
		}
	}

	@ModelAttribute("loggedInUser")
	public UserDto loggedInUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()
				|| !userService.userExistsByUsername(authentication.getName())) {
			System.out.println("Kullanıcı girişi bulunamadı.");
			return null;
		}

		String username = authentication.getName();
		boolean isAdmin = authentication.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
		long userId = userService.getUserId(username);

		UserDto loggedInUser = new UserDto(userId, username, isAdmin);
		return loggedInUser;
	}

}
