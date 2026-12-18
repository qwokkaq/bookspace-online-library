package com.example.online_library.repository;

import com.example.online_library.model.Borrowing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {
    List<Borrowing> findByUserIdOrderByBorrowDateDesc(Long userId);
    List<Borrowing> findAllByOrderByBorrowDateDesc();
    long countByUserIdAndStatus(Long userId, String status);
    boolean existsByUserIdAndBookIdAndStatus(Long userId, Long bookId, String status);
}