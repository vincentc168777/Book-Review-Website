package com.vincent.backend;

import com.vincent.backend.model.Book;
import com.vincent.backend.repository.BookRepository;
import com.vincent.backend.service.GoogleBooksService;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DataSeeder implements CommandLineRunner {

    record Seed(String title, String author) {}

    private static final List<Seed> SEEDS = List.of(
            new Seed("Talking to My Daughter About the Economy", "Yanis Varoufakis"), 
            new Seed("Press Reset: Ruin and Recovery in the Video Game Industry", "Jason Schreier"), 
            new Seed("Pure Invention: How Japan's Pop Culture Conquered the World", "Matt Alt")
        );

    private final BookRepository bookRepository;
    private final GoogleBooksService googleBooks;

    public DataSeeder(BookRepository bookRepository, GoogleBooksService googleBooks) {
        this.bookRepository = bookRepository;
        this.googleBooks = googleBooks;
    }

    @Override
    public void run(String... args) throws InterruptedException {
        for (Seed seed : SEEDS) {
            if (bookRepository.findByTitleIgnoreCase(seed.title()).isPresent()) continue;
            try {
                Optional<Book> found = googleBooks.findBook(seed.title(), seed.author());
                if (found.isPresent()) {
                    Book book = found.get();
                    book.setTitle(seed.title());
                    bookRepository.save(book);
                    log.info("Imported {}", seed.title());
                } else {
                    log.warn("No Open Library match for {}", seed.title());
                }
            } catch (RuntimeException e) {
                log.warn("Import failed for {}: {}", seed.title(), e.getMessage());
            }
            Thread.sleep(300);
        }
    }
}