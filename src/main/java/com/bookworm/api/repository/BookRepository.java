package com.bookworm.api.repository;

import com.bookworm.api.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BookRepository
        extends JpaRepository<Book, String>,
                JpaSpecificationExecutor<Book> {

    Page<Book> findByCategoryId(String categoryId, Pageable pageable);

    Page<Book> findByAuthorId(String authorId, Pageable pageable);
}