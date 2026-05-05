package com.webtruyen.bespring.service.comments;

import com.webtruyen.bespring.dto.comments.CreateCommentRequest;
import com.webtruyen.bespring.common.exception.BadRequestException;
import com.webtruyen.bespring.common.response.PageMeta;
import com.webtruyen.bespring.common.response.PageResult;
import com.webtruyen.bespring.common.util.QueryHelper;
import com.webtruyen.bespring.security.CurrentUser;
import com.webtruyen.bespring.shared.model.Comment;
import com.webtruyen.bespring.repository.CommentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class CommentsService {

    private final CommentRepository commentRepository;
    private final MongoTemplate mongoTemplate;

    public CommentsService(CommentRepository commentRepository, MongoTemplate mongoTemplate) {
        this.commentRepository = commentRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public Comment create(CreateCommentRequest request, CurrentUser user) {
        String bookId = request.getBookId();
        String parentId = request.getParentId();

        int rightValue;
        if (parentId == null || parentId.isBlank()) {
            rightValue = commentRepository.findTopByBookOrderByRightDesc(bookId)
                .map(comment -> comment.getRight() + 1)
                .orElse(1);
        } else {
            Comment parent = commentRepository.findById(parentId)
                .orElseThrow(() -> new BadRequestException("Parent comment not found"));

            rightValue = parent.getRight();

            Query rightQuery = new Query(Criteria.where("book").is(bookId).and("right").gte(rightValue));
            mongoTemplate.updateMulti(rightQuery, new Update().inc("right", 2), Comment.class);

            Query leftQuery = new Query(Criteria.where("book").is(bookId).and("left").gt(rightValue));
            mongoTemplate.updateMulti(leftQuery, new Update().inc("left", 2), Comment.class);
        }

        Comment comment = Comment.builder()
            .book(bookId)
            .content(request.getContent())
            .user(user.id())
            .parentId(parentId)
            .left(rightValue)
            .right(rightValue + 1)
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();

        return commentRepository.save(comment);
    }

    public PageResult<Comment> findAll(Map<String, String> queryParams) {
        return pageByQuery(queryParams, null, null, false);
    }

    public PageResult<Comment> findByParent(String parentId, Map<String, String> queryParams) {
        return pageByQuery(queryParams, null, parentId, false);
    }

    public PageResult<Comment> findByBook(String bookId, Map<String, String> queryParams) {
        return pageByQuery(queryParams, bookId, null, true);
    }

    public Comment remove(String id, CurrentUser user) {
        Comment comment = commentRepository.findById(id)
            .orElseThrow(() -> new BadRequestException("Comment not found"));

        if (!comment.getUser().equals(user.id())) {
            throw new BadRequestException("You are not allowed to delete this comment");
        }

        int leftValue = comment.getLeft();
        int rightValue = comment.getRight();
        int width = rightValue - leftValue + 1;

        Query deleteSubtree = new Query(
            Criteria.where("book").is(comment.getBook())
                .and("left").gte(leftValue)
                .and("right").lte(rightValue)
        );
        mongoTemplate.remove(deleteSubtree, Comment.class);

        Query shiftLeft = new Query(
            Criteria.where("book").is(comment.getBook()).and("left").gt(rightValue)
        );
        mongoTemplate.updateMulti(shiftLeft, new Update().inc("left", -width), Comment.class);

        Query shiftRight = new Query(
            Criteria.where("book").is(comment.getBook()).and("right").gt(rightValue)
        );
        mongoTemplate.updateMulti(shiftRight, new Update().inc("right", -width), Comment.class);

        return comment;
    }

    private PageResult<Comment> pageByQuery(Map<String, String> queryParams,
                                            String bookId,
                                            String parentId,
                                            boolean rootOnly) {
        int current = QueryHelper.current(queryParams, 1);
        int pageSize = QueryHelper.pageSize(queryParams, 10);

        Query query = new Query();
        if (bookId != null) {
            query.addCriteria(Criteria.where("book").is(bookId));
        }

        if (parentId != null) {
            query.addCriteria(Criteria.where("parentId").is(parentId));
        }

        if (rootOnly) {
            query.addCriteria(new Criteria().orOperator(
                Criteria.where("parentId").is(null),
                Criteria.where("parentId").exists(false)
            ));
        }

        queryParams.forEach((k, v) -> {
            if (v == null || v.isBlank()) return;
            if (Set.of("current", "pageSize", "sort").contains(k)) return;
            if ("bookId".equals(k) || "parentId".equals(k)) return;
            query.addCriteria(Criteria.where(k).is(v));
        });

        long total = mongoTemplate.count(query, Comment.class);
        int pages = (int) Math.ceil(total / (double) pageSize);

        Sort sort = QueryHelper.parseSort(queryParams, Sort.by(Sort.Direction.DESC, "createdAt"));
        query.with(sort)
            .skip((long) (current - 1) * pageSize)
            .limit(pageSize);

        List<Comment> result = mongoTemplate.find(query, Comment.class);
        return new PageResult<>(new PageMeta(current, pageSize, pages, total), result);
    }
}
