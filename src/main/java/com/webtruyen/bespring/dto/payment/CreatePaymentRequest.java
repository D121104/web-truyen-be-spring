package com.webtruyen.bespring.dto.payment;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreatePaymentRequest {
    @NotNull
    @Min(value = 1000, message = "Số tiền nạp tối thiểu là 1,000 VNĐ")
    private Integer amount;
}
