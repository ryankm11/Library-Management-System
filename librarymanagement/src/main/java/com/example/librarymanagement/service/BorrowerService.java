package com.example.librarymanagement.service;

import com.example.librarymanagement.entity.Borrower;
import com.example.librarymanagement.repository.BorrowerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BorrowerService {

    private final BorrowerRepository borrowerRepository;

    public BorrowerService(BorrowerRepository borrowerRepository) {
        this.borrowerRepository = borrowerRepository;
    }

    public Borrower saveBorrower(Borrower borrower) {
        return borrowerRepository.save(borrower);
    }

    public List<Borrower> getAllBorrowers() {
        return borrowerRepository.findAll();
    }

    public Optional<Borrower> getBorrowerById(Long id) {
        return borrowerRepository.findById(id);
    }

    public Borrower updateBorrower(Long id, Borrower updatedBorrower) {
        return borrowerRepository.findById(id)
                .map(existingBorrower -> {
                    existingBorrower.setName(updatedBorrower.getName());
                    existingBorrower.setEmail(updatedBorrower.getEmail());
                    return borrowerRepository.save(existingBorrower);
                })
                .orElseThrow(() -> new RuntimeException("Borrower not found with id: " + id));
    }

    public void deleteBorrower(Long id) {
        borrowerRepository.deleteById(id);
    }
}