package com.example.demo.repository;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.FeedComment;
import com.example.demo.model.Comment;

//import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
	List<Comment> findByPostIdOrderByCreationDateDesc(Long postId);

	List<Comment> findByUserId(Long userId);

	@Modifying
	@Transactional
	void deleteByUserId(Long userId);

	@Modifying
	@Transactional
	void deleteByPostId(Long postId);

	// Long id, String content, LocalDateTime creationDate, String username
	@Query("SELECT new com.example.demo.dto.FeedComment(c.commentId, c.content, c.creationDate, u.username) "
			+ "FROM Comment c JOIN User u ON c.userId = u.id " + "WHERE c.postId = :targetPostId "
			+ "ORDER BY c.creationDate ASC")
	List<FeedComment> findPostCommentsWithUsernamesOrderedByCreationDateAsc(Long targetPostId);

	boolean existsByCommentId(Long commentId);

	Comment getByCommentId(Long commenId);

}
