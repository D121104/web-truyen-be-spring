package com.webtruyen.bespring.controller.chapters;

import com.webtruyen.bespring.dto.chapters.BuyChapterRequest;
import com.webtruyen.bespring.dto.chapters.CreateChapterRequest;
import com.webtruyen.bespring.dto.chapters.UpdateChapterRequest;
import com.webtruyen.bespring.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.chapters.ChaptersService;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/chapters")
public class ChaptersController {

    private final ChaptersService chaptersService;

    @PostMapping
    public ApiResponse<Object> create(@Valid @RequestBody CreateChapterRequest request,
                              @RequestParam(value = "bookId", required = false) String bookId) {
        return ApiResponse.<Object>builder()
                .code(201)
                .message("Tạo chương thành công")
                .data(chaptersService.create(request, bookId))
                .build();
    }

    @GetMapping
    public ApiResponse<Object> findAll(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.<Object>builder()
                .message("Lấy danh sách chương thành công")
                .data(chaptersService.findAll(queryParams))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<Object> findOne(@PathVariable String id) {
        return ApiResponse.<Object>builder()
                .message("Lấy thông tin chương thành công")
                .data(chaptersService.findOne(id))
                .build();
    }

    @PatchMapping
    public ApiResponse<Object> update(@RequestBody UpdateChapterRequest request) {
        return ApiResponse.<Object>builder()
                .message("Cập nhật chương thành công")
                .data(chaptersService.update(request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> remove(@PathVariable String id,
                              @RequestParam(value = "bookId", required = false) String bookId) {
        return ApiResponse.<Object>builder()
                .message("Xóa chương thành công")
                .data(chaptersService.remove(id, bookId))
                .build();
    }

    @PostMapping("/buy")
    public ApiResponse<Object> buyChapter(@Valid @RequestBody BuyChapterRequest request) {
        return ApiResponse.<Object>builder()
                .message("Mua chương thành công")
                .data(chaptersService.buyChapter(request))
                .build();
    }
}