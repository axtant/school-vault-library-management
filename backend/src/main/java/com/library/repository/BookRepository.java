package com.library.repository;

import com.library.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    Optional<Book> findByIdAndIsDeletedFalse(Long id);

    boolean existsByIsbnAndIsDeletedFalse(String isbn);

    boolean existsByIsbnAndIdNotAndIsDeletedFalse(String isbn, Long id);

    List<Book> findAllByIsDeletedFalseOrderByCreatedAtDesc();
}
