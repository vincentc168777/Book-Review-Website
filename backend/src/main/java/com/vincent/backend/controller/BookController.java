package com.vincent.backend.controller;

import com.vincent.backend.dto.BookResponse;
import com.vincent.backend.model.Book;
import com.vincent.backend.repository.BookRepository;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookRepository bookRepository;

    public BookController(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @GetMapping
    public Map<String, Object> list(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "12") int size) {
        Page<Book> result = bookRepository.findAll(PageRequest.of(page, size));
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
}