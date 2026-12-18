package com.example.online_library.service;

import com.example.online_library.model.Book;
import com.example.online_library.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BookImportService {

    private final BookRepository bookRepository;

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://openlibrary.org")
            .defaultHeader("User-Agent", "BOOKSPACE-Library/1.0 (student-project@example.com)")
            .build();

    @Transactional
    @SuppressWarnings("unchecked")
    public int importByQuery(String query, String category, int limit, int copiesPerBook) {
        Map<String, Object> root = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search.json")
                        .queryParam("q", query)
                        .queryParam("limit", Math.max(1, Math.min(limit, 30)))
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (root == null || !(root.get("docs") instanceof List<?> docs)) {
            return 0;
        }

        Set<String> seenIsbn = new HashSet<>();
        int imported = 0;

        for (Object item : docs) {
            if (!(item instanceof Map<?, ?> rawDoc)) {
                continue;
            }
            Map<String, Object> doc = (Map<String, Object>) rawDoc;

            String title = stringValue(doc.get("title")).trim();
            if (title.isEmpty()) {
                continue;
            }

            List<String> authors = new ArrayList<>();
            if (doc.get("author_name") instanceof List<?> authorList) {
                for (Object a : authorList) {
                    String name = stringValue(a).trim();
                    if (!name.isEmpty()) {
                        authors.add(name);
                    }
                }
            }
            String author = authors.isEmpty() ? "Unknown Author" : String.join(", ", authors);

            String isbn = extractIsbn(doc);
            if (isbn == null || !seenIsbn.add(isbn) || bookRepository.existsByIsbn(isbn)) {
                continue;
            }

            int year = intValue(doc.get("first_publish_year"));
            String description = year > 0
                    ? "Imported from Open Library. First published in " + year + "."
                    : "Imported from Open Library catalog.";

            Book book = Book.builder()
                    .title(truncate(title, 200))
                    .author(truncate(author, 200))
                    .category(category)
                    .isbn(isbn)
                    .description(truncate(description, 240))
                    .totalCopies(copiesPerBook)
                    .availableCopies(copiesPerBook)
                    .build();

            Book saved = bookRepository.save(book);
            saved.setCoverUrl("/covers/" + saved.getId() + ".svg");
            bookRepository.save(saved);
            imported++;
        }

        return imported;
    }

    private String extractIsbn(Map<String, Object> doc) {
        if (doc.get("isbn") instanceof List<?> isbns) {
            for (Object node : isbns) {
                String raw = stringValue(node).replaceAll("[^0-9X]", "");
                if (raw.length() == 13 || raw.length() == 10) {
                    return raw;
                }
            }
        }
        String key = stringValue(doc.get("key")).replace("/works/", "").trim();
        return key.isEmpty() ? null : "OL-" + truncate(key, 30);
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private int intValue(Object value) {
        if (value instanceof Number n) {
            return n.intValue();
        }
        try {
            return value == null ? 0 : Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String truncate(String s, int maxLen) {
        return s.length() <= maxLen ? s : s.substring(0, maxLen);
    }
}