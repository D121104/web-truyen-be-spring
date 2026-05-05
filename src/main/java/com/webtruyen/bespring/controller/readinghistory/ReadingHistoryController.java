package com.webtruyen.bespring.controller.readinghistory;

import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.dto.readinghistory.SaveReadingHistoryRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.readinghistory.ReadingHistoryService;

@RestController
@RequestMapping("/reading-history")
public class ReadingHistoryController {

    private final ReadingHistoryService readingHistoryService;

    public ReadingHistoryController(ReadingHistoryService readingHistoryService) {
        this.readingHistoryService = readingHistoryService;
    }

    @PostMapping
    public ApiResponse create(@Valid @RequestBody SaveReadingHistoryRequest request) {
        return ApiResponse.ok(readingHistoryService.saveReadingHistory(
            request.getUserId(),
            request.getBookId(),
            request.getChapterId(),
            request.getTime()
        ));
    }

    @GetMapping
    public ApiResponse findAll(@RequestParam("userId") String userId,
                               @RequestParam(value = "limit", defaultValue = "20") int limit) {
        return ApiResponse.ok(readingHistoryService.getReadingHistory(userId, limit));
    }

    @DeleteMapping("/{userId}")
    public ApiResponse deleteReadingHistory(@PathVariable String userId,
                                            @RequestBody(required = false) java.util.Map<String, String> body) {
        String bookId = body == null ? null : body.get("bookId");
        return ApiResponse.ok(readingHistoryService.deleteReadingHistoryByBook(userId, bookId));
    }
}