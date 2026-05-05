package com.webtruyen.bespring.controller.payment;

import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.dto.payment.CreatePaymentRequest;
import com.webtruyen.bespring.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.payment.PaymentService;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    @PostMapping("/pay")
    public ApiResponse<Object> create(@Valid @RequestBody CreatePaymentRequest request,
                              @AuthenticationPrincipal CurrentUser currentUser) {
        return ApiResponse.<Object>builder()
                .code(201)
                .message("Tạo yêu cầu thanh toán thành công")
                .data(paymentService.create(request, currentUser))
                .build();
    }

    @GetMapping("/check/{id}")
    public ResponseEntity<Void> checkPayment(@PathVariable String id) {
        boolean success = paymentService.checkPayment(id);
        if (success) {
            return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, frontendUrl + "/?paymentSuccess=true")
                .build();
        }
        return ResponseEntity.status(HttpStatus.FOUND)
            .header(HttpHeaders.LOCATION, frontendUrl)
            .build();
    }

    @GetMapping
    public ApiResponse<Object> findAll(@RequestParam(required = false) Map<String, String> queryParams) {
        return ApiResponse.<Object>builder()
                .message("Lấy danh sách giao dịch thành công")
                .data(paymentService.findAll(queryParams))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<Object> findOne(@PathVariable String id) {
        return ApiResponse.<Object>builder()
                .message("Lấy thông tin giao dịch thành công")
                .data(paymentService.findOne(id))
                .build();
    }

    @PatchMapping("/{id}")
    public ApiResponse<Object> update(@PathVariable String id,
                                      @RequestBody Map<String, String> body) {
        return ApiResponse.<Object>builder()
                .message("Cập nhật giao dịch thành công")
                .data(paymentService.update(id, body.get("status")))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> remove(@PathVariable String id) {
        return ApiResponse.<Object>builder()
                .message("Xóa giao dịch thành công")
                .data(paymentService.remove(id))
                .build();
    }
}