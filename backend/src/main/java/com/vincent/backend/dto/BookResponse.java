package com.vincent.backend.dto;

import com.vincent.backend.model.Book;
import java.util.List;

public record BookResponse(
        String id, String title, List<String> authors, List<String> genres,
        String description, String coverUrl, Integer publishedYear,
        double averageRating, long ratingCount) {

    public static BookResponse from(Book b) {
        double avg = b.getRatingCount() == 0 ? 0 : (double) b.getRatingSum() / b.getRatingCount();
        return new BookResponse(b.getId(), b.getTitle(), b.getAuthors(), b.getGenres(),
                b.getDescription(), b.getCoverUrl(), b.getPublishedYear(), avg, b.getRatingCount());
    }
}