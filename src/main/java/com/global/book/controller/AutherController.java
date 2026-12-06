package com.global.book.controller;


import com.global.book.dto.AutherDto;
import com.global.book.dto.AuthorSearchDto;
import com.global.book.entity.Author;
import com.global.book.mapper.AutherMapper;
import com.global.book.service.AuthorService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/author")
@AllArgsConstructor
public class AutherController {

    private AuthorService authorService;
    private final AutherMapper autherMapper;

    @GetMapping("/{id}")
    public ResponseEntity<AutherDto> getById(@PathVariable Long id) {
        Author author = authorService.findById(id);
        return ResponseEntity.ok(autherMapper.map(author));
    }

    @GetMapping("/email")
    public ResponseEntity<AutherDto> findByEmail(@RequestParam String email) {
        Author author = authorService.findByEmail(email);
        return ResponseEntity.ok(autherMapper.map(author));
    }

    @GetMapping
    public ResponseEntity<List<AutherDto>> findAll() {
        return ResponseEntity.ok(autherMapper.map(authorService.findAll()));
    }

    @PostMapping
    public ResponseEntity<AutherDto> save(@RequestBody @Valid AutherDto dto) {
        Author author = autherMapper.unMap(dto);
        Author savedAuthor = authorService.insert(author);
        return ResponseEntity.ok(autherMapper.map(savedAuthor));
    }

    @PutMapping
    public ResponseEntity<AutherDto> update(@RequestBody @Valid AutherDto dto) {
        Author entity = authorService.findById(dto.getId());
        autherMapper.unMap(dto, entity);
        Author updatedEntity = authorService.update(entity);
        return ResponseEntity.ok(autherMapper.map(updatedEntity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        authorService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/spec")
    public ResponseEntity<Page<AutherDto>> findByAutherSpec(@RequestBody AuthorSearchDto search) {
        Page<AutherDto> result = authorService.findByAutherSpec(search)
                .map(autherMapper::map);
        return ResponseEntity.ok(result);
    }


}
