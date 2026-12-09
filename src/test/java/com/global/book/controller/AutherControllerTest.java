package com.global.book.controller;

import tools.jackson.databind.ObjectMapper;
import com.global.book.dto.AutherDto;
import com.global.book.entity.Author;
import com.global.book.mapper.AutherMapper;
import com.global.book.service.AuthorService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AutherController.class)
public class AutherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthorService authorService;

    @MockitoBean
    private AutherMapper autherMapper;

    @Test
    public void getById_WhenAuthorExists_Returns200AndAuthorDto() throws Exception {

        Author author = new Author();
        author.setId(1L);
        author.setName("Naguib Mahfouz");

        AutherDto dto = new AutherDto();
        dto.setId(1L);
        dto.setName("Naguib Mahfouz");

        when(authorService.findById(1L)).thenReturn(author);
        when(autherMapper.map(author)).thenReturn(dto);

        mockMvc.perform(get("/author/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Naguib Mahfouz"));
    }

    @Test
    void getById_WhenAuthorNotFound_Returns404() throws Exception {
        // 1. Arrange
        when(authorService.findById(99L))
                .thenThrow(new EntityNotFoundException("The user not exist"));

        // 2. Act & 3. Assert
        mockMvc.perform(get("/author/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("The user not exist"));
    }

    @Test
    void save_WhenInvalidAuthorDto_Returns400BadRequest() throws Exception {
        // 1. Arrange
        AutherDto invalidDto = new AutherDto();
        invalidDto.setName("");
        invalidDto.setEmail("not-an-email");

        mockMvc.perform(post("/author")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidDto)))
                .andExpect(status().isBadRequest());

        verify(authorService, never()).insert(any());
    }
}
