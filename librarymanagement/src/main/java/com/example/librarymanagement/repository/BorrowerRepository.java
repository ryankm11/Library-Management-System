package com.example.librarymanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.librarymanagement.entity.Borrower;

public interface BorrowerRepository extends JpaRepository<Borrower, Long> {
}
