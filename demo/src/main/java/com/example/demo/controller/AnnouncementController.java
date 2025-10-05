package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.dto.FeedAnnouncement;
import com.example.demo.dto.UserDto;
import com.example.demo.service.AnnouncementService;
import com.example.demo.service.UserService;
import com.example.demo.util.UrlEncoderUtil;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class AnnouncementController {

	@Autowired
	private UserService userService;

	@Autowired
	private AnnouncementService announcementService;

	AnnouncementController(UserService userService, AnnouncementService announcementService) {
		this.userService = userService;
		this.announcementService = announcementService;
	}

	@GetMapping("/announcements")
	public String showFeed(Model model, HttpServletResponse response, @RequestParam(required = false) String message,
			@RequestParam(required = false) String success) {

		UserDto loggedInUser = loggedInUser();

		if (loggedInUser == null) {
			return "redirect:/login?message="
					+ UrlEncoderUtil.encodeUrl("Duyuruları görüntülemek için lütfen giriş yapın.");
		}

		model.addAttribute("user", loggedInUser);

		List<FeedAnnouncement> announcements = announcementService.getAnnouncements();
		model.addAttribute("announcements", announcements);

		if (message != null) {
			model.addAttribute("param.message", message);
			model.addAttribute("param.success", success);
		}

		return "announcements";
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
