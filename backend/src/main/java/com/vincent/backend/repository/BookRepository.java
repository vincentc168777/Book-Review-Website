package com.vincent.backend.repository;

import com.vincent.backend.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BookRepository extends MongoRepository<Book, String> {
    Page<Book> findByGenresContaining(String genre, Pageable pageable);
    Optional<Book> findByTitleIgnoreCase(String title);
}