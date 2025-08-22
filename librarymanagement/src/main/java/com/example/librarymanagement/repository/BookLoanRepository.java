package com.example.librarymanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.librarymanagement.entity.BookLoan;

public interface BookLoanRepository extends JpaRepository<BookLoan, Long> {
    long countByBorrowerIdAndReturnDateIsNull(Long borrowerId);
    boolean existsByBorrowerIdAndBookIdAndReturnDateIsNull(Long borrowerId, Long bookId);
    List<BookLoan> findByBorrowerId(Long borrowerId);
}