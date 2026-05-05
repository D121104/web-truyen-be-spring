package com.webtruyen.bespring.controller.translatorgroups;

import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.security.CurrentUser;
import com.webtruyen.bespring.dto.translatorgroups.CreateTranslatorGroupRequest;
import com.webtruyen.bespring.dto.translatorgroups.UpdateTranslatorGroupRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.translatorgroups.TranslatorGroupsService;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/translator.groups")
public class TranslatorGroupsController {

    private final TranslatorGroupsService translatorGroupsService;

    @PostMapping
    public ApiResponse<Object> create(@Valid @RequestBody CreateTranslatorGroupRequest request,
                              @AuthenticationPrincipal CurrentUser currentUser) {
        return ApiResponse.<Object>builder()
                .code(201)
                .message("Tạo nhóm dịch thành công")
                .data(translatorGroupsService.create(request, currentUser))
                .build();
    }

    @GetMapping
    public ApiResponse<Object> findAll(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.<Object>builder()
                .message("Lấy danh sách nhóm dịch thành công")
                .data(translatorGroupsService.findAll(queryParams))
                .build();
    }

    @GetMapping("/groups/by-user")
    public ApiResponse<Object> findByUser(@RequestParam Map<String, String> queryParams,
                                  @AuthenticationPrincipal CurrentUser currentUser) {
        return ApiResponse.<Object>builder()
                .message("Lấy nhóm dịch theo người dùng thành công")
                .data(translatorGroupsService.findByUser(queryParams, currentUser.id()))
                .build();
    }

    @GetMapping("/group/{groupId}")
    public ApiResponse<Object> findByGroupId(@PathVariable String groupId) {
        return ApiResponse.<Object>builder()
                .message("Lấy thông tin nhóm dịch thành công")
                .data(translatorGroupsService.findByGroupId(groupId))
                .build();
    }

    @PatchMapping
    public ApiResponse<Object> update(@RequestBody UpdateTranslatorGroupRequest request) {
        return ApiResponse.<Object>builder()
                .message("Cập nhật nhóm dịch thành công")
                .data(translatorGroupsService.update(request))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> remove(@PathVariable String id) {
        return ApiResponse.<Object>builder()
                .message("Xóa nhóm dịch thành công")
                .data(translatorGroupsService.remove(id))
                .build();
    }
}