package com.vincent.backend.model;

import java.util.List;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "books")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Book {
    @Id
    private String id;
    @TextIndexed(weight = 2)
    private String title;
    @TextIndexed
    private String isbn;
    private List<String> authors;
    private List<String> genres;
    private String description;
    private String coverUrl;
    private Integer publishedYear;
    private long ratingCount;
    private long ratingSum;
}