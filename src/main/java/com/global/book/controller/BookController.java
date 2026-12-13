package com.global.book.controller;
import com.global.book.dto.AutherDto;
import com.global.book.dto.BookDto;
import com.global.book.entity.Author;
import com.global.book.entity.Book;
import com.global.book.mapper.BookMapper;
import com.global.book.service.AuthorService;
import com.global.book.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/book")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final AuthorService authorService;
    private final BookMapper bookMapper;

    @GetMapping("/{id}")
    public ResponseEntity<BookDto> findById(@PathVariable Long id) {
        Book book = bookService.findById(id);
        return ResponseEntity.ok(bookMapper.map(book));
    }

    @GetMapping
    public ResponseEntity<List<BookDto>> findAll() {
        List<Book> books = bookService.findAll();
        return ResponseEntity.ok(bookMapper.map(books));
    }

    @PostMapping
    public ResponseEntity<BookDto> insert(@RequestBody @Valid BookDto dto) {
        Book book = bookMapper.unMap(dto);
        return ResponseEntity.ok(bookMapper.map(bookService.insert(book)));
    }

    @PutMapping
    public ResponseEntity<BookDto> update(@RequestBody @Valid BookDto dto) {
        Book existingBook = bookService.findById(dto.getId());
        bookMapper.unMap(dto, existingBook);
        if (dto.getAuthor() != null && dto.getAuthor().getId() != null) {
            Author author = new Author();
            author.setId(dto.getAuthor().getId());
            existingBook.setAuthor(author);
        }
        return ResponseEntity.ok(bookMapper.map(bookService.update(existingBook)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        bookService.deleteById(id);
        return ResponseEntity.noContent().build();
    }


//    @DeleteMapping("/auther/{id}")
//    public ResponseEntity<?> deleteByAutherId(@PathVariable Long id) {
//
//        return ResponseEntity.ok(bookService.deleteByAutherId(id));
//    }

}