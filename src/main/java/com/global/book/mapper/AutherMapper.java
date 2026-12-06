package com.global.book.mapper;

import com.global.book.dto.AutherDto;
import com.global.book.entity.Author;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AutherMapper {

    AutherDto map(Author entity);

    List<AutherDto> map(List<Author> entities);

    Author unMap(AutherDto dto);

    void unMap(AutherDto dto, @MappingTarget Author entity);
}
