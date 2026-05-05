package com.webtruyen.bespring.dto.books;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateBookRequest {

    @NotBlank
    private String bookTitle;

    @NotBlank
    private String description;

    @NotBlank
    private String imgUrl;

    @NotBlank
    private String author;

    @NotBlank
    private String status;

    @NotEmpty
    private List<String> categories;

    private String translatorGroup;
}
