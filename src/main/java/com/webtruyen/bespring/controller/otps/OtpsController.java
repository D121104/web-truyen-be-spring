package com.webtruyen.bespring.controller.otps;

import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.dto.otps.CreateOtpRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.otps.OtpsService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/otps")
public class OtpsController {

    private final OtpsService otpsService;

    @PostMapping
    public ApiResponse<Object> create(@Valid @RequestBody CreateOtpRequest createOtpRequest) {
        return ApiResponse.<Object>builder()
                .code(201)
                .message("Tạo mã OTP thành công")
                .data(otpsService.create(createOtpRequest))
                .build();
    }
}