package com.webtruyen.bespring.controller.upload;

import com.webtruyen.bespring.common.response.ApiResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.webtruyen.bespring.service.upload.UploadService;

@RestController
@RequestMapping("/image")
public class UploadController {

    private final UploadService uploadService;

    public UploadController(UploadService uploadService) {
        this.uploadService = uploadService;
    }

    @PostMapping("/upload")
    public ApiResponse uploadFiles(@RequestParam("files") MultipartFile[] files) {
        return ApiResponse.ok(uploadService.uploadImages(files));
    }
}