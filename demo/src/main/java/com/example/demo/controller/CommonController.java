package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.view.RedirectView;

import com.example.demo.util.UrlEncoderUtil;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class CommonController {

	@PostMapping("/logout")
	public RedirectView logout(HttpSession session, HttpServletResponse response) {
		session.invalidate();

		System.out.println("Kullanıcı çıkış yaptı.");
		return new RedirectView(
				"/login?message=" + UrlEncoderUtil.encodeUrl("Başarıyla çıkış yaptınız.") + "&success=true");
	}

}
