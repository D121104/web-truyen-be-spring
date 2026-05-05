package com.webtruyen.bespring.repository;

import com.webtruyen.bespring.shared.model.Payment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends MongoRepository<Payment, String> {
    Optional<Payment> findByOrderCode(int orderCode);
    List<Payment> findByUserId(String userId);
    List<Payment> findByStatus(String status);
}
