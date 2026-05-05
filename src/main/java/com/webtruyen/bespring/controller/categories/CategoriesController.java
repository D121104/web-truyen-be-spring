package com.webtruyen.bespring.controller.categories;

import com.webtruyen.bespring.dto.categories.CreateCategoryRequest;
import com.webtruyen.bespring.dto.categories.UpdateCategoryRequest;
import com.webtruyen.bespring.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.categories.CategoriesService;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/categories")
public class CategoriesController {

    private final CategoriesService categoriesService;

    @PostMapping
    public ApiResponse<Object> create(@Valid @RequestBody CreateCategoryRequest createCategoryRequest) {
        return ApiResponse.<Object>builder()
                .code(201)
                .message("Tạo thể loại thành công")
                .data(categoriesService.create(createCategoryRequest))
                .build();
    }

    @GetMapping
    public ApiResponse<Object> findAll(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.<Object>builder()
                .message("Lấy danh sách thể loại thành công")
                .data(categoriesService.findAll(queryParams))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<Object> findOne(@PathVariable String id) {
        return ApiResponse.<Object>builder()
                .message("Lấy thông tin thể loại thành công")
                .data(categoriesService.findOne(id))
                .build();
    }

    @PatchMapping
    public ApiResponse<Object> update(@Valid @RequestBody UpdateCategoryRequest updateCategoryRequest) {
        return ApiResponse.<Object>builder()
                .message("Cập nhật thể loại thành công")
                .data(categoriesService.update(updateCategoryRequest))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> remove(@PathVariable String id) {
        return ApiResponse.<Object>builder()
                .message("Xóa thể loại thành công")
                .data(categoriesService.remove(id))
                .build();
    }
}