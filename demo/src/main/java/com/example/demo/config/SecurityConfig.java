package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.example.demo.service.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	private final CustomUserDetailsService customUserDetailsService;

	SecurityConfig(CustomUserDetailsService customUserDetailsService) {
		this.customUserDetailsService = customUserDetailsService;
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
		try {
			AuthenticationManagerBuilder authenticationManagerBuilder = http
					.getSharedObject(AuthenticationManagerBuilder.class);
			authenticationManagerBuilder.userDetailsService(customUserDetailsService)
					.passwordEncoder(passwordEncoder());
			return authenticationManagerBuilder.build();
		} catch (Exception e) {
			throw e;
		}
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		try {
			http.csrf(csrf -> csrf.ignoringRequestMatchers("/h2/**")).authorizeHttpRequests(auth -> auth
					// bunlar en özelden en genele doğru sıralı olmalı. karıştırma!!
					.requestMatchers("/**", "/api/**", "/api/comments/**", "/api/likes/**", "/h2/**", "/login",
							"/signup", "/css/**", "/js/**", "/images/**", "/favicon.ico")
					.permitAll().requestMatchers("/admin-dashboard").hasRole("ADMIN")
					.requestMatchers("/announcements", "/feed", "/profile", "/profile/**", "/profile/settings")
					.hasAnyRole("USER", "ADMIN").anyRequest().authenticated())
					.formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login")
							.defaultSuccessUrl("/profile", true).failureUrl("/login?error=true").permitAll())
					.logout(logout -> logout.logoutSuccessUrl("/login?logout=true").permitAll());

			http.headers(headers -> headers.frameOptions(frameOptions -> frameOptions.disable()));

			return http.build();
		} catch (Exception e) {
			throw e;
		}
	}

}