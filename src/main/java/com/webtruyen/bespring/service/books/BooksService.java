package com.webtruyen.bespring.service.books;

import com.webtruyen.bespring.dto.books.CreateBookRequest;
import com.webtruyen.bespring.dto.books.UpdateBookRequest;
import com.webtruyen.bespring.common.exception.BadRequestException;
import com.webtruyen.bespring.common.exception.NotFoundException;
import com.webtruyen.bespring.common.response.PageMeta;
import com.webtruyen.bespring.common.response.PageResult;
import com.webtruyen.bespring.common.util.QueryHelper;
import com.webtruyen.bespring.shared.model.*;
import com.webtruyen.bespring.repository.*;
import com.webtruyen.bespring.service.translatorgroups.TranslatorGroupsService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BooksService {

    private final BookRepository bookRepository;
    private final ChapterRepository chapterRepository;
    private final CategoryRepository categoryRepository;
    private final TranslatorGroupRepository translatorGroupRepository;
    private final UserRepository userRepository;
    private final TranslatorGroupsService translatorGroupsService;

    public BooksService(BookRepository bookRepository,
                        ChapterRepository chapterRepository,
                        CategoryRepository categoryRepository,
                        TranslatorGroupRepository translatorGroupRepository,
                        UserRepository userRepository,
                        TranslatorGroupsService translatorGroupsService) {
        this.bookRepository = bookRepository;
        this.chapterRepository = chapterRepository;
        this.categoryRepository = categoryRepository;
        this.translatorGroupRepository = translatorGroupRepository;
        this.userRepository = userRepository;
        this.translatorGroupsService = translatorGroupsService;
    }

    public Map<String, Object> create(CreateBookRequest request) {
        Book book = Book.builder()
            .bookTitle(request.getBookTitle())
            .description(request.getDescription())
            .imgUrl(request.getImgUrl())
            .author(request.getAuthor())
            .status(request.getStatus())
            .categories(request.getCategories() == null ? new ArrayList<>() : request.getCategories())
            .translatorGroup(request.getTranslatorGroup())
            .chapters(new ArrayList<>())
            .users(new ArrayList<>())
            .likes(new ArrayList<>())
            .view(0)
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();

        Book saved = bookRepository.save(book);
        return Map.of("_id", saved.getId());
    }

    public void addBookToGroup(String groupId, String bookId) {
        translatorGroupsService.addBookToGroup(groupId, bookId);
    }

    public PageResult<Map<String, Object>> findAll(Map<String, String> queryParams) {
        int current = QueryHelper.current(queryParams, 1);
        int pageSize = QueryHelper.pageSize(queryParams, 10);
        int chapterLimit = "all".equalsIgnoreCase(queryParams.get("limit")) ? Integer.MAX_VALUE : QueryHelper.limit(queryParams, 3);
        String categoryId = queryParams.get("categoryId");
        String status = queryParams.get("status");
        String period = queryParams.getOrDefault("period", "all");

        Sort sort = QueryHelper.parseSort(queryParams, Sort.by(Sort.Direction.DESC, "createdAt"));
        List<Book> books = bookRepository.findAll(sort);

        books = books.stream()
            .filter(book -> categoryId == null || categoryId.isBlank() || (book.getCategories() != null && book.getCategories().contains(categoryId)))
            .filter(book -> status == null || status.isBlank() || status.equals(book.getStatus()))
            .toList();

        List<Map<String, Object>> enriched = books.stream()
            .map(book -> enrichBook(book, chapterLimit))
            .collect(Collectors.toCollection(ArrayList::new));

        if (!"all".equalsIgnoreCase(period)) {
            for (Map<String, Object> item : enriched) {
                @SuppressWarnings("unchecked")
                List<Chapter> chapters = (List<Chapter>) item.get("chapters");
                item.put("totalViews", computeViewsForPeriod(chapters, period));
            }
            enriched.sort((a, b) -> Integer.compare((int) b.getOrDefault("totalViews", 0), (int) a.getOrDefault("totalViews", 0)));
        }

        int total = enriched.size();
        int pages = (int) Math.ceil(total / (double) pageSize);
        int fromIndex = Math.max(0, (current - 1) * pageSize);
        int toIndex = Math.min(total, fromIndex + pageSize);
        List<Map<String, Object>> pageItems = fromIndex >= toIndex ? List.of() : enriched.subList(fromIndex, toIndex);

        return new PageResult<>(new PageMeta(current, pageSize, pages, total), pageItems);
    }

    public Map<String, Object> findOne(String id, String limit) {
        Book book = bookRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Book not found"));

        int chapterLimit = "all".equalsIgnoreCase(limit) ? Integer.MAX_VALUE : QueryHelper.parseInt(limit, 3);
        return enrichBook(book, chapterLimit);
    }

    public PageResult<Map<String, Object>> findManyByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return new PageResult<>(new PageMeta(1, 10, 0, 0), List.of());
        }

        List<Book> books = bookRepository.findAllById(ids);
        List<Map<String, Object>> result = books.stream()
            .map(book -> {
                Map<String, Object> enriched = enrichBook(book, Integer.MAX_VALUE);
                @SuppressWarnings("unchecked")
                List<Chapter> chapters = (List<Chapter>) enriched.get("chapters");

                int totalViews = computeViewsForPeriod(chapters, "all");
                int thisPeriodViews = computePeriodViews(chapters, Instant.now().minus(30, ChronoUnit.DAYS), Instant.now());
                int lastPeriodViews = computePeriodViews(chapters, Instant.now().minus(60, ChronoUnit.DAYS), Instant.now().minus(30, ChronoUnit.DAYS));

                enriched.put("totalViews", totalViews);
                enriched.put("viewsDiff", thisPeriodViews - lastPeriodViews);
                enriched.put("thisPeriodViews", thisPeriodViews);
                enriched.put("lastPeriodViews", lastPeriodViews);
                return enriched;
            })
            .toList();

        return new PageResult<>(new PageMeta(1, result.size(), 1, result.size()), result);
    }

    public Map<String, Object> update(UpdateBookRequest request) {
        Book book = bookRepository.findById(request.getId())
            .orElseThrow(() -> new NotFoundException("Book not found"));

        if (request.getBookTitle() != null) book.setBookTitle(request.getBookTitle());
        if (request.getDescription() != null) book.setDescription(request.getDescription());
        if (request.getImgUrl() != null) book.setImgUrl(request.getImgUrl());
        if (request.getView() != null) book.setView(request.getView());
        if (request.getAuthor() != null) book.setAuthor(request.getAuthor());
        if (request.getStatus() != null) book.setStatus(request.getStatus());
        if (request.getCategories() != null) book.setCategories(request.getCategories());
        if (request.getChapters() != null) book.setChapters(request.getChapters());
        if (request.getUsers() != null) book.setUsers(request.getUsers());
        if (request.getTranslatorGroup() != null) book.setTranslatorGroup(request.getTranslatorGroup());

        book.setUpdatedAt(Instant.now());
        bookRepository.save(book);

        return Map.of("modified", true, "_id", book.getId());
    }

    public Map<String, Object> remove(String id) {
        Book book = bookRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Book not found"));
        bookRepository.delete(book);
        return Map.of("deleted", true, "_id", id);
    }

    public List<Map<String, Object>> getTopBooksByViews(String period, int limit) {
        List<Map<String, Object>> allBooks = bookRepository.findAll().stream()
            .map(book -> {
                Map<String, Object> enriched = enrichBook(book, Integer.MAX_VALUE);
                @SuppressWarnings("unchecked")
                List<Chapter> chapters = (List<Chapter>) enriched.get("chapters");
                enriched.put("totalViews", computeViewsForPeriod(chapters, period));
                return enriched;
            })
            .sorted((a, b) -> Integer.compare((int) b.getOrDefault("totalViews", 0), (int) a.getOrDefault("totalViews", 0)))
            .toList();

        return allBooks.stream().limit(limit).toList();
    }

    public Map<String, Object> likeBook(String bookId, String userId) {
        Book book = bookRepository.findById(bookId)
            .orElseThrow(() -> new NotFoundException("Book not found"));
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found"));

        if (!book.getLikes().contains(userId)) {
            book.getLikes().add(userId);
            book.setUpdatedAt(Instant.now());
            bookRepository.save(book);
        }

        if (!user.getLikeBooks().contains(bookId)) {
            user.getLikeBooks().add(bookId);
            user.setUpdatedAt(Instant.now());
            userRepository.save(user);
        }

        return Map.of("code", 200, "message", "Liked", "data", enrichBook(book, 3));
    }

    public Map<String, Object> unlikeBook(String bookId, String userId) {
        Book book = bookRepository.findById(bookId)
            .orElseThrow(() -> new NotFoundException("Book not found"));
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("User not found"));

        book.getLikes().remove(userId);
        user.getLikeBooks().remove(bookId);

        book.setUpdatedAt(Instant.now());
        user.setUpdatedAt(Instant.now());

        bookRepository.save(book);
        userRepository.save(user);

        return Map.of("code", 200, "message", "Unliked", "data", enrichBook(book, 3));
    }

    private Map<String, Object> enrichBook(Book book, int chapterLimit) {
        List<Chapter> chapters = fetchChapters(book.getChapters(), chapterLimit);
        List<Category> categories = fetchCategories(book.getCategories());
        TranslatorGroup translatorGroup = fetchTranslatorGroup(book.getTranslatorGroup());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("_id", book.getId());
        result.put("bookTitle", book.getBookTitle());
        result.put("description", book.getDescription());
        result.put("imgUrl", book.getImgUrl());
        result.put("view", book.getView());
        result.put("author", book.getAuthor());
        result.put("status", book.getStatus());
        result.put("categories", categories);
        result.put("chapters", chapters);
        result.put("users", book.getUsers());
        result.put("translatorGroup", translatorGroup);
        result.put("likes", book.getLikes());
        result.put("createdAt", book.getCreatedAt());
        result.put("updatedAt", book.getUpdatedAt());
        return result;
    }

    private List<Chapter> fetchChapters(List<String> chapterIds, int chapterLimit) {
        if (chapterIds == null || chapterIds.isEmpty()) {
            return List.of();
        }

        List<Chapter> chapters = chapterRepository.findAllById(chapterIds);
        chapters.sort(Comparator.comparing(Chapter::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));

        if (chapterLimit == Integer.MAX_VALUE) {
            return chapters;
        }

        return chapters.stream().limit(chapterLimit).toList();
    }

    private List<Category> fetchCategories(List<String> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return List.of();
        }
        return categoryRepository.findAllById(categoryIds);
    }

    private TranslatorGroup fetchTranslatorGroup(String groupId) {
        if (groupId == null || groupId.isBlank()) {
            return null;
        }
        return translatorGroupRepository.findById(groupId).orElse(null);
    }

    private int computeViewsForPeriod(List<Chapter> chapters, String period) {
        if (chapters == null) {
            return 0;
        }

        Instant start = null;
        if ("day".equalsIgnoreCase(period)) {
            start = Instant.now().minus(1, ChronoUnit.DAYS);
        } else if ("week".equalsIgnoreCase(period)) {
            start = Instant.now().minus(7, ChronoUnit.DAYS);
        } else if ("month".equalsIgnoreCase(period)) {
            start = Instant.now().minus(30, ChronoUnit.DAYS);
        }

        int total = 0;
        for (Chapter chapter : chapters) {
            List<ChapterViewHistory> histories = chapter.getViewsHistory();
            if (histories != null && !histories.isEmpty()) {
                for (ChapterViewHistory history : histories) {
                    if (start == null || (history.getDate() != null && history.getDate().isAfter(start))) {
                        total += history.getViews();
                    }
                }
            } else if (chapter.getViews() != null) {
                total += chapter.getViews();
            }
        }
        return total;
    }

    private int computePeriodViews(List<Chapter> chapters, Instant start, Instant end) {
        int total = 0;
        for (Chapter chapter : chapters) {
            if (chapter.getViewsHistory() == null) continue;
            for (ChapterViewHistory history : chapter.getViewsHistory()) {
                if (history.getDate() != null && !history.getDate().isBefore(start) && history.getDate().isBefore(end)) {
                    total += history.getViews();
                }
            }
        }
        return total;
    }
}
