package com.global.book.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthorSearchDto {
    private String name;
    private String email;
    private String bookName;

    private int page = 0;
    private int size = 10;
}
