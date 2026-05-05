package com.webtruyen.bespring.repository;

import com.webtruyen.bespring.shared.model.BuyHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BuyHistoryRepository extends MongoRepository<BuyHistory, String> {
}
