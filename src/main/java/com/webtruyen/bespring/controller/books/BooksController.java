package com.webtruyen.bespring.controller.books;

import com.webtruyen.bespring.dto.books.CreateBookRequest;
import com.webtruyen.bespring.dto.books.UpdateBookRequest;
import com.webtruyen.bespring.common.exception.AppException;
import com.webtruyen.bespring.common.exception.ErrorCode;
import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.common.response.PageResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.books.BooksService;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/books")
public class BooksController {

    private final BooksService booksService;

    @PostMapping
    public ApiResponse<Map<String, Object>> create(@Valid @RequestBody CreateBookRequest request,
                              @RequestParam("groupId") String groupId) {
        if (groupId == null || groupId.isBlank()) {
            throw new AppException(ErrorCode.GROUP_ID_REQUIRED);
        }
        request.setTranslatorGroup(groupId);
        Map<String, Object> book = booksService.create(request);
        booksService.addBookToGroup(groupId, (String) book.get("_id"));
        return ApiResponse.<Map<String, Object>>builder()
                .code(201)
                .message("Tạo truyện thành công")
                .data(book)
                .build();
    }

    @GetMapping
    public ApiResponse<PageResult<Map<String, Object>>> findAll(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.<PageResult<Map<String, Object>>>builder()
                .message("Lấy danh sách truyện thành công")
                .data(booksService.findAll(queryParams))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> findOne(@PathVariable String id,
                               @RequestParam(value = "limit", required = false, defaultValue = "3") String limit) {
        return ApiResponse.<Map<String, Object>>builder()
                .message("Lấy thông tin truyện thành công")
                .data(booksService.findOne(id, limit))
                .build();
    }

    @PatchMapping
    public ApiResponse<Map<String, Object>> update(@RequestBody UpdateBookRequest request) {
        return ApiResponse.<Map<String, Object>>builder()
                .message("Cập nhật truyện thành công")
                .data(booksService.update(request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Map<String, Object>> remove(@PathVariable String id) {
        return ApiResponse.<Map<String, Object>>builder()
                .message("Xóa truyện thành công")
                .data(booksService.remove(id))
                .build();
    }

    @PostMapping("/many")
    public ApiResponse<PageResult<Map<String, Object>>> getBooksByIdsPost(@RequestBody Map<String, List<String>> body) {
        return ApiResponse.<PageResult<Map<String, Object>>>builder()
                .message("Lấy danh sách truyện theo ID thành công")
                .data(booksService.findManyByIds(body.getOrDefault("ids", List.of())))
                .build();
    }

    @PostMapping("/top")
    public ApiResponse<List<Map<String, Object>>> getTopBooks(@RequestParam(value = "period", defaultValue = "day") String period,
                                   @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return ApiResponse.<List<Map<String, Object>>>builder()
                .message("Lấy truyện nổi bật thành công")
                .data(booksService.getTopBooksByViews(period, limit))
                .build();
    }

    @PostMapping("/like/{id}")
    public ApiResponse<Map<String, Object>> likeBook(@PathVariable("id") String bookId, @RequestBody Map<String, String> body) {
        return ApiResponse.<Map<String, Object>>builder()
                .message("Thích truyện thành công")
                .data(booksService.likeBook(bookId, body.get("userId")))
                .build();
    }

    @PostMapping("/unlike/{id}")
    public ApiResponse<Map<String, Object>> unlikeBook(@PathVariable("id") String bookId, @RequestBody Map<String, String> body) {
        return ApiResponse.<Map<String, Object>>builder()
                .message("Bỏ thích truyện thành công")
                .data(booksService.unlikeBook(bookId, body.get("userId")))
                .build();
    }
}