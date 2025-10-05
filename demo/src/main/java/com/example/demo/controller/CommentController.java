package com.example.demo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.demo.dto.FeedComment;
import com.example.demo.dto.UserDto;
import com.example.demo.model.Comment;
import com.example.demo.service.CommentService;
import com.example.demo.service.PostService;
import com.example.demo.service.UserService;

@Controller
public class CommentController {

	@Autowired
	private final UserService userService;

	@Autowired
	private CommentService commentService;

	@Autowired
	private PostService postService;

	CommentController(UserService userService, CommentService commentService, PostService postService) {
		this.userService = userService;
		this.commentService = commentService;
		this.postService = postService;
	}

	@PostMapping("/api/comments/add")
	@ResponseBody
	@Transactional
	public ResponseEntity<Map<String, Object>> addComment(@RequestParam Long postId, @RequestParam String content) {
		Map<String, Object> response = new HashMap<String, Object>();
		UserDto loggedInUser = loggedInUser();
		content = content.replaceAll("[\\r\\n]{3,}", "\n\n").replaceAll("\s{2,}", "\s").trim();

		if (loggedInUser == null) {
			response.put("success", false);
			response.put("message", "Yorum yapmak için giriş yapmalısınız.");
			return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
		}

		if (content == null || content.trim().isEmpty()) {
			response.put("success", false);
			response.put("message", "Yorum içeriği boş olamaz.");
			return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
		}

		if (!postService.postExists(postId)) {
			response.put("success", false);
			response.put("message", "Gönderi bulunamadı.");
			return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
		}

		try {
			Comment newComment = commentService.createComment(content, loggedInUser.getId(), postId);
			FeedComment newFeedComment = new FeedComment(newComment.getId(), newComment.getContent(),
					newComment.getCreationDate(), loggedInUser.getUsername());

			response.put("success", true);
			response.put("message", "Yorum başarıyla eklendi.");
			response.put("comment", newFeedComment);
			return new ResponseEntity<>(response, HttpStatus.OK);

		} catch (Exception e) {
			System.out.println("Yorum eklenirken bir hata oluştu. " + e.getMessage());
			response.put("success", false);
			response.put("message", "Yorum eklenirken bir hata oluştu lan ananı. " + e.getMessage());
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("/api/comments/post/{postId}")
	@ResponseBody
	public ResponseEntity<List<FeedComment>> getCommentsForPost(@PathVariable Long postId) {

		if (!postService.postExists(postId)) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}

		List<FeedComment> feedComments = commentService.getPostComments(postId);

		return new ResponseEntity<>(feedComments, HttpStatus.OK);
	}

	@DeleteMapping("/api/comments/{commentId}/delete")
	@ResponseBody
	@Transactional
	public ResponseEntity<Map<String, Object>> deleteComment(@PathVariable Long commentId) {
		Map<String, Object> response = new HashMap<>();
		UserDto loggedInUser = loggedInUser();

		if (loggedInUser == null) {
			response.put("success", false);
			response.put("message", "Yorum silmek için giriş yapın.");
			return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
		}

		if (!commentService.commentExists(commentId)) {
			response.put("success", false);
			response.put("message", "Yorum bulunamadı.");
			return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
		}

		Comment comment = commentService.getComment(commentId);

		if (!comment.getUserId().equals(loggedInUser.getId())) {
			response.put("success", false);
			response.put("message", "Bu yorumu silmeye izniniz yok.");
			return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
		}

		try {
			commentService.deleteComment(comment);
			response.put("success", true);
			response.put("message", "Yorum başarıyla silindi.");
			return new ResponseEntity<>(response, HttpStatus.OK);

		} catch (Exception e) {
			System.out.println("Yorum silinirken bir hata oluştu. " + e.getMessage());
			response.put("success", false);
			response.put("message", "Yorum silinirken bir hata oluştu. " + e.getMessage());
			return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);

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
