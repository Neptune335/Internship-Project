package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.model.IdType;
import com.example.demo.model.Like;
import com.example.demo.repository.LikeRepository;
import com.example.demo.util.IdGenerator;

@Service
public class LikeService {

	@Autowired
	private IdGenerator idGenerator;

	@Autowired
	private LikeRepository likeRepository;

	public Like createLike(long userId, long postId) throws Exception {
		Long newId = idGenerator.generateId(IdType.LIKE, postId);
		Like newLike = new Like(userId, postId);
		newLike.setId(newId);
		try {
			likeRepository.save(newLike);
			System.out.println("Yeni beğeni başarıyla kaydedildi.");
			return newLike;
		} catch (Exception e) {
			System.err.println("Beğeni kaydedilirken bir hata oluştu.");
			throw e;
		}
	}

	public Like getLike(long userId, long postId) {
		return likeRepository.findByUserIdAndPostId(userId, postId);
	}

	public boolean likeExists(long likeId) {
		return likeRepository.existsById(likeId);
	}

	public void deleteLike(Like like) {
		likeRepository.delete(like);
	}

	public long getLikeCountForPost(long postId) {
		return likeRepository.countByPostId(postId);
	}

	public void deletePostLikes(long postId) {
		likeRepository.deleteByPostId(postId);
	}

	public void deleteUserLikes(long userId) {
		likeRepository.deleteByUserId(userId);
	}
}
