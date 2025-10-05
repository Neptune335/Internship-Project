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

import com.example.demo.dto.FeedPost;
import com.example.demo.dto.UserDto;
import com.example.demo.service.PostService;
import com.example.demo.service.UserService;
import com.example.demo.util.UrlEncoderUtil;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class FeedController {

	@Autowired
	private final UserService userService;

	@Autowired
	private PostService postService;

	FeedController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/feed")
	public String showFeed(Model model, HttpServletResponse response, @RequestParam(required = false) String message,
			@RequestParam(required = false) Boolean success) {

		UserDto loggedInUser = loggedInUser();
		if (loggedInUser == null) {
			return "redirect:/login?message="
					+ UrlEncoderUtil.encodeUrl("Feed'i görüntülemek için lütfen giriş yapın.");
		}

		model.addAttribute("user", loggedInUser);

		List<FeedPost> posts = postService.getAllPosts(loggedInUser.getId());
		model.addAttribute("posts", posts);

		if (message != null) {
			model.addAttribute("param.message", message);
			model.addAttribute("param.success", success);
		}

		return "feed";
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