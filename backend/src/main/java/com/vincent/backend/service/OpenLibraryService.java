package com.vincent.backend.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.vincent.backend.model.Book;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class OpenLibraryService {

    private static final List<String> GENRES = List.of(
"Science Fiction", "Fantasy", "Romance", "Mystery", "Thriller", "Horror",
            "Historical Fiction", "Classic", "Dystopia", "Adventure", "Young Adult", "Biography");

    private final RestClient client = RestClient.builder()
            .baseUrl("https://openlibrary.org")
            .defaultHeader("User-Agent", "BookReviewApp/0.1 (you@example.com)")
            .build();

    record SearchResponse(List<Doc> docs) {}

    record Doc(String title,
               @JsonProperty("author_name") List<String> authorName,
               @JsonProperty("first_publish_year") Integer firstPublishYear,
               @JsonProperty("cover_i") Integer coverId,
               List<String> isbn,
               List<String> subject) {}

    public Optional<Book> findBook(String title, String author) {
        SearchResponse response = client.get()
                .uri(uri -> uri.path("/search.json")
                        .queryParam("title", title)
                        .queryParam("author", author)
                        .queryParam("limit", 1)
                        .queryParam("fields", "title,author_name,first_publish_year,cover_i,isbn,subject")
                        .build())
                .retrieve()
                .body(SearchResponse.class);

        if (response == null || response.docs() == null || response.docs().isEmpty()) {
            return Optional.empty();
        }
        Doc doc = response.docs().get(0);

        String coverUrl = doc.coverId() == null ? null
                : "https://covers.openlibrary.org/b/id/" + doc.coverId() + "-L.jpg";
        String isbn = (doc.isbn() == null || doc.isbn().isEmpty()) ? null : doc.isbn().get(0);
        List<String> authors = (doc.authorName() == null || doc.authorName().isEmpty())
                ? List.of(author) : List.of(doc.authorName().get(0));

        return Optional.of(Book.builder()
                .title(doc.title() != null ? doc.title() : title)
                .authors(authors)
                .genres(pickGenres(doc.subject()))
                .isbn(isbn)
                .coverUrl(coverUrl)
                .publishedYear(doc.firstPublishYear())
                .build());
    }

    private List<String> pickGenres(List<String> subjects) {
        if (subjects == null) return List.of();
        return GENRES.stream()
                .filter(g -> subjects.stream().anyMatch(s -> s.toLowerCase().contains(g.toLowerCase())))
                .limit(3)
                .toList();
    }
}