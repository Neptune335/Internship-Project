package com.example.demo.controller;

import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;

import com.example.demo.dto.UserDto;
import com.example.demo.service.UserService;
import com.example.demo.util.*;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class ProfileSettingsController {

	@Autowired
	private UserService userService;

	private static final Pattern ALLOWED_CHARS = Pattern.compile("^[a-zA-Z0-9_.]+$");

	ProfileSettingsController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/profile/settings")
	public String showProfileSettings(Model model, HttpServletResponse response,
			@RequestParam(required = false) String message, @RequestParam(required = false) Boolean success) {

		UserDto loggedInUser = loggedInUser();

		if (loggedInUser == null) {
			return ("redirect:/login?message=" + UrlEncoderUtil.encodeUrl("Profili düzenlemek için lütfen giriş yapın.")
					+ "&success=false");
		}

		model.addAttribute("user", loggedInUser);

		if (message != null) {
			model.addAttribute("message", message);
			model.addAttribute("success", success);
		}

		return "profile_settings";
	}

	@PostMapping("/profile/settings/update-username")
	@Transactional
	public RedirectView updateUsername(@RequestParam(required = true) String newUsername) {
		newUsername = newUsername.trim();

		if (newUsername.length() > 16) {
			System.out.println("Kullanıcı adı 16 karakterden fazla, kayıt başarısız.");
			return new RedirectView("/profile/settings?message="
					+ UrlEncoderUtil.encodeUrl("Kullanıcı adı uzunluğu 16 karakterden fazla olamaz.")
					+ "&success=false");
		}

		if (!ALLOWED_CHARS.matcher(newUsername).matches()) {
			System.out.println("Kullanıcı adında geçersiz karakter, kayıt başarısız.");
			return new RedirectView("/profile/settings?message="
					+ UrlEncoderUtil.encodeUrl(
							"Kullanıcı adı yalnızca küçük/büyük harf, sayı, alt çizgi(_) ve nokta(.) içerebilir.")
					+ "&success=false");
		}

		UserDto loggedInUser = loggedInUser();

		if (loggedInUser == null) {
			return new RedirectView("/login?message="
					+ UrlEncoderUtil.encodeUrl("Kullanıcı adınızı değiştirmek için önce giriş yapmalısınız.")
					+ "&success=false");
		}

		if (loggedInUser.getUsername().trim().equals(newUsername)) {
			return new RedirectView("/profile/settings?message="
					+ UrlEncoderUtil.encodeUrl("Girdiğiniz kullanıcı adı mevcut kullanıcı adınızla aynı.")
					+ "&success=false");
		}

		if (userService.userExistsByUsername(newUsername)) {
			return new RedirectView("/profile/settings?message="
					+ UrlEncoderUtil.encodeUrl("Bu kullanıcı adı zaten alınmış.") + "&success=false");
		}

		try {
			userService.changeUsername(loggedInUser.getUsername(), newUsername);
			// session.setAttribute("loggedInUser", loggedInUser);
			System.out.println("Kullanıcı adı değişikliği başarılı: " + newUsername + "kaydedildi.");
			return new RedirectView("/profile/settings?message="
					+ UrlEncoderUtil.encodeUrl("Kullanıcı adınız başarıyla değiştirildi.") + "&success=true");

		} catch (Exception e) {
			System.err.println("Kullanıcı adı değiştirilirken bir hata oluştu.");
			return new RedirectView("/profile/settings?message="
					+ UrlEncoderUtil.encodeUrl("Kullanıcı adı değiştirilirken bir hata oluştu.") + "&success=false");
		}

	}

	@PostMapping("/profile/settings/edit-biography")
	public RedirectView editBiography(@RequestParam(required = true) String newBiography) {
		UserDto loggedInUser = loggedInUser();
		newBiography = newBiography.replaceAll("[\\r\\n]{3,}", "\n\n").replaceAll("\s{2,}", "\s").trim();

		if (loggedInUser == null) {
			return new RedirectView("/login?message="
					+ UrlEncoderUtil.encodeUrl("Biyografinizi güncellemek için önce giriş yapmalısınız.")
					+ "&success=false");
		}

		if (newBiography.length() > 100) {
			return new RedirectView("/profile/settings?message="
					+ UrlEncoderUtil.encodeUrl("Biyografi 100 karakterden daha uzun olamaz.") + "&success=false");
		}

		try {
			loggedInUser.setBiography(newBiography);
			// session.setAttribute("loggedInUser", loggedInUser);
			return new RedirectView("/profile/settings?message=" + UrlEncoderUtil.encodeUrl("Biyografi güncellendi.")
					+ "&success=true");
		} catch (Exception e) {
			System.err.println("Biyografi kaydedilirken bir sorun oluştu.");
			return new RedirectView("/profile/settings?message="
					+ UrlEncoderUtil.encodeUrl("Biyografi güncellenirken bir sorun oluştu.") + "&success=false");
		}
	}

	@Transactional
	@PostMapping("/profile/settings/change-password")
	public RedirectView changePassword(@RequestParam(required = true) String currentPassword,
			@RequestParam(required = true) String newPassword,
			@RequestParam(required = true) String confirmNewPassword) {
		UserDto loggedInUser = loggedInUser();
		currentPassword = currentPassword.trim();
		newPassword = newPassword.trim();
		confirmNewPassword = confirmNewPassword.trim();

		if (loggedInUser == null) {
			return new RedirectView(
					"/login?message=" + UrlEncoderUtil.encodeUrl("Şifrenizi değiştirmek için önce giriş yapmalısınız.")
							+ "&success=false");
		}

		if (newPassword.length() > 16) {
			System.out.println("Kullanıcı adı 16 karakterden fazla, kayıt başarısız.");
			return new RedirectView("/profile/settings?message="
					+ UrlEncoderUtil.encodeUrl("Şifre uzunluğu 16 karakterden fazla olamaz.") + "&success=false");
		}

		if (!ALLOWED_CHARS.matcher(newPassword).matches()) {
			System.out.println("Kullanıcı adında geçersiz karakter, kayıt başarısız.");
			return new RedirectView("/profile/settings?message="
					+ UrlEncoderUtil
							.encodeUrl("Şifre yalnızca küçük/büyük harf, sayı, alt çizgi(_) ve nokta(.) içerebilir.")
					+ "&success=false");
		}

		if (!userService.passwordMatches(newPassword, loggedInUser.getUsername())) {
			return new RedirectView(
					"/profile/settings?message=" + UrlEncoderUtil.encodeUrl("Şifre yanlış.") + "&success=false");
		}

		if (!newPassword.equals(confirmNewPassword)) {
			return new RedirectView("/profile/settings?message=" + UrlEncoderUtil.encodeUrl("Parolalar eşleşmiyor.")
					+ "&success=false");
		}

		try {
			userService.changePassword(loggedInUser.getUsername(), newPassword);
			return new RedirectView("/login?message="
					+ UrlEncoderUtil.encodeUrl("Şifre başarıyla değiştirildi. Lütfen tekrar giriş yapın.")
					+ "&success=true");

		} catch (Exception e) {
			System.err.println("Şifre değiştirilirken bir hata oluştu");
			return new RedirectView("proflie/settings?message="
					+ UrlEncoderUtil.encodeUrl("Şifre değiştirilirken bir sorun oluştu.") + "&success=false");
		}
	}

	@Transactional
	@PostMapping("/profile/settings/delete-user")
	public RedirectView deleteUser(@RequestParam(required = true) String password) {
		UserDto loggedInUser = loggedInUser();
		if (loggedInUser == null) {
			return new RedirectView("/login?message="
					+ UrlEncoderUtil.encodeUrl("Hesabı silmek için önce giriş yapmalısınız.") + "&success=false");
		}

		if (!userService.passwordMatches(password, loggedInUser.getUsername())) {
			return new RedirectView(
					"/profile/settings?message=" + UrlEncoderUtil.encodeUrl("Şifreniz yanlış!") + "&success=false");

		}

		if (userService.userExistsByUsername(loggedInUser.getUsername())) {
			return new RedirectView("/profile/settings?message="
					+ UrlEncoderUtil.encodeUrl("Kullanıcı veritabanında bulunanadı.") + "&success=false");
		}

		try {
			userService.deleteUser(loggedInUser.getId());
			// session.setAttribute("loggedInUser", null);
			System.out.println("Kullanıcı silme işlemi başarılı.");
			return new RedirectView(
					"/login?message=" + UrlEncoderUtil.encodeUrl("Hesap başarıyla silindi.") + "&success=true");
		} catch (Exception e) {
			System.err.println("Kullanıcı silinirken bir hata oluştu.");
			return new RedirectView("/profile/settings?message="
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
