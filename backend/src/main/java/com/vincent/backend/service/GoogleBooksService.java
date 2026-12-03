package com.vincent.backend.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.vincent.backend.model.Book;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GoogleBooksService {

    private final RestClient client;
    private final String apiKey;

    public GoogleBooksService(@Value("${google.books.api-key:}") String apiKey) {
        this.apiKey = apiKey;
        this.client = RestClient.builder()
                .baseUrl("https://www.googleapis.com/books/v1")
                .build();
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record SearchResponse(List<Item> items) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Item(VolumeInfo volumeInfo) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record VolumeInfo(String title,
                      List<String> authors,
                      String description,
                      List<String> categories,
                      String publishedDate,
                      ImageLinks imageLinks,
                      List<Identifier> industryIdentifiers) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ImageLinks(String thumbnail) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Identifier(String type, String identifier) {}

    public Optional<Book> findBook(String title, String author) {
        SearchResponse response = client.get()
                .uri(uri -> {
                    var builder = uri.path("/volumes")
                            .queryParam("q", "intitle:" + title + " inauthor:" + author)
                            .queryParam("printType", "books")
                            .queryParam("maxResults", 5);
                    if (!apiKey.isBlank()) builder.queryParam("key", apiKey);
                    return builder.build();
                })
                .retrieve()
                .body(SearchResponse.class);

        if (response == null || response.items() == null || response.items().isEmpty()) {
            return Optional.empty();
        }

        List<VolumeInfo> candidates = response.items().stream()
                .map(Item::volumeInfo)
                .filter(Objects::nonNull)
                .toList();
        if (candidates.isEmpty()) return Optional.empty();

        // Prefer a result whose title starts with ours and that has a cover.
        VolumeInfo info = candidates.stream()
                .filter(v -> v.title() != null
                        && v.title().toLowerCase().startsWith(title.toLowerCase()))
                .filter(v -> v.imageLinks() != null && v.imageLinks().thumbnail() != null)
                .findFirst()
                .orElse(candidates.get(0));

        return Optional.of(Book.builder()
                .title(info.title() != null ? info.title() : title)
                .authors(info.authors() != null && !info.authors().isEmpty()
                        ? info.authors() : List.of(author))
                .genres(cleanCategories(info.categories()))
                .description(info.description())
                .isbn(pickIsbn(info.industryIdentifiers()))
                .coverUrl(cleanCover(info.imageLinks()))
                .publishedYear(parseYear(info.publishedDate()))
                .build());
    }

    private String cleanCover(ImageLinks links) {
    if (links == null || links.thumbnail() == null) return null;
    return links.thumbnail()
            .replace("http://", "https://")
            .replace("&edge=curl", "")
            .replaceAll("zoom=\\d", "zoom=0");
}

    private String pickIsbn(List<Identifier> ids) {
        if (ids == null) return null;
        return ids.stream()
                .filter(i -> "ISBN_13".equals(i.type()))
                .map(Identifier::identifier)
                .findFirst()
                .orElse(ids.isEmpty() ? null : ids.get(0).identifier());
    }

    private Integer parseYear(String date) {
        if (date == null || date.length() < 4) return null;
        try {
            return Integer.parseInt(date.substring(0, 4));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private List<String> cleanCategories(List<String> categories) {
        if (categories == null) return List.of();
        return categories.stream()
                .flatMap(c -> java.util.Arrays.stream(c.split("/")))
                .map(String::trim)
                .filter(c -> !c.isEmpty() && !c.equalsIgnoreCase("General"))
                .distinct()
                .limit(3)
                .toList();
    }
}