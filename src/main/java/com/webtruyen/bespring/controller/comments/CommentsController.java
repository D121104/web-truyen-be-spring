package com.webtruyen.bespring.controller.comments;

import com.webtruyen.bespring.dto.comments.CreateCommentRequest;
import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.comments.CommentsService;

import java.util.Map;

@RestController
@RequestMapping("/comments")
public class CommentsController {

    private final CommentsService commentsService;

    public CommentsController(CommentsService commentsService) {
        this.commentsService = commentsService;
    }

    @PostMapping
    public ApiResponse create(@Valid @RequestBody CreateCommentRequest request,
                              @AuthenticationPrincipal CurrentUser currentUser) {
        return ApiResponse.ok(commentsService.create(request, currentUser));
    }

    @GetMapping
    public ApiResponse findAll(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.ok(commentsService.findAll(queryParams));
    }

    @GetMapping("/by-book/{bookId}")
    public ApiResponse findByBook(@PathVariable String bookId,
                                  @RequestParam Map<String, String> queryParams) {
        return ApiResponse.ok(commentsService.findByBook(bookId, queryParams));
    }

    @GetMapping("/parent/{parentId}")
    public ApiResponse findByParent(@PathVariable String parentId,
                                    @RequestParam Map<String, String> queryParams) {
        return ApiResponse.ok(commentsService.findByParent(parentId, queryParams));
    }

    @DeleteMapping("/{id}")
    public ApiResponse remove(@PathVariable String id,
                              @AuthenticationPrincipal CurrentUser currentUser) {
        return ApiResponse.ok(commentsService.remove(id, currentUser));
    }
}