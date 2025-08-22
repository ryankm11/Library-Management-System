package com.example.librarymanagement.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.librarymanagement.entity.BookLoan;
import com.example.librarymanagement.service.BookLoanService;

@RestController
@RequestMapping("/api/loans")
public class BookLoanController {

    private final BookLoanService bookLoanService;

 
    public BookLoanController(BookLoanService bookLoanService) {
        this.bookLoanService = bookLoanService;
    }

    @PostMapping("/loan")
    public ResponseEntity<BookLoan> loanBook(@RequestParam Long bookId, @RequestParam Long borrowerId) {
        return ResponseEntity.ok(bookLoanService.borrowBook(bookId, borrowerId));
    }

    @PostMapping("/return/{loanId}")
    public ResponseEntity<BookLoan> returnBook(@PathVariable Long loanId) {
        return ResponseEntity.ok(bookLoanService.returnBook(loanId));
    }

}