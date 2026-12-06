package com.global.book.mapper;

import com.global.book.dto.BookDto;
import com.global.book.entity.Book;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = {AutherMapper.class})
public interface BookMapper {

    BookDto map(Book entity);

    List<BookDto> map(List<Book> entities);

    Book unMap(BookDto dto);

    @Mapping(target = "author", ignore = true)
    void unMap(BookDto dto, @MappingTarget Book entity);
}