package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.FeedPost;
import com.example.demo.model.Post;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
	// List<Post> findByUserId(Long id);
	// List<Post> findByUserIdOrderByCreationDateDesc(Long userId);
	// List<Post> findAllByOrderByCreationDateDesc();
	Post findByPostId(Long postId);
	// List<Post> findByUserId(Long userId);

	@Modifying
	@Transactional
	void removeByUserId(Long userId);

	boolean existsByPostId(Long postId);

	/*
	 * @Query("SELECT new com.example.demo.FeedPost(u.username, p.postId, p.content) "
	 * + "FROM FeedPost p JOIN User u ON p.userId = u.id " +
	 * "ORDER BY p.creationDate DESC") List<FeedPost>
	 * findAllPostsWithUsernamesOrderedByCreationDateDesc();
	 */

	@Query("SELECT new com.example.demo.dto.FeedPost(u.username, p.id, p.content, p.creationDate, "
			+ "CASE WHEN l.id IS NOT NULL THEN TRUE ELSE FALSE END, " + "CAST(COUNT(l2.id) AS int)) "
			+ "FROM Post p JOIN User u ON p.userId = u.id "
			+ "LEFT JOIN Like l ON p.id = l.postId AND l.userId = :currentUserId "
			+ "LEFT JOIN Like l2 ON p.id = l2.postId " + "GROUP BY p.id, p.content, p.creationDate, u.username, l.id "
			+ "ORDER BY p.creationDate DESC")
	List<FeedPost> findAllPostsWithUsernamesAndLikeStatusOrderedByCreationDateDesc(Long currentUserId);

	@Query("SELECT new com.example.demo.dto.FeedPost(u.username, p.id, p.content, p.creationDate, "
			+ "CASE WHEN l.id IS NOT NULL THEN TRUE ELSE FALSE END, " + "CAST(COUNT(l2.id) AS int)) "
			+ "FROM Post p JOIN User u ON p.userId = u.id "
			+ "LEFT JOIN Like l ON p.id = l.postId AND l.userId = :currentUserId "
			+ "LEFT JOIN Like l2 ON p.id = l2.postId " + "WHERE p.userId = :targetUserId "
			+ "GROUP BY p.id, p.content, p.creationDate, u.username, l.id " + "ORDER BY p.creationDate DESC")
	List<FeedPost> findUserPostsWithUsernameAndLikeStatusOrderedByCreationDateDesc(Long targetUserId,
			Long currentUserId);

	@Modifying
	@Transactional
	void deleteByUserId(Long userId);

	/*
	 * @Modifying
	 * 
	 * @Transactional
	 * 
	 * @Query("DELETE FROM Like l WHERE l.userId = :userId") void
	 * deleteLikesByUserId(Long userId);
	 */
}

/*
 * SELECT POSTS.CONTENT, USERS.USERNAME FROM POSTS INNER JOIN USERS ON
 * POSTS.USER_ID = USERS.ID
 */