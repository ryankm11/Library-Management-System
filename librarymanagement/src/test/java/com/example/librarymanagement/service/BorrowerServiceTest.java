package com.example.librarymanagement.service;

import com.example.librarymanagement.entity.Borrower;
import com.example.librarymanagement.repository.BorrowerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class BorrowerServiceTest {

    @Autowired
    private BorrowerService borrowerService;

    @Autowired
    private BorrowerRepository borrowerRepository;

    @Test
    void saveBorrower_ShouldPersistBorrower() {
        Borrower borrower = new Borrower("Alice Johnson","alice@example.com");
        Borrower saved = borrowerService.saveBorrower(borrower);

        assertNotNull(saved.getId());
        assertEquals("Alice Johnson", saved.getName());
    }

    @Test
    void getBorrowerById_ShouldReturnBorrower_WhenExists() {
        Borrower borrower = new Borrower("John Smith", "john@example.com");
        Borrower saved = borrowerRepository.save(borrower);

        Optional<Borrower> found = borrowerService.getBorrowerById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("John Smith", found.get().getName());
    }

    @Test
    void getAllBorrowers_ShouldReturnAllBorrowers() {
        borrowerRepository.save(new Borrower("Tom", "tom@example.com"));
        borrowerRepository.save(new Borrower("Jerry", "jerry@example.com"));

        List<Borrower> borrowers = borrowerService.getAllBorrowers();

        assertEquals(2, borrowers.size());
    }

    @Test
    void deleteBorrower_ShouldRemoveBorrower() {
        Borrower borrower = new Borrower("Mark", "mark@example.com");
        Borrower saved = borrowerRepository.save(borrower);

        borrowerService.deleteBorrower(saved.getId());

        assertFalse(borrowerRepository.findById(saved.getId()).isPresent());
    }
}