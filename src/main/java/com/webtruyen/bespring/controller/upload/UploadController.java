package com.webtruyen.bespring.controller.upload;

import com.webtruyen.bespring.common.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.webtruyen.bespring.service.upload.UploadService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/image")
public class UploadController {

    private final UploadService uploadService;

    @PostMapping("/upload")
    public ApiResponse<List<String>> uploadFiles(@RequestParam("files") MultipartFile[] files) {
        return ApiResponse.<List<String>>builder()
                .message("Tải ảnh lên thành công")
                .data(uploadService.uploadImages(files))
                .build();
    }
}