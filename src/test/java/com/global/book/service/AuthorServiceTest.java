package com.global.book.service;

import com.global.book.entity.Author;
import com.global.book.error.DuplicateRecordException;
import com.global.book.error.RecordNotFoundException;
import com.global.book.repository.AuthorRepo;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthorServiceTest {

    @Mock
    private AuthorRepo authorRepo;

    @InjectMocks
    private AuthorService authorService;

    @BeforeEach
    void setUp() {
        // Ensure the inherited baseRepository field in BaseService gets the mocked authorRepo
        ReflectionTestUtils.setField(authorService, "baseRepository", authorRepo);
    }

    @Test
    void findById_WhenAuthorExists_ReturnsAuthor() {
        // 1. Arrange
        Author mockAuthor = new Author();
        mockAuthor.setId(1L);
        mockAuthor.setName("Naguib Mahfouz");
        mockAuthor.setEmail("naguib@example.com");

        when(authorRepo.findById(1L)).thenReturn(Optional.of(mockAuthor));

        // 2. Act
        Author result = authorService.findById(1L);

        // 3. Assert
        assertNotNull(result);
        assertEquals("Naguib Mahfouz", result.getName());
        verify(authorRepo, times(1)).findById(1L);
    }

    @Test
    void findById_WhenAuthorDoesNotExist_ThrowsEntityNotFoundException() {
        // Arrange
        when(authorRepo.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> authorService.findById(99L)
        );
        assertEquals("Record not found with id: 99", exception.getMessage());
        verify(authorRepo, times(1)).findById(99L);
    }
    @Test
    void findByEmail_WhenEmailExists_ReturnsOptionalAuthor() {
        // Arrange
        Author mockAuthor = new Author();
        mockAuthor.setEmail("test@example.com");
        when(authorRepo.findByEmail("test@example.com")).thenReturn(Optional.of(mockAuthor));

        // Act
        Optional<Author> result = Optional.ofNullable(authorService.findByEmail("test@example.com"));

        // Assert
        assertTrue(result.isPresent());
        assertEquals("test@example.com", result.get().getEmail());
    }

    @Test
    public void insert_WhenEmailAlreadyExists_ShouldThrowDuplicateRecordException(){
        Author existingAuthor = new Author();
        existingAuthor.setId(1L);
        existingAuthor.setEmail("naguib@example.com");

        Author newAuthor = new Author();
        newAuthor.setName("Naguib Mahfouz");
        newAuthor.setEmail("naguib@example.com");

        when(authorRepo.findByEmail("naguib@example.com")).thenReturn(Optional.of(existingAuthor));
        assertThrows(DuplicateRecordException.class, () -> authorService.insert(newAuthor));

        verify(authorRepo, never()).save(any());
    }
}