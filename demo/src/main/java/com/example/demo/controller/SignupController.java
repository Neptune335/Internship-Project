package com.example.demo.controller;

import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;

import com.example.demo.model.UserRole;
import com.example.demo.service.UserService;
import com.example.demo.util.*;

@Controller
public class SignupController {

	@Autowired
	private UserService userService;

	private static final Pattern ALLOWED_CHARS = Pattern.compile("^[a-zA-Z0-9_.]+$");

	@GetMapping("/signup")
	public String showForm(@RequestParam(required = false) String message,
			@RequestParam(required = false) Boolean success, Model model) {
		if (message != null) {
			model.addAttribute("message", message);
			model.addAttribute("success", success);
		}
		return "signup";
	}

	@PostMapping("/signup")
	public RedirectView process(@RequestParam("USERNAME") String username, @RequestParam("PASSWORD") String password) {

		System.out.println("Kayıt denemesi - Kullanıcı Adı: " + username + ", Şifre: " + password);

		if (username.length() > 16) {
			System.out.println("Kullanıcı adı 16 karakterden fazla, kayıt başarısız.");
			return new RedirectView("/signup?message="
					+ UrlEncoderUtil.encodeUrl("Kullanıcı adı uzunluğu: " + username.length() + ". Kayıt başarısız.")
					+ "&success=false");
		}

		if (password.length() < 8 || password.length() > 16) {
			System.out.println("Şifre uzunluğu: " + password.length() + ". Kayıt başarısız.");
			return new RedirectView("/signup?message="
					+ UrlEncoderUtil.encodeUrl("Şifre 8 karakterden kısa, 16 karakterden uzun olamaz.")
					+ "&success=false");
		}

		if (!ALLOWED_CHARS.matcher(username).matches()) {
			System.out.println("Kullanıcı adında geçersiz karakter, kayıt başarısız.");
			return new RedirectView("/signup?message="
					+ UrlEncoderUtil.encodeUrl(
							"Kullanıcı adı yalnızca küçük/büyük harf, sayı, alt çizgi(_) ve nokta(.) içerebilir.")
					+ "&success=false");
		}

		if (!ALLOWED_CHARS.matcher(password).matches()) {
			System.out.println("Şifrede geçersiz karakter, kayıt başarısız.");
			return new RedirectView("/signup?message="
					+ UrlEncoderUtil
							.encodeUrl("Şifre yalnızca küçük/büyük harf, sayı, alt çizgi(_) ve nokta(.) içerebilir.")
					+ "&success=false");
		}

		if (userService.userExistsByUsername(username)) {
			System.out.println("Kayıt Başarısız: Kullanıcı adı zaten mevcut.");
			return new RedirectView("/signup?message=" + UrlEncoderUtil.encodeUrl("Bu kullanıcı adı zaten alınmış!")
					+ "&success=false");
		}

		try {
			userService.createUser(username, password, UserRole.USER);
			System.out.println("Kayıt Başarılı: " + username + " kaydedildi.");
			return new RedirectView("/login?message="
					+ UrlEncoderUtil.encodeUrl("Kaydınız başarıyla oluşturuldu! Lütfen giriş yapınız.")
					+ "&success=true");
		} catch (Exception e) {
			System.err.println("Kayıt sırasında hata oluştu: " + e.getMessage());
			return new RedirectView("/signup?message="
					+ UrlEncoderUtil.encodeUrl("Kayıt sırasında bir hata oluştu. Lütfen tekrar deneyiniz.")
					+ "&success=false");
		}
	}

}
