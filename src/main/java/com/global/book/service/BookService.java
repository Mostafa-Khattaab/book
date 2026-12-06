package com.global.book.service;

import com.global.book.base.BaseService;
import com.global.book.entity.Author;
import com.global.book.entity.Book;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookService extends BaseService<Book, Long> {

    private final AuthorService authorService;

    @Override
    @Transactional
    public Book insert(Book entity) {
        if (entity.getAuthor() != null && entity.getAuthor().getId() != null) {
            Author author = authorService.findById(entity.getAuthor().getId());
            entity.setAuthor(author);
        }
        return super.insert(entity);
    }

    @Override
    @Transactional
    public Book update(Book entity) {
        if (entity.getAuthor() != null && entity.getAuthor().getId() != null) {
            Author author = authorService.findById(entity.getAuthor().getId());
            entity.setAuthor(author);
        }
        return super.update(entity);
    }
}