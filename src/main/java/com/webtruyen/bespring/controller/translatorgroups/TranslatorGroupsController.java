package com.webtruyen.bespring.controller.translatorgroups;

import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.security.CurrentUser;
import com.webtruyen.bespring.dto.translatorgroups.CreateTranslatorGroupRequest;
import com.webtruyen.bespring.dto.translatorgroups.UpdateTranslatorGroupRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.translatorgroups.TranslatorGroupsService;

import java.util.Map;

@RestController
@RequestMapping("/translator.groups")
public class TranslatorGroupsController {

    private final TranslatorGroupsService translatorGroupsService;

    public TranslatorGroupsController(TranslatorGroupsService translatorGroupsService) {
        this.translatorGroupsService = translatorGroupsService;
    }

    @PostMapping
    public ApiResponse create(@Valid @RequestBody CreateTranslatorGroupRequest request,
                              @AuthenticationPrincipal CurrentUser currentUser) {
        return ApiResponse.ok(translatorGroupsService.create(request, currentUser));
    }

    @GetMapping
    public ApiResponse findAll(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.ok(translatorGroupsService.findAll(queryParams));
    }

    @GetMapping("/groups/by-user")
    public ApiResponse findByUser(@RequestParam Map<String, String> queryParams,
                                  @AuthenticationPrincipal CurrentUser currentUser) {
        return ApiResponse.ok(translatorGroupsService.findByUser(queryParams, currentUser.id()));
    }

    @GetMapping("/group/{groupId}")
    public ApiResponse findByGroupId(@PathVariable String groupId) {
        return ApiResponse.ok(translatorGroupsService.findByGroupId(groupId));
    }

    @PatchMapping
    public ApiResponse update(@RequestBody UpdateTranslatorGroupRequest request) {
        return ApiResponse.ok(translatorGroupsService.update(request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse remove(@PathVariable String id) {
        return ApiResponse.ok(translatorGroupsService.remove(id));
    }
}