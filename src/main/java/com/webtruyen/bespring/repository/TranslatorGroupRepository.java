package com.webtruyen.bespring.repository;

import com.webtruyen.bespring.shared.model.TranslatorGroup;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TranslatorGroupRepository extends MongoRepository<TranslatorGroup, String> {
    Optional<TranslatorGroup> findByGroupName(String groupName);
    boolean existsByGroupName(String groupName);
    List<TranslatorGroup> findByUsersContaining(String userId);
}
