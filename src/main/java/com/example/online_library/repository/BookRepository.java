package com.example.online_library.repository;

import com.example.online_library.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByCategoryIgnoreCase(String category);

    boolean existsByIsbn(String isbn);

    @Query("""
            SELECT b FROM Book b
            WHERE (:query IS NULL OR :query = ''
                OR LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(b.author) LIKE LOWER(CONCAT('%', :query, '%'))
                OR LOWER(b.category) LIKE LOWER(CONCAT('%', :query, '%')))
            AND (:category IS NULL OR :category = '' OR LOWER(b.category) = LOWER(:category))
            """)
    List<Book> searchBooks(@Param("query") String query, @Param("category") String category);
}