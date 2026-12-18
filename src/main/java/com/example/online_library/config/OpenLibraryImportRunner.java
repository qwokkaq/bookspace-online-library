package com.example.online_library.config;

import com.example.online_library.service.BookImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class OpenLibraryImportRunner {

    private final BookImportService bookImportService;

    @Bean
    @ConditionalOnProperty(name = "app.import.openlibrary", havingValue = "true")
    public CommandLineRunner runOpenLibraryImport() {
        return args -> {
            int fiction = bookImportService.importByQuery("classic literature", "Fiction", 10, 4);
            int science = bookImportService.importByQuery("physics astronomy", "Science", 8, 3);
            int history = bookImportService.importByQuery("world history", "History", 8, 3);
            System.out.println("Imported from Open Library -> Fiction: " + fiction
                    + ", Science: " + science
                    + ", History: " + history);
        };
    }
}