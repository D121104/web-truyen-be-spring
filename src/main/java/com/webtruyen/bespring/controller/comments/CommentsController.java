package com.webtruyen.bespring.controller.comments;

import com.webtruyen.bespring.dto.comments.CreateCommentRequest;
import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.comments.CommentsService;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/comments")
public class CommentsController {

    private final CommentsService commentsService;

    @PostMapping
    public ApiResponse<Object> create(@Valid @RequestBody CreateCommentRequest request,
                              @AuthenticationPrincipal CurrentUser currentUser) {
        return ApiResponse.<Object>builder()
                .code(201)
                .message("Tạo bình luận thành công")
                .data(commentsService.create(request, currentUser))
                .build();
    }

    @GetMapping
    public ApiResponse<Object> findAll(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.<Object>builder()
                .message("Lấy danh sách bình luận thành công")
                .data(commentsService.findAll(queryParams))
                .build();
    }

    @GetMapping("/by-book/{bookId}")
    public ApiResponse<Object> findByBook(@PathVariable String bookId,
                                  @RequestParam Map<String, String> queryParams) {
        return ApiResponse.<Object>builder()
                .message("Lấy bình luận theo truyện thành công")
                .data(commentsService.findByBook(bookId, queryParams))
                .build();
    }

    @GetMapping("/parent/{parentId}")
    public ApiResponse<Object> findByParent(@PathVariable String parentId,
                                    @RequestParam Map<String, String> queryParams) {
        return ApiResponse.<Object>builder()
                .message("Lấy bình luận con thành công")
                .data(commentsService.findByParent(parentId, queryParams))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> remove(@PathVariable String id,
                              @AuthenticationPrincipal CurrentUser currentUser) {
        return ApiResponse.<Object>builder()
                .message("Xóa bình luận thành công")
                .data(commentsService.remove(id, currentUser))
                .build();
    }
}