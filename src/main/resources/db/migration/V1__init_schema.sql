CREATE TABLE authors (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         name VARCHAR(255) NOT NULL,
                         email VARCHAR(255),
                         ip_address VARCHAR(255),
                         image_path VARCHAR(255)
);

CREATE TABLE books (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       name VARCHAR(255) NOT NULL,
                       price DOUBLE NOT NULL,
                       author_id BIGINT NOT NULL,
                       CONSTRAINT fk_book_author FOREIGN KEY (author_id) REFERENCES authors(id)
);