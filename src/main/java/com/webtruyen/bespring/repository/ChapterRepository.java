package com.webtruyen.bespring.repository;

import com.webtruyen.bespring.shared.model.Chapter;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ChapterRepository extends MongoRepository<Chapter, String> {
    List<Chapter> findByBook(String bookId);
}
