package com.global.book.dto;

import com.global.book.base.BaseDto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AutherDto extends BaseDto<Long> {

    @NotBlank(message = "Author name is required")
    private String name;

    @Email(message = "{validation.constraints.email.message}")
    private String email;

    private Long bookCount;

    private String imagePath;
}