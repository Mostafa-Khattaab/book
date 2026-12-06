package com.global.book.dto;

import com.global.book.base.BaseDto;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BookDto extends BaseDto<Long> {

    @NotBlank(message = "Book name is required")
    private String name;

    @Min(0)
    @Max(5000)
    private double price;

    @NotNull
    private AutherDto author;
}