package com.webtruyen.bespring.controller.otps;

import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.dto.otps.CreateOtpRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.otps.OtpsService;

@RestController
@RequestMapping("/otps")
public class OtpsController {

    private final OtpsService otpsService;

    public OtpsController(OtpsService otpsService) {
        this.otpsService = otpsService;
    }

    @PostMapping
    public ApiResponse create(@Valid @RequestBody CreateOtpRequest createOtpRequest) {
        return ApiResponse.ok(otpsService.create(createOtpRequest));
    }
}