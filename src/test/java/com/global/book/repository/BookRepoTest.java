package com.global.book.repository;

import com.global.book.config.AuditorAwareImpl;
import com.global.book.config.JpaAuditingConfig;
import com.global.book.entity.Author;
import com.global.book.entity.Book;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({JpaAuditingConfig.class, AuditorAwareImpl.class})
class BookRepoTest {

    @Autowired
    private BookRepo bookRepo;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void deleteById_WhenBookExists_ShouldSoftDeleteBook() {
        // 1. Arrange
        Author author = new Author();
        author.setName("Naguib Mahfouz");
        author.setEmail("naguib.test@example.com");
        author = entityManager.persistFlushFind(author);

        Book book = new Book();
        book.setName("Palace Walk");
        book.setPrice(150.0);
        book.setAuthor(author);
        book = entityManager.persistFlushFind(book);

        Long bookId = book.getId();

        // 2. Act
        bookRepo.deleteById(bookId);
        entityManager.flush();
        entityManager.clear();

        // 3. Assert
        Optional<Book> deletedBook = bookRepo.findById(bookId);
        assertTrue(deletedBook.isEmpty(), "Soft-deleted book must be hidden by @SQLRestriction");
    }

    @Test
    void findAll_ShouldReturnBooksWithAuthorsLoaded() {
        // 1. Arrange
        Author author = new Author();
        author.setName("Taha Hussein");
        author.setEmail("taha.test@example.com");
        author = entityManager.persistFlushFind(author);

        Book book = new Book();
        book.setName("The Days");
        book.setPrice(120.0);
        book.setAuthor(author);
        entityManager.persistFlushFind(book);
        entityManager.clear();

        // 2. Act
        List<Book> books = bookRepo.findAll();

        // 3. Assert
        assertFalse(books.isEmpty());
        assertNotNull(books.get(0).getAuthor());
    }
}