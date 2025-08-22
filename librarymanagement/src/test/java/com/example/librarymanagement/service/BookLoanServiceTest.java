package com.example.librarymanagement.service;

import com.example.librarymanagement.entity.Book;
import com.example.librarymanagement.entity.BookLoan;
import com.example.librarymanagement.entity.Borrower;
import com.example.librarymanagement.repository.BookLoanRepository;
import com.example.librarymanagement.repository.BookRepository;
import com.example.librarymanagement.repository.BorrowerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest   // spins up H2 DB for testing repositories
@Import(BookLoanService.class) // import the actual service (no mocks)
class BookLoanServiceTest {

    @Autowired
    private BookLoanService bookLoanService;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BorrowerRepository borrowerRepository;

    @Autowired
    private BookLoanRepository bookLoanRepository;

    private Borrower borrower;
    private Book book;

    @BeforeEach
    void setUp() {
        borrower = new Borrower("John Doe","johndoe@gmail.com");
        borrower = borrowerRepository.save(borrower);

        book = new Book();
        book.setTitle("Spring Boot in Action");
        book.setAuthor("Craig Walls");
        book.setIsbn("123-456-789");
        book.setAvailableCopies(2);
        book = bookRepository.save(book);
    }

    @Test
    void borrowBook_Success() {
        BookLoan loan = bookLoanService.borrowBook(borrower.getId(), book.getId());

        assertNotNull(loan.getId());
        assertEquals(borrower.getId(), loan.getBorrower().getId());
        assertEquals(book.getId(), loan.getBook().getId());
        assertEquals(1, bookRepository.findById(book.getId()).get().getAvailableCopies());
    }

    @Test
    void borrowBook_FailsWhenNoCopies() {
        book.setAvailableCopies(0);
        bookRepository.save(book);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> bookLoanService.borrowBook(borrower.getId(), book.getId()));

        assertEquals("No copies available", ex.getMessage());
    }

    @Test
    void borrowBook_FailsWhenMaxLoansReached() {
        // Borrow 3 books
        for (int i = 0; i < 3; i++) {
            Book extraBook = new Book();
            extraBook.setTitle("Book " + i);
            extraBook.setAuthor("Author");
            extraBook.setIsbn("ISBN-" + i);
            extraBook.setAvailableCopies(1);
            bookRepository.save(extraBook);

            bookLoanService.borrowBook(borrower.getId(), extraBook.getId());
        }

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> bookLoanService.borrowBook(borrower.getId(), book.getId()));

        assertEquals("Borrower already has maximum allowed active loans", ex.getMessage());
    }

    @Test
    void returnBook_Success_NoFine() {
        BookLoan loan = bookLoanService.borrowBook(borrower.getId(), book.getId());
        BookLoan returned = bookLoanService.returnBook(loan.getId());

        assertNotNull(returned.getReturnDate());
        assertEquals(0.0, returned.getFine());
        assertEquals(2, returned.getBook().getAvailableCopies());
    }

    @Test
    void returnBook_WithFine() {
        BookLoan loan = bookLoanService.borrowBook(borrower.getId(), book.getId());

        // simulate overdue
        loan.setDueDate(LocalDate.now().minusDays(5));
        bookLoanRepository.save(loan);

        BookLoan returned = bookLoanService.returnBook(loan.getId());

        assertEquals(5.0, returned.getFine()); // $1/day
    }

    @Test
    void getLoansByBorrower_ReturnsList() {
        bookLoanService.borrowBook(borrower.getId(), book.getId());

        List<BookLoan> loans = bookLoanService.getLoansByBorrower(borrower.getId());

        assertEquals(1, loans.size());
        assertEquals(book.getId(), loans.get(0).getBook().getId());
    }
}