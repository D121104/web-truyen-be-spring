package com.webtruyen.bespring.controller.chapters;

import com.webtruyen.bespring.dto.chapters.BuyChapterRequest;
import com.webtruyen.bespring.dto.chapters.CreateChapterRequest;
import com.webtruyen.bespring.dto.chapters.UpdateChapterRequest;
import com.webtruyen.bespring.common.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.chapters.ChaptersService;

import java.util.Map;

@RestController
@RequestMapping("/chapters")
public class ChaptersController {

    private final ChaptersService chaptersService;

    public ChaptersController(ChaptersService chaptersService) {
        this.chaptersService = chaptersService;
    }

    @PostMapping
    public ApiResponse create(@Valid @RequestBody CreateChapterRequest request,
                              @RequestParam(value = "bookId", required = false) String bookId) {
        return ApiResponse.ok(chaptersService.create(request, bookId));
    }

    @GetMapping
    public ApiResponse findAll(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.ok(chaptersService.findAll(queryParams));
    }

    @GetMapping("/{id}")
    public ApiResponse findOne(@PathVariable String id) {
        return ApiResponse.ok(chaptersService.findOne(id));
    }

    @PatchMapping
    public ApiResponse update(@RequestBody UpdateChapterRequest request) {
        return ApiResponse.ok(chaptersService.update(request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse remove(@PathVariable String id,
                              @RequestParam(value = "bookId", required = false) String bookId) {
        return ApiResponse.ok(chaptersService.remove(id, bookId));
    }

    @PostMapping("/buy")
    public ApiResponse buyChapter(@Valid @RequestBody BuyChapterRequest request) {
        return ApiResponse.ok(chaptersService.buyChapter(request));
    }
}