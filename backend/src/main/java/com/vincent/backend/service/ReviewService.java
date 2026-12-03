package com.vincent.backend.service;

import com.vincent.backend.dto.ReviewRequest;
import com.vincent.backend.model.Book;
import com.vincent.backend.model.Review;
import com.vincent.backend.repository.BookRepository;
import com.vincent.backend.repository.ReviewRepository;
import java.time.Instant;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReviewService {

    private final ReviewRepository reviews;
    private final BookRepository books;
    private final MongoTemplate mongo;

    public ReviewService(ReviewRepository reviews, BookRepository books, MongoTemplate mongo) {
        this.reviews = reviews;
        this.books = books;
        this.mongo = mongo;
    }

    public Review create(String bookId, ReviewRequest req) {
        if (!books.existsById(bookId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }
        Review review = Review.builder()
                .userId(req.userId())
                .bookId(bookId)
                .rating(req.rating())
                .body(req.body())
                .createdAt(Instant.now())
                .build();
        try {
            review = reviews.insert(review);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already reviewed this book");
        }
        adjustTotals(bookId, 1, req.rating());
        return review;
    }

    public Review update(String reviewId, ReviewRequest req) {
        Review review = findOwned(reviewId, req.userId());
        int diff = req.rating() - review.getRating();
        review.setRating(req.rating());
        review.setBody(req.body());
        reviews.save(review);
        if (diff != 0) adjustTotals(review.getBookId(), 0, diff);
        return review;
    }

    public void delete(String reviewId, String userId) {
        Review review = findOwned(reviewId, userId);
        reviews.delete(review);
        adjustTotals(review.getBookId(), -1, -review.getRating());
    }

    public Page<Review> listForBook(String bookId, Pageable pageable) {
        if (!books.existsById(bookId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }
        return reviews.findByBookId(bookId, pageable);
    }

    private Review findOwned(String reviewId, String userId) {
        Review review = reviews.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found"));
        if (!review.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only change your own review");
        }
        return review;
    }

    // $inc is atomic on the server, so two simultaneous reviews can't overwrite each other's totals.
    private void adjustTotals(String bookId, long countDelta, long sumDelta) {
        mongo.updateFirst(
                Query.query(Criteria.where("id").is(bookId)),
                new Update().inc("ratingCount", countDelta).inc("ratingSum", sumDelta),
                Book.class);
    }
}