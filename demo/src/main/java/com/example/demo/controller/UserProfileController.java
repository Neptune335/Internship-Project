package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.dto.FeedPost;
import com.example.demo.dto.UserDto;
import com.example.demo.repository.PostRepository;
import com.example.demo.service.UserService;
import com.example.demo.util.UrlEncoderUtil;

@Controller
public class UserProfileController {
	@Autowired
	private UserService userService;

	@Autowired
	private PostRepository postRepository;

	@GetMapping("/user-profile/{username}")
	public String viewUserProfile(Model model, @PathVariable String username,
			@RequestParam(defaultValue = "feed") String source, @RequestParam(required = false) String message,
			@RequestParam(required = false) String success) {
		UserDto loggedInUser = loggedInUser();

		if (loggedInUser == null) {
			return "redirect:/login?message="
					+ UrlEncoderUtil.encodeUrl("Profilleri görüntülemek için lütfen giriş yapınız.") + "&success=false";
		}

		if (username == null || !userService.userExistsByUsername(username)) {
			return "redirect:/" + source + "?message=" + UrlEncoderUtil.encodeUrl("Kullanıcı bulunamadı.")
					+ "&success=false";
		}

		UserDto viewUser = new UserDto(userService.getUserId(username), username, userService.isAdmin(username));

		List<FeedPost> userPosts = postRepository.findUserPostsWithUsernameAndLikeStatusOrderedByCreationDateDesc(
				userService.getUserId(username), loggedInUser.getId());

		model.addAttribute("user", loggedInUser);
		model.addAttribute("viewUser", viewUser);
		model.addAttribute("userPosts", userPosts);

		if (viewUser.getId() == loggedInUser.getId()) {
			return "redirect:/profile";
		}

		if (message != null) {
			model.addAttribute("param.message", message);
			model.addAttribute("param.success", success);
		}
		return "user-profile";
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
