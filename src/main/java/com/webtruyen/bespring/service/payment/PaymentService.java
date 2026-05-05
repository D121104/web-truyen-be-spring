package com.webtruyen.bespring.service.payment;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.webtruyen.bespring.common.exception.BadRequestException;
import com.webtruyen.bespring.dto.payment.CreatePaymentRequest;
import com.webtruyen.bespring.security.CurrentUser;
import com.webtruyen.bespring.service.users.UsersService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PaymentService {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final UsersService usersService;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Value("${app.payos.url}")
    private String payosUrl;

    @Value("${app.payos.api-key:}")
    private String payosApiKey;

    @Value("${app.payos.client-id:}")
    private String payosClientId;

    @Value("${app.payos.checksum-key:}")
    private String checksumKey;

    public PaymentService(StringRedisTemplate stringRedisTemplate,
                          ObjectMapper objectMapper,
                          UsersService usersService) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
        this.usersService = usersService;
    }

    public Map<String, Object> create(CreatePaymentRequest request, CurrentUser currentUser) {
        int amount = request.getAmount();
        int orderCode = getRandom9DigitInt();
        String description = String.valueOf(orderCode);
        String cancelUrl = "http://localhost:3000/";
        String returnUrl = "http://localhost:8080/api/payment/check/" + orderCode;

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

                stringRedisTemplate.opsForValue().set(
                    String.valueOf(orderCode),
                    objectMapper.writeValueAsString(Map.of(
                        "userId", currentUser.id(),
                        "orderCode", orderCode,
                        "amount", amount
                    )),
                    Duration.ofHours(24)
                );

                return Map.of("url", dataObj.get("checkoutUrl"));
            }
            throw new BadRequestException("PayOS request failed");
        } catch (Exception e) {
            throw new BadRequestException("PayOS request failed: " + e.getMessage());
        }
    }

    public boolean checkPayment(String id) {
        String key = String.valueOf(id);
        String cached = stringRedisTemplate.opsForValue().get(key);
        if (cached == null) {
            throw new BadRequestException("Payment not found");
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
                throw new BadRequestException("Payment check failed");
            }

            Map<String, Object> payResponse = objectMapper.readValue(response.body(), new TypeReference<>() {
            });
            Map<String, Object> data = (Map<String, Object>) payResponse.get("data");
            String status = String.valueOf(data.get("status"));

            if (!"PAID".equals(status)) {
                throw new BadRequestException("Payment not completed");
            }

            Map<String, Object> cachedData = objectMapper.readValue(cached, new TypeReference<>() {
            });
            String userId = String.valueOf(cachedData.get("userId"));
            int amount = ((Number) data.get("amount")).intValue();

            usersService.addCoin(userId, amount);
            stringRedisTemplate.delete(key);
            return true;
        } catch (Exception e) {
            throw new BadRequestException("Payment check failed: " + e.getMessage());
        }
    }

    public String findAll() {
        return "This action returns all payment";
    }

    public String findOne(long id) {
        return "This action returns a #" + id + " payment";
    }

    public String update(long id) {
        return "This action updates a #" + id + " payment";
    }

    public String remove(long id) {
        return "This action removes a #" + id + " payment";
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
