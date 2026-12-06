package com.global.book.base;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BaseDto<ID> {
   private ID id;

   private String statusCode;

   private boolean deleted;
}