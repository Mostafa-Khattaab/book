package com.global.book.spec;
import com.global.book.dto.AuthorSearchDto;
import com.global.book.entity.Author;
import com.global.book.entity.Book;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class AutherSpec {

    public static Specification<Author> filterBy(AuthorSearchDto search) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 1. Filter by author name (case-insensitive partial match)
            if (StringUtils.hasText(search.getName())) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + search.getName().toLowerCase() + "%"));
            }

            // 2. Filter by email (case-insensitive partial match)
            if (StringUtils.hasText(search.getEmail())) {
                predicates.add(cb.like(cb.lower(root.get("email")), "%" + search.getEmail().toLowerCase() + "%"));
            }

            // 3. Filter by book name via inner join on the 'books' relationship
            if (StringUtils.hasText(search.getBookName())) {
                Join<Author, Book> bookJoin = root.join("books", JoinType.INNER);
                predicates.add(cb.like(cb.lower(bookJoin.get("name")), "%" + search.getBookName().toLowerCase() + "%"));
                query.distinct(true);
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}