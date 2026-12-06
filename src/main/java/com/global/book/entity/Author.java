package com.global.book.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.global.book.base.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.validator.constraints.IpAddress;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "authors")
@SQLDelete(sql = "UPDATE authors SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
@Getter
@Setter
public class Author extends BaseEntity<Long> {

    @Column(name = "email")
    @Email(message = "{validation.constraints.email.message}")
    private String email;

//    @Column(name = "ip_address")
//    @IpAddress
//    private String ipAddress;

    @Formula("(select count(*) from books b where b.author_id = id)")
    private Long bookCount;
    @JsonIgnore
    @OneToMany(mappedBy = "author")
    private List<Book> books = new ArrayList<>();

    @Column(name = "image_path")
    private String imagePath;
}
