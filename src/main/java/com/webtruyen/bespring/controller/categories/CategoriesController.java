package com.webtruyen.bespring.controller.categories;

import com.webtruyen.bespring.dto.categories.CreateCategoryRequest;
import com.webtruyen.bespring.dto.categories.UpdateCategoryRequest;
import com.webtruyen.bespring.common.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.categories.CategoriesService;

import java.util.Map;

@RestController
@RequestMapping("/categories")
public class CategoriesController {

    private final CategoriesService categoriesService;

    public CategoriesController(CategoriesService categoriesService) {
        this.categoriesService = categoriesService;
    }

    @PostMapping
    public ApiResponse create(@Valid @RequestBody CreateCategoryRequest createCategoryRequest) {
        return ApiResponse.ok(categoriesService.create(createCategoryRequest));
    }

    @GetMapping
    public ApiResponse findAll(@RequestParam Map<String, String> queryParams) {
        return ApiResponse.ok(categoriesService.findAll(queryParams));
    }

    @GetMapping("/{id}")
    public ApiResponse findOne(@PathVariable String id) {
        return ApiResponse.ok(categoriesService.findOne(id));
    }

    @PatchMapping
    public ApiResponse update(@Valid @RequestBody UpdateCategoryRequest updateCategoryRequest) {
        return ApiResponse.ok(categoriesService.update(updateCategoryRequest));
    }

    @DeleteMapping("/{id}")
    public ApiResponse remove(@PathVariable String id) {
        return ApiResponse.ok(categoriesService.remove(id));
    }
}