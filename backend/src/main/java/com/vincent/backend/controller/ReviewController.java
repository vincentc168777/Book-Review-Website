package com.vincent.backend.controller;

import com.vincent.backend.dto.ReviewRequest;
import com.vincent.backend.dto.ReviewResponse;
import com.vincent.backend.model.Review;
import com.vincent.backend.service.ReviewService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/books/{bookId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(@PathVariable String bookId, @Valid @RequestBody ReviewRequest req) {
        return ReviewResponse.from(reviewService.create(bookId, req));
    }

    @GetMapping("/books/{bookId}/reviews")
    public Map<String, Object> list(@PathVariable String bookId,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size) {
        Page<Review> result = reviewService.listForBook(bookId,
                PageRequest.of(page, Math.min(size, 50), Sort.by(Sort.Direction.DESC, "createdAt")));
        return Map.of(
                "content", result.getContent().stream().map(ReviewResponse::from).toList(),
                "page", result.getNumber(),
                "totalPages", result.getTotalPages(),
                "totalElements", result.getTotalElements());
    }

    @PutMapping("/reviews/{reviewId}")
    public ReviewResponse update(@PathVariable String reviewId, @Valid @RequestBody ReviewRequest req) {
        return ReviewResponse.from(reviewService.update(reviewId, req));
    }

    @DeleteMapping("/reviews/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String reviewId, @RequestParam String userId) {
        reviewService.delete(reviewId, userId);
    }
}