package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.dto.FeedComment;
import com.example.demo.model.Comment;
import com.example.demo.model.IdType;
import com.example.demo.repository.CommentRepository;
import com.example.demo.util.IdGenerator;

@Service
public class CommentService {

	@Autowired
	private final CommentRepository commentRepository;

	@Autowired
	private final IdGenerator idGenerator;

	CommentService(CommentRepository commentRepository, IdGenerator idGenerator) {
		this.commentRepository = commentRepository;
		this.idGenerator = idGenerator;
	}

	public Comment createComment(String content, long userId, long postId) throws Exception {
		Long newId = idGenerator.generateId(IdType.COMMENT, postId);
		Comment newComment = new Comment(content, userId, postId);
		newComment.setId(newId);
		try {
			commentRepository.save(newComment);
			System.out.println("Yeni yorum başarıyla kaydedildi.");
			return newComment;
		} catch (Exception e) {
			System.err.println("Yorum kaydedilirken bir hata oluştu.");
			throw e;
		}
	}

	public List<FeedComment> getPostComments(long postId) {
		return commentRepository.findPostCommentsWithUsernamesOrderedByCreationDateAsc(postId);
	}

	public Comment getComment(long commentId) {
		return commentRepository.getByCommentId(commentId);
	}

	public boolean commentExists(long commentId) {
		return commentRepository.existsByCommentId(null);
	}

	public void deleteComment(Comment comment) {
		commentRepository.delete(comment);
	}

	public void deleteUserComments(long userId) {
		commentRepository.deleteByUserId(userId);
	}
}
