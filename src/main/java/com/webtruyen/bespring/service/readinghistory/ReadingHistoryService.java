package com.webtruyen.bespring.service.readinghistory;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.webtruyen.bespring.common.exception.NotFoundException;
import com.webtruyen.bespring.shared.model.Book;
import com.webtruyen.bespring.shared.model.Chapter;
import com.webtruyen.bespring.repository.BookRepository;
import com.webtruyen.bespring.repository.ChapterRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ReadingHistoryService {

    private final StringRedisTemplate stringRedisTemplate;
    private final BookRepository bookRepository;
    private final ChapterRepository chapterRepository;
    private final ObjectMapper objectMapper;

    public ReadingHistoryService(StringRedisTemplate stringRedisTemplate,
                                 BookRepository bookRepository,
                                 ChapterRepository chapterRepository,
                                 ObjectMapper objectMapper) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.bookRepository = bookRepository;
        this.chapterRepository = chapterRepository;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> saveReadingHistory(String userId, String bookId, String chapterId, Long time) {
        String key = "reading_history:" + userId;

        Book book = bookRepository.findById(bookId)
            .orElseThrow(() -> new NotFoundException("Book not found"));
        Chapter chapter = chapterRepository.findById(chapterId)
            .orElseThrow(() -> new NotFoundException("Chapter not found"));

        Map<String, Object> value = new LinkedHashMap<>();
        value.put("bookId", bookId);
        value.put("chapterId", chapterId);
        value.put("time", time == null ? System.currentTimeMillis() : time);
        value.put("chapterNumber", chapter.getChapterNumber());
        value.put("bookTitle", book.getBookTitle());
        value.put("bookImg", book.getImgUrl());

        try {
            String payload = objectMapper.writeValueAsString(value);
            stringRedisTemplate.opsForList().leftPush(key, payload);
            stringRedisTemplate.opsForList().trim(key, 0, 99);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return Map.of("success", true);
    }

    public List<Map<String, Object>> getReadingHistory(String userId, int limit) {
        String key = "reading_history:" + userId;
        List<String> items = stringRedisTemplate.opsForList().range(key, 0, -1);
        if (items == null || items.isEmpty()) {
            return List.of();
        }

        Map<String, Map<String, Object>> uniqueBooks = new LinkedHashMap<>();
        for (String item : items) {
            try {
                Map<String, Object> parsed = objectMapper.readValue(item, new TypeReference<>() {
                });
                String bookId = (String) parsed.get("bookId");
                if (!uniqueBooks.containsKey(bookId)) {
                    uniqueBooks.put(bookId, parsed);
                }
                if (uniqueBooks.size() >= limit) {
                    break;
                }
            } catch (Exception ignored) {
            }
        }

        return new ArrayList<>(uniqueBooks.values());
    }

    public Map<String, Object> deleteReadingHistoryByBook(String userId, String bookId) {
        String key = "reading_history:" + userId;
        List<String> items = stringRedisTemplate.opsForList().range(key, 0, -1);
        if (items == null || items.isEmpty()) {
            return Map.of("success", true, "message", "Không tìm thấy lịch sử để xóa.", "removed", 0);
        }

        int removed = 0;
        for (String item : items) {
            try {
                Map<String, Object> parsed = objectMapper.readValue(item, new TypeReference<>() {
                });
                if (Objects.equals(parsed.get("bookId"), bookId)) {
                    Long removedCount = stringRedisTemplate.opsForList().remove(key, 0, item);
                    if (removedCount != null) {
                        removed += removedCount.intValue();
                    }
                }
            } catch (Exception ignored) {
            }
        }

        return Map.of(
            "success", true,
            "message", removed > 0 ? "Đã xóa lịch sử đọc truyện." : "Không tìm thấy lịch sử để xóa.",
            "removed", removed
        );
    }
}
