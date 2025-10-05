package com.example.demo.controller;

import java.util.List;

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

import com.example.demo.dto.FeedPost;
import com.example.demo.dto.UserDto;
import com.example.demo.service.PostService;
import com.example.demo.service.UserService;
import com.example.demo.util.UrlEncoderUtil;

import jakarta.servlet.http.HttpServletResponse;
// import jakarta.servlet.http.HttpSession;


@Controller
public class ProfileController {

    


	@Autowired
    private PostService postService;
    
    @Autowired
    private UserService userService;
    
    ProfileController(PostService postService, UserService userService) {
    	this.postService = postService;
        this.userService = userService;

    }
    
    @GetMapping("/profile")
    public String showProfile(Authentication authentication, Model model, HttpServletResponse response,
                                @RequestParam(value = "MESSAGE", required = false) String message,
                                @RequestParam(value = "SUCCESS", required = false) Boolean success) {
    	
    	
       UserDto loggedInUser = loggedInUser();
    	
        if (loggedInUser == null) {
            return "redirect:/login?message=" + UrlEncoderUtil.encodeUrl("Lütfen giriş yapın.") + "&success=false";
        }

        model.addAttribute("user", loggedInUser);
        
        List<FeedPost> userPosts = postService.getUserPosts(loggedInUser.getId(), loggedInUser.getId());
        model.addAttribute("posts", userPosts);

        if (message != null) {
            model.addAttribute("param.message", message);
            model.addAttribute("param.success", success);
        }

        
       // System.out.println("admin mi lan bu: " + (loggedInUser.isAdmin() ? "he" : "yok"));
        return "profile"; 
    }

   @PostMapping("/profile/create-post")
    public String createPost(@RequestParam String content, Authentication authentication) {
        UserDto loggedInUser = loggedInUser();

    	 if (loggedInUser == null) {
             return "redirect:/login?message=" + UrlEncoderUtil.encodeUrl("Lütfen giriş yapın.") + "&success=false";
         }
         
        if (content == null || content.trim().isEmpty()) {
            return "redirect:/profile?message=" + UrlEncoderUtil.encodeUrl("Gönderi içeriği boş olamaz!") + "&success=false";
        }

        content = content.replaceAll("[\\r\\n]{3,}", "\n\n").replaceAll("\s{2,}", "\s").trim();  

        try {
            postService.createPost(content, loggedInUser.getId());
            System.out.println("Yeni gönderi kaydedildi: " + content + " (Kullanıcı ID: " + loggedInUser.getId() + ")");
            return "redirect:/profile?message=" + UrlEncoderUtil.encodeUrl("Gönderiniz başarıyla oluşturuldu!") + "&success=true";
        } catch (Exception e) {
            System.err.println("Gönderi kaydı sırasında hata oluştu: " + e.getMessage());
            return "redirect:/profile?message=" + UrlEncoderUtil.encodeUrl("Gönderi oluşturulurken bir hata oluştu. Lütfen tekrar deneyiniz.") + "&success=false";
        }
    }
    
    
    @Transactional
    @PostMapping("/profile/delete-post")
    public String delete(@RequestParam Long postId) {
    	UserDto loggedInUser = loggedInUser();
    	
    	if (loggedInUser == null) {
    		return "redirect:/login?message=" + UrlEncoderUtil.encodeUrl("Lütfen önce giriş yapınız." + "&success=false");
    	}
    	
    	if(!postService.postExists(postId)) {
    		return "redirect:/profile?message=" + UrlEncoderUtil.encodeUrl("Gönderi bulunamadı veya zaten silinmiş.") + "&success=false";
    	}
    	
    
    	try {
    		postService.deletePost(postId);
    		System.out.println("Gönderi başarıyla silindi: ID " + postId + " (Kullanıcı ID: " + loggedInUser.getId() + ")");
    		 return "redirect:/profile?message=" + UrlEncoderUtil.encodeUrl("Gönderi başarıyla silindi.") + "&success=true";
    	} catch (Exception e) {
    		 System.err.println("Gönderi silme sırasında hata oluştu: " + e.getMessage());
             return "redirect:/profile?message=" + UrlEncoderUtil.encodeUrl("Gönderi silinirken bir hata oluştu. Lütfen tekrar deneyin.") + "&success=false";	
    	}
    	
    }
    
    
    @ModelAttribute("loggedInUser") 
    public UserDto loggedInUser() { 
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); 
        
        // 1. Temel Spring Security Kontrolü
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            System.out.println("Kullanıcı girişi bulunamadı veya anonim."); 
            return null; 
        } 
         
        String username = authentication.getName(); 
        
        // 2. YALNIZCA KULLANICI ID'Sİ ALMA İŞLEMİNİ DENEYİN
        try {
            // userExistsByUsername kontrolünü tamamen kaldırın, zaten giriş yaptı!
            long userId = userService.getUserId(username); 
            
            boolean isAdmin = authentication.getAuthorities().stream()
                                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")); 
             
            UserDto loggedInUser = new UserDto(userId, username, isAdmin); 
            return loggedInUser; 
            
        } catch (Exception e) {
            // Eğer ID alma işlemi başarısız olursa (örneğin DB hatası)
            System.err.println("Giriş yapılan kullanıcı için UserID alınamadı: " + e.getMessage());
            e.printStackTrace(); // Hatanın kök nedenini görmek için
            return null; 
        }
    }

} 
