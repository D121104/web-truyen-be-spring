package com.webtruyen.bespring.dto.books;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class UpdateBookRequest {

    @NotBlank
    private String id;

    private String bookTitle;
    private String description;
    private String imgUrl;
    private Integer view;
    private String author;
    private String status;
    private List<String> categories;
    private List<String> chapters;
    private List<String> users;
    private String translatorGroup;
}
