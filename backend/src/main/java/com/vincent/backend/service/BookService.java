package com.vincent.backend.service;

import com.vincent.backend.model.Book;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final MongoTemplate mongo;

    public BookService(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    public Page<Book> search(String q, String genre, Pageable pageable) {
        List<Criteria> parts = new ArrayList<>();

        if (q != null && !q.isBlank()) {
            String pattern = Pattern.quote(q.trim());
            parts.add(new Criteria().orOperator(
                    Criteria.where("title").regex(pattern, "i"),
                    Criteria.where("authors").regex(pattern, "i")));
        }
        if (genre != null && !genre.isBlank()) {
            parts.add(Criteria.where("genres").regex("^" + Pattern.quote(genre.trim()) + "$", "i"));
        }

        Query query = new Query();
        if (!parts.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(parts));
        }

        long total = mongo.count(Query.of(query).limit(-1).skip(-1), Book.class);
        List<Book> books = mongo.find(query.with(pageable), Book.class);
        return PageableExecutionUtils.getPage(books, pageable, () -> total);
    }

    public List<String> genres() {
    return mongo.findDistinct(new Query(), "genres", Book.class, String.class)
            .stream().sorted().toList();
}
}