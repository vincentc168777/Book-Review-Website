package com.vincent.backend.controller;

import com.vincent.backend.dto.BookResponse;
import com.vincent.backend.model.Book;
import com.vincent.backend.repository.BookRepository;
import com.vincent.backend.service.BookService;
import java.util.Map;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookRepository bookRepository;
    private final BookService bookService;

    public BookController(BookRepository bookRepository, BookService bookService) {
        this.bookRepository = bookRepository;
        this.bookService = bookService;
    }

    @GetMapping
    public Map<String, Object> list(@RequestParam(required = false) String q,
                                    @RequestParam(required = false) String genre,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "12") int size) {
        Page<Book> result = bookService.search(q, genre, PageRequest.of(page, Math.min(size, 50)));
        return Map.of(
                "content", result.getContent().stream().map(BookResponse::from).toList(),
                "page", result.getNumber(),
                "totalPages", result.getTotalPages(),
                "totalElements", result.getTotalElements());
    }

    @GetMapping("/{id}")
    public BookResponse get(@PathVariable String id) {
        return bookRepository.findById(id)
                .map(BookResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
    }

    @GetMapping("/genres")
    public List<String> genres() {
        return bookService.genres();
    }
}