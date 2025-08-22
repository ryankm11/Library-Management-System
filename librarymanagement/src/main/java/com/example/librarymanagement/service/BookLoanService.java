package com.example.librarymanagement.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.librarymanagement.entity.Book;
import com.example.librarymanagement.entity.BookLoan;
import com.example.librarymanagement.entity.Borrower;
import com.example.librarymanagement.repository.BookLoanRepository;
import com.example.librarymanagement.repository.BookRepository;
import com.example.librarymanagement.repository.BorrowerRepository;

@Service
public class BookLoanService {

    private final BookLoanRepository bookLoanRepository;
    private final BookRepository bookRepository;
    private final BorrowerRepository borrowerRepository;

    private static final int MAX_ACTIVE_LOANS = 3;
    private static final int LOAN_PERIOD_DAYS = 14;
    private static final double FINE_PER_DAY = 1.0;

    public BookLoanService(BookLoanRepository bookLoanRepository,
                           BookRepository bookRepository,
                           BorrowerRepository borrowerRepository) {
        this.bookLoanRepository = bookLoanRepository;
        this.bookRepository = bookRepository;
        this.borrowerRepository = borrowerRepository;
    }

    public BookLoan borrowBook(Long borrowerId, Long bookId) {
        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new RuntimeException("Borrower not found"));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        // Check max loans
        long activeLoans = bookLoanRepository.countByBorrowerIdAndReturnDateIsNull(borrowerId);
        if (activeLoans >= MAX_ACTIVE_LOANS) {
            throw new RuntimeException("Borrower already has maximum allowed active loans");
        }

        // Check available copies
        if (book.getAvailableCopies() <= 0) {
            throw new RuntimeException("No copies available");
        }

        // Prevent borrowing same book twice
        boolean alreadyBorrowed = bookLoanRepository.existsByBorrowerIdAndBookIdAndReturnDateIsNull(borrowerId, bookId);
        if (alreadyBorrowed) {
            throw new RuntimeException("Borrower already has this book borrowed");
        }

        // Create loan
        BookLoan loan = new BookLoan();
        loan.setBorrower(borrower);
        loan.setBook(book);
        loan.setLoanDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(LOAN_PERIOD_DAYS));
        book.setAvailableCopies(book.getAvailableCopies() - 1);

        bookRepository.save(book);
        return bookLoanRepository.save(loan);
    }

    public BookLoan returnBook(Long loanId) {
        BookLoan loan = bookLoanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found"));

        if (loan.getReturnDate() != null) {
            throw new RuntimeException("Book already returned");
        }

        loan.setReturnDate(LocalDate.now());

        // Calculate fine if overdue
        if (loan.getReturnDate().isAfter(loan.getDueDate())) {
            long overdueDays = ChronoUnit.DAYS.between(loan.getDueDate(), loan.getReturnDate());
            loan.setFine(overdueDays * FINE_PER_DAY);
        }

        // Increase available copies
        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        return bookLoanRepository.save(loan);
    }

    public List<BookLoan> getLoansByBorrower(Long borrowerId) {
        return bookLoanRepository.findByBorrowerId(borrowerId);
    }
}