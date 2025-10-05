package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.dto.FeedPost;
import com.example.demo.model.IdType;
import com.example.demo.model.Post;
import com.example.demo.repository.CommentRepository;
import com.example.demo.repository.PostRepository;
import com.example.demo.util.IdGenerator;

@Service
public class PostService {

	@Autowired
	private PostRepository postRepository;

	@Autowired
	private LikeService likeService;

	@Autowired
	private CommentRepository commentRepository;

	@Autowired
	private IdGenerator idGenerator;

	public Post createPost(String content, long userId) throws Exception {
		Long newId = idGenerator.generateId(IdType.POST, userId);
		Post newPost = new Post(content, userId);
		newPost.setId(newId);

		try {
			postRepository.save(newPost);
			System.out.println("Yeni gönderi başarıyla kaydedildi.");
			return newPost;
		} catch (Exception e) {
			System.err.println("Gönderi kaydedilirken bir hata oluştu.");
			throw e;
		}
	}

	public List<FeedPost> getUserPosts(long viewedUserId, long currentUserId) {
		return postRepository.findUserPostsWithUsernameAndLikeStatusOrderedByCreationDateDesc(viewedUserId,
				currentUserId);
	}

	public List<FeedPost> getAllPosts(long currentUserId) {
		return postRepository.findAllPostsWithUsernamesAndLikeStatusOrderedByCreationDateDesc(currentUserId);
	}

	public void deletePost(long postId) {
		postRepository.delete(postRepository.findByPostId(postId));
		commentRepository.deleteByPostId(postId);
		likeService.deletePostLikes(postId);
	}

	public boolean postExists(long postId) {
		return postRepository.existsByPostId(postId);
	}

	public void deleteUserPosts(long userId) {
		postRepository.deleteByUserId(userId);
	}
}
