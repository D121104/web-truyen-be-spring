package com.webtruyen.bespring.service.buyhistories;

import com.webtruyen.bespring.dto.buyhistories.CreateBuyHistoryRequest;
import com.webtruyen.bespring.dto.buyhistories.UpdateBuyHistoryRequest;
import com.webtruyen.bespring.common.exception.NotFoundException;
import com.webtruyen.bespring.shared.model.BuyHistory;
import com.webtruyen.bespring.repository.BuyHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class BuyHistoriesService {

    private final BuyHistoryRepository buyHistoryRepository;

    public BuyHistoriesService(BuyHistoryRepository buyHistoryRepository) {
        this.buyHistoryRepository = buyHistoryRepository;
    }

    public BuyHistory create(CreateBuyHistoryRequest request) {
        BuyHistory buyHistory = BuyHistory.builder()
            .note(request.getNote())
            .chapter(request.getChapter())
            .user(request.getUser())
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();
        return buyHistoryRepository.save(buyHistory);
    }

    public List<BuyHistory> findAll() {
        return buyHistoryRepository.findAll();
    }

    public BuyHistory findOne(String id) {
        return buyHistoryRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Buy history not found"));
    }

    public BuyHistory update(String id, UpdateBuyHistoryRequest request) {
        BuyHistory buyHistory = findOne(id);
        if (request.getNote() != null) buyHistory.setNote(request.getNote());
        if (request.getChapter() != null) buyHistory.setChapter(request.getChapter());
        if (request.getUser() != null) buyHistory.setUser(request.getUser());
        buyHistory.setUpdatedAt(Instant.now());
        return buyHistoryRepository.save(buyHistory);
    }

    public Map<String, Object> remove(String id) {
        BuyHistory buyHistory = findOne(id);
        buyHistoryRepository.delete(buyHistory);
        return Map.of("deleted", true, "_id", id);
    }
}
