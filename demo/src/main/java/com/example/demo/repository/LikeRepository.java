package com.example.demo.repository;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Like;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {
	Like findByUserIdAndPostId(Long userId, Long postId);

	@Modifying
	@Transactional
	long deleteByUserIdAndPostId(Long userId, Long postId);

	@Modifying
	@Transactional
	long deleteByPostId(Long postId);

	long countByPostId(Long postId);

	@Modifying
	@Transactional
	void deleteByUserId(Long userId);

	boolean existsById(Long id);
}
