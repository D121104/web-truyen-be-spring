package com.webtruyen.bespring.controller.readinghistory;

import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.dto.readinghistory.SaveReadingHistoryRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.readinghistory.ReadingHistoryService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/reading-history")
public class ReadingHistoryController {

    private final ReadingHistoryService readingHistoryService;

    @PostMapping
    public ApiResponse<Object> create(@Valid @RequestBody SaveReadingHistoryRequest request) {
        return ApiResponse.<Object>builder()
                .code(201)
                .message("Lưu lịch sử đọc thành công")
                .data(readingHistoryService.saveReadingHistory(
                    request.getUserId(),
                    request.getBookId(),
                    request.getChapterId(),
                    request.getTime()
                ))
                .build();
    }

    @GetMapping
    public ApiResponse<Object> findAll(@RequestParam("userId") String userId,
                               @RequestParam(value = "limit", defaultValue = "20") int limit) {
        return ApiResponse.<Object>builder()
                .message("Lấy lịch sử đọc thành công")
                .data(readingHistoryService.getReadingHistory(userId, limit))
                .build();
    }

    @DeleteMapping("/{userId}")
    public ApiResponse<Object> deleteReadingHistory(@PathVariable String userId,
                                            @RequestBody(required = false) java.util.Map<String, String> body) {
        String bookId = body == null ? null : body.get("bookId");
        return ApiResponse.<Object>builder()
                .message("Xóa lịch sử đọc thành công")
                .data(readingHistoryService.deleteReadingHistoryByBook(userId, bookId))
                .build();
    }
}