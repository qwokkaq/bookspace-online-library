package com.example.online_library.service;

import com.example.online_library.model.Book;
import com.example.online_library.model.Borrowing;
import com.example.online_library.model.User;
import com.example.online_library.repository.BookRepository;
import com.example.online_library.repository.BorrowingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BorrowingService {

    private static final int MAX_ACTIVE_BORROWINGS = 5;

    private final BorrowingRepository borrowingRepository;
    private final BookRepository bookRepository;
    private final UserService userService;

    @Transactional
    public void borrowBook(String userEmail, Long bookId) {
        User user = userService.findByEmail(userEmail);
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found"));

        if (borrowingRepository.existsByUserIdAndBookIdAndStatus(user.getId(), book.getId(), "BORROWED")) {
            throw new IllegalStateException("You have already borrowed this book and haven't returned it yet");
        }

        long activeCount = borrowingRepository.countByUserIdAndStatus(user.getId(), "BORROWED");
        if (activeCount >= MAX_ACTIVE_BORROWINGS) {
            throw new IllegalStateException("Active borrowing limit reached (" + MAX_ACTIVE_BORROWINGS + " books)");
        }

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No copies available for borrowing");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        Borrowing borrowing = Borrowing.builder()
                .user(user)
                .book(book)
                .borrowDate(LocalDate.now())
                .dueDate(LocalDate.now().plusDays(14))
                .status("BORROWED")
                .build();

        borrowingRepository.save(borrowing);
    }

    @Transactional
    public void returnBook(String userEmail, Long borrowingId) {
        User user = userService.findByEmail(userEmail);
        Borrowing borrowing = borrowingRepository.findById(borrowingId)
                .orElseThrow(() -> new IllegalArgumentException("Borrowing record not found"));

        if (!borrowing.getUser().getId().equals(user.getId()) && !"ADMIN".equals(user.getRole())) {
            throw new SecurityException("Access denied");
        }
        if ("RETURNED".equals(borrowing.getStatus())) {
            return;
        }

        borrowing.setReturnDate(LocalDate.now());
        borrowing.setStatus("RETURNED");
        borrowingRepository.save(borrowing);

        Book book = borrowing.getBook();
        book.setAvailableCopies(Math.min(book.getTotalCopies(), book.getAvailableCopies() + 1));
        bookRepository.save(book);
    }

    public List<Borrowing> getBorrowingHistory(String userEmail) {
        User user = userService.findByEmail(userEmail);
        return borrowingRepository.findByUserIdOrderByBorrowDateDesc(user.getId());
    }

    public List<Borrowing> getAllBorrowings() {
        return borrowingRepository.findAllByOrderByBorrowDateDesc();
    }
}