package com.global.book.base;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Transactional(readOnly = true)
public class BaseService<T extends BaseEntity<ID>, ID extends Number> {

    @Autowired
    protected BaseRepository<T, ID> baseRepository;

    public T findById(ID id) {
        return baseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Record not found with id: " + id));
    }

    public List<T> findAll() {
        return baseRepository.findAll();
    }

    @Transactional
    public T insert(T entity) {
        if (entity.getId() != null) {
            throw new IllegalArgumentException("New entity cannot already have an ID");
        }
        return baseRepository.save(entity);
    }

    @Transactional
    public List<T> insertAll(List<T> entities) {
        return baseRepository.saveAll(entities);
    }

    @Transactional
    public T update(T entity) {
        if (entity.getId() == null || !baseRepository.existsById(entity.getId())) {
            throw new EntityNotFoundException("Cannot update non-existing record with id: " + entity.getId());
        }
        return baseRepository.save(entity);
    }

    @Transactional
    public void deleteById(ID id) {
        if (!baseRepository.existsById(id)) {
            throw new EntityNotFoundException("Cannot delete non-existing record with id: " + id);
        }
        baseRepository.deleteById(id);
    }
}