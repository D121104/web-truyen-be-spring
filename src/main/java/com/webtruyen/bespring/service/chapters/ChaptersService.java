package com.webtruyen.bespring.service.chapters;

import com.webtruyen.bespring.dto.chapters.BuyChapterRequest;
import com.webtruyen.bespring.dto.chapters.CreateChapterRequest;
import com.webtruyen.bespring.dto.chapters.UpdateChapterRequest;
import com.webtruyen.bespring.common.exception.BadRequestException;
import com.webtruyen.bespring.common.exception.NotFoundException;
import com.webtruyen.bespring.common.response.PageMeta;
import com.webtruyen.bespring.common.response.PageResult;
import com.webtruyen.bespring.common.util.QueryHelper;
import com.webtruyen.bespring.shared.model.Book;
import com.webtruyen.bespring.shared.model.Chapter;
import com.webtruyen.bespring.shared.model.ChapterViewHistory;
import com.webtruyen.bespring.shared.model.User;
import com.webtruyen.bespring.repository.BookRepository;
import com.webtruyen.bespring.repository.ChapterRepository;
import com.webtruyen.bespring.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ChaptersService {

    private final ChapterRepository chapterRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;

    public ChaptersService(ChapterRepository chapterRepository,
                           BookRepository bookRepository,
                           UserRepository userRepository,
                           MongoTemplate mongoTemplate) {
        this.chapterRepository = chapterRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public Chapter create(CreateChapterRequest request, String bookId) {
        Chapter chapter = Chapter.builder()
            .chapterNumber(request.getChapterNumber())
            .chapterTitle(request.getChapterTitle())
            .price(request.getPrice())
            .status(request.getStatus())
            .images(request.getImages())
            .users(request.getUsers() == null ? new ArrayList<>() : request.getUsers())
            .views(0)
            .viewsHistory(new ArrayList<>())
            .book(bookId)
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();

        Chapter saved = chapterRepository.save(chapter);

        if (bookId != null && !bookId.isBlank()) {
            Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book not found"));
            if (!book.getChapters().contains(saved.getId())) {
                book.getChapters().add(saved.getId());
                book.setUpdatedAt(Instant.now());
                bookRepository.save(book);
            }
        }

        return saved;
    }

    public PageResult<Chapter> findAll(Map<String, String> queryParams) {
        int current = QueryHelper.current(queryParams, 1);
        int pageSize = QueryHelper.pageSize(queryParams, 10);

        Query query = new Query();
        queryParams.forEach((k, v) -> {
            if (v == null || v.isBlank()) return;
            if ("current".equals(k) || "pageSize".equals(k) || "sort".equals(k)) return;
            query.addCriteria(Criteria.where(k).is(v));
        });

        long total = mongoTemplate.count(query, Chapter.class);
        int pages = (int) Math.ceil(total / (double) pageSize);

        query.with(QueryHelper.parseSort(queryParams, Sort.by(Sort.Direction.DESC, "createdAt")))
            .skip((long) (current - 1) * pageSize)
            .limit(pageSize);

        List<Chapter> result = mongoTemplate.find(query, Chapter.class);
        return new PageResult<>(new PageMeta(current, pageSize, pages, total), result);
    }

    public Chapter findOne(String id) {
        return chapterRepository.findById(id)
            .orElseThrow(() -> new BadRequestException("Chapter not found"));
    }

    public Map<String, Object> update(UpdateChapterRequest request) {
        if (request.getId() == null || request.getId().isBlank()) {
            throw new BadRequestException("ID is required");
        }

        Chapter chapter = findOne(request.getId());

        if (request.getChapterNumber() != null) chapter.setChapterNumber(request.getChapterNumber());
        if (request.getChapterTitle() != null) chapter.setChapterTitle(request.getChapterTitle());
        if (request.getBook() != null) chapter.setBook(request.getBook());
        if (request.getPrice() != null) chapter.setPrice(request.getPrice());
        if (request.getStatus() != null) chapter.setStatus(request.getStatus());
        if (request.getUsers() != null) chapter.setUsers(request.getUsers());
        if (request.getImages() != null) chapter.setImages(request.getImages());

        if (request.getViews() != null) {
            chapter.setViews(request.getViews());

            List<ChapterViewHistory> histories = chapter.getViewsHistory();
            if (histories == null) {
                histories = new ArrayList<>();
                chapter.setViewsHistory(histories);
            }

            String today = DateTimeFormatter.ISO_DATE.format(Instant.now().atZone(ZoneOffset.UTC));
            boolean found = false;
            for (ChapterViewHistory history : histories) {
                if (history.getDate() != null) {
                    String historyDay = DateTimeFormatter.ISO_DATE.format(history.getDate().atZone(ZoneOffset.UTC));
                    if (historyDay.equals(today)) {
                        history.setViews(history.getViews() + 1);
                        found = true;
                        break;
                    }
                }
            }
            if (!found) {
                histories.add(ChapterViewHistory.builder().date(Instant.now()).views(1).build());
            }
        }

        chapter.setUpdatedAt(Instant.now());
        chapterRepository.save(chapter);
        return Map.of("modified", true, "_id", chapter.getId());
    }

    public Map<String, Object> remove(String id, String bookId) {
        Chapter chapter = findOne(id);
        chapterRepository.delete(chapter);

        if (bookId != null && !bookId.isBlank()) {
            bookRepository.findById(bookId).ifPresent(book -> {
                book.getChapters().remove(id);
                book.setUpdatedAt(Instant.now());
                bookRepository.save(book);
            });
        }

        return Map.of("deleted", true, "_id", id);
    }

    public Map<String, Object> buyChapter(BuyChapterRequest request) {
        Chapter chapter = findOne(request.getChapterId());
        User user = userRepository.findById(request.getUserId())
            .orElseThrow(() -> new BadRequestException("User not found"));

        if (chapter.getUsers() != null && chapter.getUsers().contains(request.getUserId())) {
            throw new BadRequestException("You have already bought this chapter");
        }

        int userCoin = user.getCoin() == null ? 0 : user.getCoin();
        int chapterPrice = chapter.getPrice() == null ? 0 : chapter.getPrice();

        if (userCoin < chapterPrice) {
            throw new BadRequestException("Insufficient balance to buy this chapter");
        }

        user.setCoin(userCoin - chapterPrice);
        user.setUpdatedAt(Instant.now());
        userRepository.save(user);

        if (chapter.getUsers() == null) {
            chapter.setUsers(new ArrayList<>());
        }
        if (!chapter.getUsers().contains(request.getUserId())) {
            chapter.getUsers().add(request.getUserId());
        }
        chapter.setUpdatedAt(Instant.now());
        chapterRepository.save(chapter);

        return Map.of("modified", true, "_id", chapter.getId());
    }
}
