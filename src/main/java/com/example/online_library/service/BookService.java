package com.example.online_library.service;

import com.example.online_library.model.Book;
import com.example.online_library.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<Book> searchBooks(String query, String category) {
        return bookRepository.searchBooks(query, category);
    }

    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));
    }

    public Book saveBook(Book book) {
        if (book.getId() == null) {
            if (bookRepository.existsByIsbn(book.getIsbn())) {
                throw new IllegalArgumentException("Book with this ISBN already exists");
            }
            if (book.getAvailableCopies() == null) {
                book.setAvailableCopies(book.getTotalCopies());
            }
        } else {
            Book existing = getBookById(book.getId());
            int diff = book.getTotalCopies() - existing.getTotalCopies();
            int updatedAvailable = Math.max(0, existing.getAvailableCopies() + diff);
            book.setAvailableCopies(Math.min(book.getTotalCopies(), updatedAvailable));
        }
        return bookRepository.save(book);
    }

    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }
}