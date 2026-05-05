package com.webtruyen.bespring.controller.books;

import com.webtruyen.bespring.dto.books.CreateBookRequest;
import com.webtruyen.bespring.dto.books.UpdateBookRequest;
import com.webtruyen.bespring.common.exception.BadRequestException;
import com.webtruyen.bespring.common.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.books.BooksService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/books")
public class BooksController {

    private final BooksService booksService;

    public BooksController(BooksService booksService) {
        this.booksService = booksService;
    }

    @PostMapping
    public ApiResponse create(@Valid @RequestBody CreateBookRequest request,
                              @RequestParam("groupId") String groupId) {
        if (groupId == null || groupId.isBlank()) {
            throw new BadRequestException("groupId is required");
        }
        request.setTranslatorGroup(groupId);
        Map<String, Object> book = booksService.create(request);
        booksService.addBookToGroup(groupId, (String) book.get("_id"));
        return ApiResponse.ok(book);
    }

    @GetMapping
    public ApiResponse findAll(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.ok(booksService.findAll(queryParams));
    }

    @GetMapping("/{id}")
    public ApiResponse findOne(@PathVariable String id,
                               @RequestParam(value = "limit", required = false, defaultValue = "3") String limit) {
        return ApiResponse.ok(booksService.findOne(id, limit));
    }

    @PatchMapping
    public ApiResponse update(@RequestBody UpdateBookRequest request) {
        return ApiResponse.ok(booksService.update(request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse remove(@PathVariable String id) {
        return ApiResponse.ok(booksService.remove(id));
    }

    @PostMapping("/many")
    public ApiResponse getBooksByIdsPost(@RequestBody Map<String, List<String>> body) {
        return ApiResponse.ok(booksService.findManyByIds(body.getOrDefault("ids", List.of())));
    }

    @PostMapping("/top")
    public ApiResponse getTopBooks(@RequestParam(value = "period", defaultValue = "day") String period,
                                   @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return ApiResponse.ok(booksService.getTopBooksByViews(period, limit));
    }

    @PostMapping("/like/{id}")
    public ApiResponse likeBook(@PathVariable("id") String bookId, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(booksService.likeBook(bookId, body.get("userId")));
    }

    @PostMapping("/unlike/{id}")
    public ApiResponse unlikeBook(@PathVariable("id") String bookId, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(booksService.unlikeBook(bookId, body.get("userId")));
    }
}