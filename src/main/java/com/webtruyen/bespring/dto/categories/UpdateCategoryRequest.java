package com.webtruyen.bespring.dto.categories;

import lombok.Data;

import java.util.List;

@Data
public class UpdateCategoryRequest {
    private String id;
    private String categoryName;
    private String description;
    private List<String> books;
}
