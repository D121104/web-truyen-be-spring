package com.webtruyen.bespring.repository;

import com.webtruyen.bespring.shared.model.Comment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends MongoRepository<Comment, String> {
    Optional<Comment> findTopByBookOrderByRightDesc(String bookId);
    List<Comment> findByBook(String bookId);
    List<Comment> findByParentId(String parentId);
    List<Comment> findByBookAndParentIdIsNull(String bookId);
    List<Comment> findByBookAndLeftGreaterThanEqualAndRightLessThanEqual(String bookId, int left, int right);
}
