package com.example.librarymanagement.service;

import com.example.librarymanagement.entity.Book;
import com.example.librarymanagement.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class BookServiceTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookRepository bookRepository;

    @Test
    void saveBook_ShouldPersistBook() {
        Book book = new Book();
        book.setTitle("Clean Code");
        book.setAuthor("Robert C. Martin");
        book.setIsbn("9780132350884");
        book.setAvailableCopies(5);

        Book savedBook = bookService.saveBook(book);

        assertNotNull(savedBook.getId());
        assertEquals("Clean Code", savedBook.getTitle());
    }

    @Test
    void getBookById_ShouldReturnBook_WhenExists() {
        Book book = new Book();
        book.setTitle("Domain-Driven Design");
        book.setAuthor("Eric Evans");
        book.setIsbn("9780321125217");
        book.setAvailableCopies(2);
        Book saved = bookRepository.save(book);

        Optional<Book> found = bookService.getBookById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Domain-Driven Design", found.get().getTitle());
    }

    @Test
    void getAllBooks_ShouldReturnAllBooks() {
        bookRepository.save(new Book("Book One", "Author A", "111", 3));
        bookRepository.save(new Book("Book Two", "Author B", "222", 2));

        Page<Book> bookPage = bookService.getAllBooks(0, 10);
        List<Book> books = bookPage.getContent();

        assertEquals(2, books.size());
    }

    @Test
    void deleteBook_ShouldRemoveBook() {
        Book book = new Book("Test Driven Development", "Kent Beck", "333", 1);
        Book saved = bookRepository.save(book);

        bookService.deleteBook(saved.getId());

        assertFalse(bookRepository.findById(saved.getId()).isPresent());
    }
}