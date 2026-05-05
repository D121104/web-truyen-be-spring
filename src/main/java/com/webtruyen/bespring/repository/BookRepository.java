package com.webtruyen.bespring.repository;

import com.webtruyen.bespring.shared.model.Book;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BookRepository extends MongoRepository<Book, String> {
}
