package com.example.demo.controller;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

	@GetMapping("/login")
	public String showForm(Model model, HttpSession session, @RequestParam(required = false) String message,
			@RequestParam(required = false) Boolean success) {
		if (message != null) {
			model.addAttribute("message", message);
			model.addAttribute("success", success);
		}
		System.out.println(SecurityContextHolder.getContext().getAuthentication().getPrincipal());

		session.setAttribute("user", SecurityContextHolder.getContext().getAuthentication().getPrincipal());
		return "login";
	}

}