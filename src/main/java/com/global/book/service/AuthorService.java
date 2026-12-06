package com.global.book.service;

import com.global.book.aspect.LogExecutionTime;
import com.global.book.base.BaseService;
import com.global.book.dto.AuthorSearchDto;
import com.global.book.entity.Author;
import com.global.book.error.DuplicateRecordException;
import com.global.book.error.RecordNotFoundException;
import com.global.book.repository.AuthorRepo;
import com.global.book.spec.AutherSpec;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Log4j2
public class AuthorService extends BaseService<Author, Long> {

    private final AuthorRepo authorRepo;

    @Override
    @Transactional
    @CacheEvict(value = "authors", allEntries = true)
    public Author insert(Author entity) {
        if (entity.getEmail() != null && !entity.getEmail().isBlank()) {
            Optional<Author> existingAuthor = authorRepo.findByEmail(entity.getEmail());
            if (existingAuthor.isPresent()) {
                log.error("Duplicate email found: {}", entity.getEmail());
                throw new DuplicateRecordException("This email is already registered with another author");
            }
        }
        return super.insert(entity);
    }

    @LogExecutionTime
    @Cacheable(value = "authors", key = "#email")
    public Author findByEmail(String email) {
        return authorRepo.findByEmail(email)
                .orElseThrow(() -> new RecordNotFoundException("Author with email " + email + " not found"));
    }

    @Override
    @LogExecutionTime(thresholdMs = 50)
    @Cacheable(value = "authors", key = "#email")
    public List<Author> findAll() {
        return super.findAll();
    }

    @Cacheable(value = "authors", key = "#email")
    public Page<Author> findByAutherSpec(AuthorSearchDto search) {
        Pageable pageable = PageRequest.of(search.getPage(), search.getSize(), Sort.by("id").descending());
        return authorRepo.findAll(AutherSpec.filterBy(search), pageable);
    }

    @Override
    @Cacheable(value = "authors", key = "#id")
    public Author findById(Long id) {
        return super.findById(id);
    }

    @Override
    @CacheEvict(value = "authors", allEntries = true)
    public Author update(Author entity) {
        return super.update(entity);
    }

    @Override
    @CacheEvict(value = "authors", allEntries = true)
    public void deleteById(Long id) {
        super.deleteById(id);
    }
}