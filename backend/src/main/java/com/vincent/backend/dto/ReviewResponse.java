package com.vincent.backend.dto;

import com.vincent.backend.model.Review;
import java.time.Instant;

public record ReviewResponse(String id, String userId, String bookId,
                             int rating, String body, Instant createdAt) {

    public static ReviewResponse from(Review r) {
        return new ReviewResponse(r.getId(), r.getUserId(), r.getBookId(),
                r.getRating(), r.getBody(), r.getCreatedAt());
    }
}