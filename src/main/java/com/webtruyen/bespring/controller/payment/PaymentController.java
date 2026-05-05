package com.webtruyen.bespring.controller.payment;

import com.webtruyen.bespring.common.response.ApiResponse;
import com.webtruyen.bespring.dto.payment.CreatePaymentRequest;
import com.webtruyen.bespring.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.webtruyen.bespring.service.payment.PaymentService;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/pay")
    public ApiResponse create(@Valid @RequestBody CreatePaymentRequest request,
                              @AuthenticationPrincipal CurrentUser currentUser) {
        return ApiResponse.ok(paymentService.create(request, currentUser));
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
    public ApiResponse findAll() {
        return ApiResponse.ok(paymentService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse findOne(@PathVariable long id) {
        return ApiResponse.ok(paymentService.findOne(id));
    }

    @PatchMapping("/{id}")
    public ApiResponse update(@PathVariable long id) {
        return ApiResponse.ok(paymentService.update(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse remove(@PathVariable long id) {
        return ApiResponse.ok(paymentService.remove(id));
    }
}