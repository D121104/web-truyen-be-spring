package com.webtruyen.bespring.service.payment;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.webtruyen.bespring.common.exception.AppException;
import com.webtruyen.bespring.common.exception.ErrorCode;
import com.webtruyen.bespring.common.response.PageMeta;
import com.webtruyen.bespring.common.response.PageResult;
import com.webtruyen.bespring.dto.payment.CreatePaymentRequest;
import com.webtruyen.bespring.repository.PaymentRepository;
import com.webtruyen.bespring.security.CurrentUser;
import com.webtruyen.bespring.service.users.UsersService;
import com.webtruyen.bespring.shared.model.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final UsersService usersService;
    private final PaymentRepository paymentRepository;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Value("${app.payos.url}")
    private String payosUrl;

    @Value("${app.payos.api-key:}")
    private String payosApiKey;

    @Value("${app.payos.client-id:}")
    private String payosClientId;

    @Value("${app.payos.checksum-key:}")
    private String checksumKey;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    @Value("${app.backend-url:http://localhost:8080}")
    private String backendUrl;

    @SuppressWarnings("unchecked")
    public Map<String, Object> create(CreatePaymentRequest request, CurrentUser currentUser) {
        int amount = request.getAmount();
        int orderCode = getRandom9DigitInt();
        String description = String.valueOf(orderCode);
        String cancelUrl = frontendUrl + "/";
        String returnUrl = backendUrl + "/api/payment/check/" + orderCode;

        String data = "amount=" + amount
                + "&cancelUrl=" + cancelUrl
                + "&description=" + description
                + "&orderCode=" + orderCode
                + "&returnUrl=" + returnUrl;

        String signature = hmacSha256(data, checksumKey == null ? "" : checksumKey);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("userId", currentUser.id());
        payload.put("orderCode", orderCode);
        payload.put("amount", amount);
        payload.put("description", description);
        payload.put("cancelUrl", cancelUrl);
        payload.put("returnUrl", returnUrl);
        payload.put("signature", signature);

        try {
            String body = objectMapper.writeValueAsString(payload);
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(payosUrl + "/v2/payment-requests"))
                    .header("x-api-key", payosApiKey)
                    .header("x-client-id", payosClientId)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                Map<String, Object> resp = objectMapper.readValue(response.body(), new TypeReference<>() {
                });
                Map<String, Object> dataObj = (Map<String, Object>) resp.get("data");
                String checkoutUrl = String.valueOf(dataObj.get("checkoutUrl"));

                // Lưu payment vào MongoDB
                Payment payment = Payment.builder()
                        .userId(currentUser.id())
                        .orderCode(orderCode)
                        .amount(amount)
                        .description(description)
                        .status("PENDING")
                        .checkoutUrl(checkoutUrl)
                        .createdAt(Instant.now())
                        .updatedAt(Instant.now())
                        .build();
                paymentRepository.save(payment);

                // Cache vào Redis cho callback nhanh
                stringRedisTemplate.opsForValue().set(
                        String.valueOf(orderCode),
                        objectMapper.writeValueAsString(Map.of(
                                "userId", currentUser.id(),
                                "orderCode", orderCode,
                                "amount", amount)),
                        Duration.ofHours(24));

                return Map.of("url", checkoutUrl);
            }
            throw new AppException(ErrorCode.PAYMENT_REQUEST_FAILED);
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(ErrorCode.PAYMENT_REQUEST_FAILED);
        }
    }

    @SuppressWarnings("unchecked")
    public boolean checkPayment(String id) {
        String key = String.valueOf(id);
        String cached = stringRedisTemplate.opsForValue().get(key);
        if (cached == null) {
            throw new AppException(ErrorCode.PAYMENT_NOT_FOUND);
        }

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(payosUrl + "/v2/payment-requests/" + id))
                    .header("x-api-key", payosApiKey)
                    .header("x-client-id", payosClientId)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new AppException(ErrorCode.PAYMENT_CHECK_FAILED);
            }

            Map<String, Object> payResponse = objectMapper.readValue(response.body(), new TypeReference<>() {
            });
            Map<String, Object> data = (Map<String, Object>) payResponse.get("data");
            String status = String.valueOf(data.get("status"));

            if (!"PAID".equals(status)) {
                // Cập nhật trạng thái payment trong MongoDB
                int orderCode = Integer.parseInt(id);
                paymentRepository.findByOrderCode(orderCode).ifPresent(payment -> {
                    payment.setStatus(status);
                    payment.setUpdatedAt(Instant.now());
                    paymentRepository.save(payment);
                });
                throw new AppException(ErrorCode.PAYMENT_NOT_COMPLETED);
            }

            Map<String, Object> cachedData = objectMapper.readValue(cached, new TypeReference<>() {
            });
            String userId = String.valueOf(cachedData.get("userId"));
            int amount = ((Number) data.get("amount")).intValue();

            usersService.addCoin(userId, amount);
            stringRedisTemplate.delete(key);

            // Cập nhật trạng thái payment thành PAID trong MongoDB
            int orderCode = Integer.parseInt(id);
            paymentRepository.findByOrderCode(orderCode).ifPresent(payment -> {
                payment.setStatus("PAID");
                payment.setPayosTransactionId(String.valueOf(data.get("id")));
                payment.setUpdatedAt(Instant.now());
                paymentRepository.save(payment);
            });

            return true;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(ErrorCode.PAYMENT_CHECK_FAILED);
        }
    }

    public PageResult<Payment> findAll(Map<String, String> queryParams) {
        List<Payment> all = paymentRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));

        int current = queryParams != null && queryParams.containsKey("current")
                ? Integer.parseInt(queryParams.getOrDefault("current", "1"))
                : 1;
        int pageSize = queryParams != null && queryParams.containsKey("pageSize")
                ? Integer.parseInt(queryParams.getOrDefault("pageSize", "10"))
                : 10;

        int total = all.size();
        int pages = (int) Math.ceil(total / (double) pageSize);
        int fromIndex = Math.max(0, (current - 1) * pageSize);
        int toIndex = Math.min(total, fromIndex + pageSize);

        List<Payment> pageItems = fromIndex >= toIndex ? List.of() : all.subList(fromIndex, toIndex);
        return new PageResult<>(new PageMeta(current, pageSize, pages, total), pageItems);
    }

    public Payment findOne(String id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));
    }

    public Payment update(String id, String status) {
        Payment payment = findOne(id);
        if (status != null && !status.isBlank()) {
            payment.setStatus(status);
        }
        payment.setUpdatedAt(Instant.now());
        return paymentRepository.save(payment);
    }

    public Map<String, Object> remove(String id) {
        Payment payment = findOne(id);
        paymentRepository.delete(payment);
        return Map.of("deleted", true, "_id", id);
    }

    private int getRandom9DigitInt() {
        return ThreadLocalRandom.current().nextInt(100_000_000, 1_000_000_000);
    }

    private String hmacSha256(String data, String key) {
        try {
            Mac sha256Hmac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256Hmac.init(secretKey);
            byte[] hashBytes = sha256Hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot sign payos payload", e);
        }
    }
}
