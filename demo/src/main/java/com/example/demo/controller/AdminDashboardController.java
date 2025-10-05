package com.example.demo.controller;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;

import com.example.demo.dto.FeedAnnouncement;
import com.example.demo.dto.UserDto;
import com.example.demo.model.Announcement;
import com.example.demo.model.UserRole;
import com.example.demo.service.AnnouncementService;
import com.example.demo.service.UserService;
import com.example.demo.util.*;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;

@Controller
public class AdminDashboardController {

	@Autowired
	private AnnouncementService announcementService;

	@Autowired
	private UserService userService;

	private static final Pattern ALLOWED_CHARS = Pattern.compile("^[a-zA-Z0-9_.]+$");

	public AdminDashboardController(AnnouncementService announcementService, UserService userService) {
		this.announcementService = announcementService;
		this.userService = userService;
	}

	@GetMapping("/admin-dashboard")
	public String showAdminDashboard(Model model, HttpServletResponse response,
			@RequestParam(value = "MESSAGE", required = false) String message,
			@RequestParam(value = "SUCCESS", required = false) Boolean success) {

		UserDto loggedInUser = loggedInUser();

		if (loggedInUser == null) {
			return "redirect:/login?message=" + UrlEncoderUtil.encodeUrl("Lütfen giriş yapın.") + "&success=false";
		}

		if (!loggedInUser.isAdmin()) {
			return ("redirect:/login?message="
					+ UrlEncoderUtil
							.encodeUrl("Admin paneline erişim için admin hesabı gereklidir. Lütfen tekrar giriş yapın.")
					+ "&success=false");
		}

		model.addAttribute("user", loggedInUser);
		model.addAttribute("isAdmin", loggedInUser.isAdmin());

		List<FeedAnnouncement> userAnnouncements = announcementService.getUserAnnouncements(loggedInUser.getId());
		model.addAttribute("announcements", userAnnouncements);

		if (message != null) {
			model.addAttribute("param.message", message);
			model.addAttribute("param.success", success);
		}

		return "admin-dashboard";
	}

	@PostMapping("/admin-dashboard/create-announcement")
	public RedirectView createAnnouncement(@RequestParam String content) {

		UserDto loggedInUser = loggedInUser();

		if (loggedInUser == null) {
			return new RedirectView("/login?message="
					+ UrlEncoderUtil.encodeUrl("Duyuru eklemek için lütfen giriş yapın.") + "&success=false");
		}

		if (!loggedInUser.isAdmin()) {
			return new RedirectView("/login?message="
					+ UrlEncoderUtil
							.encodeUrl("Duyuru oluşturmak için admin hesabı gereklidir. Lütfen tekrar giriş yapınız.")
					+ "&success=false");
		}

		if (content == null || content.trim().isEmpty()) {
			return new RedirectView("/admin-dashboard?message=" + UrlEncoderUtil.encodeUrl("Duyuru içeriği boş olamaz.")
					+ "&success=false");
		}

		content = content.replaceAll("[\\r\\n]{3,}", "\n\n").replaceAll("\s{2,}", "\s").trim();

		try {
			announcementService.createAnnouncement(content, loggedInUser.getId());
			System.out.println("Yeni duyuru kaydedildi: " + content + " (Kullanıcı ID: " + loggedInUser.getId() + ")");
			return new RedirectView("/admin-dashboard?message="
					+ UrlEncoderUtil.encodeUrl("Duyurunuz başarıyla oluşturuldu.") + "&success=true");
		} catch (Exception e) {
			System.err.println("Duyuru kaydı sırasında bir hata oluştu: " + e.getMessage());
			return new RedirectView("/admin-dashboard?message="
					+ UrlEncoderUtil.encodeUrl("Duyuru oluşturulurken bir hata oluştu. Lütfen tekrar deneyiniz.")
					+ "&success=false");
		}

	}

	@Transactional
	@PostMapping("/admin-dashboard/delete-announcement")
	public RedirectView delete(@RequestParam Long announcementId) {
		Announcement announcementToDelete = announcementService.findAnnouncementById(announcementId);
		UserDto loggedInUser = loggedInUser();

		if (loggedInUser == null) {
			return new RedirectView(
					"/login?message=" + UrlEncoderUtil.encodeUrl("Lütfen önce giriş yapınız." + "&success=false"));
		}

		if (!loggedInUser.isAdmin()) {
			return new RedirectView("/login?message="
					+ UrlEncoderUtil.encodeUrl(
							"Kullanıcı oluşturmak için admin hesabı gereklidir. Lütfen tekrar giriş yapınız.")
					+ "&success=false");
		}

		if (announcementToDelete == null) {
			return new RedirectView("/profile?message="
					+ UrlEncoderUtil.encodeUrl("Duyuru bulunamadı veya zaten silinmiş." + "&success=false"));
		}

		try {
			announcementService.deleteAnnouncement(announcementToDelete);
			System.out.println(
					"Duyuru başarıyla silindi: ID " + announcementId + " (Kullanıcı ID: " + loggedInUser.getId() + ")");
			return new RedirectView("/admin-dashboard?message=" + UrlEncoderUtil.encodeUrl("Duyuru başarıyla silindi.")
					+ "&success=true");
		} catch (Exception e) {
			System.err.println("Duyuru silme sırasında hata oluştu: " + e.getMessage());
			return new RedirectView("/admin-dashboard?message="
					+ UrlEncoderUtil.encodeUrl("Duyuru silinirken bir hata oluştu. Lütfen tekrar deneyin.")
					+ "&success=false");
		}
	}

	@PostMapping("/admin-dashboard/create-user")
	public RedirectView createUser(@RequestParam String username, @RequestParam String password,
			@RequestParam(defaultValue = "false") boolean isAdmin) {
		UserDto loggedInUser = loggedInUser();

		if (loggedInUser == null) {
			return new RedirectView("/login?message="
					+ UrlEncoderUtil.encodeUrl("Kullanıcı oluşturmak için giriş yapmalısınız.") + "&success=false");
		}

		if (!loggedInUser.isAdmin()) {
			return new RedirectView("/login?message="
					+ UrlEncoderUtil.encodeUrl(
							"Kullanıcı oluşturmak için admin hesabı gereklidir. Lütfen tekrar giriş yapınız.")
					+ "&success=false");
		}

		if (username.length() > 16) {
			System.out.println("Kullanıcı adı 16 karakterden fazla, kayıt başarısız.");
			return new RedirectView("/admin-dashboard?message="
					+ UrlEncoderUtil.encodeUrl("Kullanıcı adı uzunluğu: " + username.length() + ". Kayıt başarısız.")
					+ "&success=false");
		}

		if (password.length() < 8 || password.length() > 16) {
			System.out.println("Şifre uzunluğu: " + password.length() + ". Kayıt başarısız.");
			return new RedirectView("/admin-dashboard?message="
					+ UrlEncoderUtil.encodeUrl("Şifre 8 karakterden kısa, 16 karakterden uzun olamaz.")
					+ "&success=false");
		}

		if (!ALLOWED_CHARS.matcher(username).matches()) {
			System.out.println("Kullanıcı adında geçersiz karakter, kayıt başarısız.");
			return new RedirectView("/admin-dashboard?message="
					+ UrlEncoderUtil.encodeUrl(
							"Kullanıcı adı yalnızca küçük/büyük harf, sayı, alt çizgi(_) ve nokta(.) içerebilir.")
					+ "&success=false");
		}

		if (!ALLOWED_CHARS.matcher(password).matches()) {
			System.out.println("Şifrede geçersiz karakter, kayıt başarısız.");
			return new RedirectView("/admin-dashboard?message="
					+ UrlEncoderUtil
							.encodeUrl("Şifre yalnızca küçük/büyük harf, sayı, alt çizgi(_) ve nokta(.) içerebilir.")
					+ "&success=false");
		}

		if (userService.userExistsByUsername(username)) {
			System.out.println("Kayıt Başarısız: Kullanıcı adı zaten mevcut.");
			return new RedirectView("/admin-dashboard?message="
					+ UrlEncoderUtil.encodeUrl("Bu kullanıcı adı zaten alınmış!") + "&success=false");
		}

		UserRole userRole = isAdmin ? UserRole.ADMIN : UserRole.USER;

		try {
			userService.createUser(username, password, userRole);
			System.out.println("Kayıt Başarılı: " + username + " kaydedildi.");
			return new RedirectView("/admin-dashboard?message="
					+ UrlEncoderUtil.encodeUrl("Kayıt başarıyla oluşturuldu.") + "&success=true");
		} catch (Exception e) {
			System.err.println("Kayıt sırasında hata oluştu: " + e.getMessage());
			return new RedirectView("/admin-dashboard?message="
					+ UrlEncoderUtil.encodeUrl("Kayıt sırasında bir hata oluştu. Lütfen tekrar deneyiniz.")
					+ "&success=false");
		}
	}

	@PostMapping("/admin-dashboard/delete-user")
	public RedirectView deleteUser(@RequestParam String username, @RequestParam String confirmUsername) {
		UserDto loggedInUser = loggedInUser();

		username = username.trim();
		confirmUsername = confirmUsername.trim();

		if (loggedInUser == null) {
			return new RedirectView("/login?message="
					+ UrlEncoderUtil.encodeUrl("Kullanıcı silmek için giriş yapmalısınız.") + "&success=false");
		}

		if (!loggedInUser.isAdmin()) {
			return new RedirectView("/login?message="
					+ UrlEncoderUtil
							.encodeUrl("Kullanıcı silmek için admin hesabı gereklidir. Lütfen tekrar giriş yapınız.")
					+ "&success=false");
		}

		if (!username.equals(confirmUsername)) {
			return new RedirectView("/admin-dashboard?message="
					+ UrlEncoderUtil.encodeUrl("Kullanıcı adları birbiriyle uyuşmuyor.") + "&success=false");
		}

		if (!userService.userExistsByUsername(username)) {
			return new RedirectView(
					"/admin-dashboard?message=" + UrlEncoderUtil.encodeUrl("Kullanıcı bulunamadı.") + "&success=false");
		}

		if (userService.isAdmin(username)) {
			return new RedirectView("/admin-dashboard?message="
					+ UrlEncoderUtil.encodeUrl("Admin hesaplarını silmek için hesaba direkt erişim gerekir.")
					+ "&success=false");
		}

		try {
			userService.deleteUser(userService.getUserId(username));
			return new RedirectView("/admin-dashboard?message=" + UrlEncoderUtil.encodeUrl("Hesap başarıyla silindi.")
					+ "&success=true");
		} catch (Exception e) {
			return new RedirectView("/admin-dashboard?message="
					+ UrlEncoderUtil.encodeUrl("Kullanıcı silme işlemi başarısız oldu.") + "&success=false");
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
