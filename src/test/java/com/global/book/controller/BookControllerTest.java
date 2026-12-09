package com.global.book.controller;

import com.global.book.dto.BookDto;
import com.global.book.entity.Book;
import com.global.book.mapper.BookMapper;
import com.global.book.service.AuthorService;
import com.global.book.service.BookService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @MockitoBean
    private AuthorService authorService;

    @MockitoBean
    private BookMapper bookMapper;

    @Test
    void findById_WhenBookExists_Returns200AndBookDto() throws Exception {
        // 1. Arrange
        Book book = new Book();
        book.setId(1L);
        book.setName("Clean Code");

        BookDto bookDto = new BookDto();
        bookDto.setId(1L);
        bookDto.setName("Clean Code");

        when(bookService.findById(1L)).thenReturn(book);
        when(bookMapper.map(book)).thenReturn(bookDto);

        // 2. Act & 3. Assert
        mockMvc.perform(get("/book/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Clean Code"));
    }

    @Test
    void findById_WhenBookNotFound_Returns404() throws Exception {
        // 1. Arrange
        when(bookService.findById(99L))
                .thenThrow(new EntityNotFoundException("Book not found"));

        // 2. Act & 3. Assert
        mockMvc.perform(get("/book/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void insert_WhenValidBookDto_Returns200AndSavedBook() throws Exception {
        // 1. Arrange
        String validJson = """
                {
                    "name": "Effective Java",
                    "price": 250.0,
                    "author": { "id": 1 }
                }
                """;

        Book mappedBook = new Book();
        mappedBook.setName("Effective Java");

        Book savedBook = new Book();
        savedBook.setId(10L);
        savedBook.setName("Effective Java");

        BookDto responseDto = new BookDto();
        responseDto.setId(10L);
        responseDto.setName("Effective Java");

        when(bookMapper.unMap(any(BookDto.class))).thenReturn(mappedBook);
        when(bookService.insert(mappedBook)).thenReturn(savedBook);
        when(bookMapper.map(savedBook)).thenReturn(responseDto);

        // 2. Act & 3. Assert
        mockMvc.perform(post("/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Effective Java"));
    }

    @Test
    void insert_WhenInvalidBookDto_Returns400BadRequest() throws Exception {
        // 1. Arrange: بيانات فاضية عشان تكسر الـ @Valid
        String invalidJson = """
                {
                    "name": "",
                    "price": -10
                }
                """;

        // 2. Act & 3. Assert
        mockMvc.perform(post("/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(bookService, never()).insert(any());
    }

    @Test
    void deleteById_WhenBookExists_Returns204NoContent() throws Exception {
        // 1. Arrange
        doNothing().when(bookService).deleteById(1L);

        // 2. Act & 3. Assert
        mockMvc.perform(delete("/book/1"))
                .andExpect(status().isNoContent());

        verify(bookService, times(1)).deleteById(1L);
    }
}