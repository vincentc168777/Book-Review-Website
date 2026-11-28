package com.vincent.backend;
import java.util.Map;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class MongoCheck {
    /*
        app can start fine even when Mongo is down, and you only see an error on the first query. this endpoint that actually pings the database to chekc if it is up.
     */

    private final MongoTemplate mongoTemplate;

    public MongoCheck(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        mongoTemplate.getDb().runCommand(new Document("ping", 1));
        return Map.of("status", "ok", "database", mongoTemplate.getDb().getName());
    }
}