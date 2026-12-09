package com.global.book.service;

import com.global.book.entity.Author;
import com.global.book.entity.Book;
import com.global.book.repository.BookRepo;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookServiceTest {

    @InjectMocks
    private BookService bookService;

    @Mock
    private BookRepo bookRepo;
    @Mock
    private AuthorService  authorService;

    @BeforeEach
    void setUp() {
        // Ensure the inherited baseRepository field in BaseService gets the mocked authorRepo
        ReflectionTestUtils.setField(bookService, "baseRepository", bookRepo);
    }

    @Test
    public void insert_WhenBookHasValidAuthor_SetsAuthorAndSavesBook(){

        Author fullAuthor = new Author();
        fullAuthor.setId(1L);
        fullAuthor.setName("Taha Hussein");

//        Author requestAuthor = new Author();
//        requestAuthor.setId(1L);

        Book book = new Book();
        book.setName("Al-Ayyam");
        book.setAuthor(fullAuthor);

        when(authorService.findById(1L)).thenReturn(fullAuthor);
        when(bookRepo.save(book)).thenReturn(book);

        Book savedBook = bookService.insert(book);

        // 3. Assert
        assertNotNull(savedBook);
        assertNotNull(savedBook.getAuthor());
        assertEquals("Taha Hussein", savedBook.getAuthor().getName());
        verify(authorService, times(1)).findById(1L);
        verify(bookRepo, times(1)).save(book);
    }

    @Test
    void insert_WhenAuthorNotFound_ShouldThrowEntityNotFoundException() {
        // 1. Arrange
        Author author = new Author();
        author.setId(99L);

        Book book = new Book();
        book.setName("Al-Ayyam");
        book.setAuthor(author);

        when(authorService.findById(99L))
                .thenThrow(new EntityNotFoundException("Record not found with id: 99"));

        // 2. Act & 3. Assert
        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> bookService.insert(book)
        );

        assertEquals("Record not found with id: 99", exception.getMessage());
        verify(authorService, times(1)).findById(99L);
        verify(bookRepo, never()).save(any());
    }

    @Test
    public void insert_WhenAuthorIdIsNull_ShouldSaveBookWithoutCallingAuthorService() {
        // Arrange
        Author author = new Author();
        author.setName("Taha Hussein");


        Book book = new Book();
        book.setName("Al-Ayyam");
        book.setAuthor(author);

        when(bookRepo.save(book)).thenReturn(book);

        // 2. Act
        Book savedBook = bookService.insert(book);

        // 3. Assert
        assertNotNull(savedBook);
        assertEquals("Al-Ayyam", savedBook.getName());
        verify(authorService, never()).findById(any());
        verify(bookRepo, times(1)).save(book);
    }

    @Test
    void update_WhenBookHasValidAuthor_SetsAuthorAndSavesBook() {
        // 1. Arrange
        Author fullAuthor = new Author();
        fullAuthor.setId(1L);
        fullAuthor.setName("Taha Hussein");

        Author requestAuthor = new Author();
        requestAuthor.setId(1L);

        Book book = new Book();
        book.setId(1L);
        book.setName("Al-Ayyam");
        book.setAuthor(requestAuthor);

        when(authorService.findById(1L)).thenReturn(fullAuthor);
        when(bookRepo.existsById(1L)).thenReturn(true);
        when(bookRepo.save(book)).thenReturn(book);

        Book savedBook = bookService.update(book);

        // 3. Assert
        assertNotNull(savedBook);
        assertNotNull(savedBook.getAuthor());
        assertEquals("Al-Ayyam", savedBook.getName());
        assertEquals("Taha Hussein", savedBook.getAuthor().getName());
        verify(authorService, times(1)).findById(1L);
        verify(bookRepo, times(1)).save(book);
    }

    @Test
    public void update_WhenAuthorNotFound_ShouldThrowEntityNotFoundException(){
        // 1. Arrange
        Author fullAuthor = new Author();
        fullAuthor.setId(99L);
        fullAuthor.setName("Taha Hussein");


        Book book = new Book();
        book.setId(1L);
        book.setName("Al-Ayyam");
        book.setAuthor(fullAuthor);

        when(authorService.findById(99L)).thenThrow(new EntityNotFoundException("Record not found with id: 99"));

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> bookService.update(book)
        );

        assertEquals("Record not found with id: 99", exception.getMessage());
        verify(authorService, times(1)).findById(99L);
        verify(bookRepo, never()).save(any());
    }

    @Test
    public void update_WhenAuthorIdIsNull_ShouldSaveBookWithoutCallingAuthorService(){
        // 1. Arrange
        Author fullAuthor = new Author();
        fullAuthor.setName("Taha Hussein");


        Book book = new Book();
        book.setId(1L);
        book.setName("Al-Ayyam");
        book.setAuthor(fullAuthor);

        when(bookRepo.existsById(1L)).thenReturn(true);
        when(bookRepo.save(book)).thenReturn(book);
        Book savedBook = bookService.update(book);

        assertNotNull(savedBook);
        assertEquals("Al-Ayyam", savedBook.getName());
        verify(authorService, never()).findById(any());
        verify(bookRepo, times(1)).save(book);
    }
}
