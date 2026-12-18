package com.example.online_library.config;

import com.example.online_library.model.Book;
import com.example.online_library.model.User;
import com.example.online_library.repository.BookRepository;
import com.example.online_library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            if (!userRepository.existsByEmail("admin@bookspace.local")) {
                userRepository.save(User.builder()
                        .name("Admin")
                        .surname("Library")
                        .email("admin@bookspace.local")
                        .password(passwordEncoder.encode("admin123"))
                        .role("ADMIN")
                        .build());
            }

            if (!userRepository.existsByEmail("ulzhan@bookspace.local")) {
                userRepository.save(User.builder()
                        .name("Ulzhan")
                        .surname("Seidakhmetova")
                        .email("ulzhan@bookspace.local")
                        .password(passwordEncoder.encode("user123"))
                        .role("USER")
                        .build());
            }

            if (bookRepository.count() == 0) {
                bookRepository.saveAll(List.of(
                        Book.builder()
                                .title("The Great Gatsby")
                                .author("F. Scott Fitzgerald")
                                .category("Fiction")
                                .isbn("978-0-7432-7356-5")
                                .description("The Great Gatsby is a novel about wealth, ambition, love, and the American Dream in the 1920s.")
                                .coverUrl("/images/gatsby.svg")
                                .totalCopies(5)
                                .availableCopies(5)
                                .build(),
                        Book.builder()
                                .title("1984")
                                .author("George Orwell")
                                .category("Fiction")
                                .isbn("978-0-451-52493-5")
                                .description("A dystopian social science fiction novel and cautionary tale.")
                                .coverUrl("/images/1984.svg")
                                .totalCopies(4)
                                .availableCopies(4)
                                .build(),
                        Book.builder()
                                .title("Atomic Habits")
                                .author("James Clear")
                                .category("Science")
                                .isbn("978-0-7352-1129-2")
                                .description("An easy and proven way to build good habits and break bad ones.")
                                .coverUrl("/images/atomic-habits.svg")
                                .totalCopies(3)
                                .availableCopies(3)
                                .build(),
                        Book.builder()
                                .title("Animal Farm")
                                .author("George Orwell")
                                .category("History")
                                .isbn("978-0-451-52634-2")
                                .description("A satirical allegorical novella about power and corruption.")
                                .coverUrl("/images/animal-farm.svg")
                                .totalCopies(4)
                                .availableCopies(4)
                                .build()
                ));
            }
        };
    }
}