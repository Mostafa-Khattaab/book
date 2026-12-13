package com.global.book.mapper;

import com.global.book.dto.RegisterRequestDto;
import com.global.book.entity.AppUser;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuthMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    AppUser unMap(RegisterRequestDto dto);
}