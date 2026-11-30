package com.vincent.backend.repository;

import com.vincent.backend.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;


public interface ReviewRepository extends MongoRepository<Review, String> {
    Page<Review> findByBookId(String bookId, Pageable pageable);
}