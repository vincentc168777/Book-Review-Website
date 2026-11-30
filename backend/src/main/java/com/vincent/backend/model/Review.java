package com.vincent.backend.model;

import java.time.Instant;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "reviews")
@CompoundIndex(def = "{'userId': 1, 'bookId': 1}", unique = true)
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Review {
    @Id
    private String id;
    private String userId;
    private String bookId;
    private int rating;      // 1-5
    private String body;
    private Instant createdAt;
}