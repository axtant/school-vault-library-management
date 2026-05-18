package com.library.service;

import com.library.dto.book.BookRequest;
import com.library.dto.book.BookResponse;
import com.library.entity.Book;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.BookRepository;
import com.library.repository.TransactionRepository;
import com.library.entity.TransactionStatus;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public BookResponse create(BookRequest request) {
        validateBookCopies(request);
        if (bookRepository.existsByIsbnAndIsDeletedFalse(request.getIsbn())) {
            throw new BusinessException("A book with this ISBN already exists.");
        }

        Book book = Book.builder()
            .title(request.getTitle())
            .author(request.getAuthor())
            .isbn(request.getIsbn())
            .category(request.getCategory())
            .totalCopies(request.getTotalCopies())
            .availableCopies(resolveAvailableCopies(request))
            .shelfLocation(request.getShelfLocation())
            .build();

        return toResponse(bookRepository.save(book));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        validateBookCopies(request);
        Book book = getActiveBook(id);
        long issuedCopies = getOpenIssueCount(id);
        if (bookRepository.existsByIsbnAndIdNotAndIsDeletedFalse(request.getIsbn(), id)) {
            throw new BusinessException("A book with this ISBN already exists.");
        }
        if (request.getTotalCopies() < issuedCopies) {
            throw new BusinessException("Total copies cannot be less than currently issued copies.");
        }
        if (request.getAvailableCopies() != null && request.getAvailableCopies() > request.getTotalCopies()) {
            throw new BusinessException("Available copies cannot exceed total copies.");
        }
        if (request.getAvailableCopies() != null && request.getAvailableCopies() > request.getTotalCopies() - issuedCopies) {
            throw new BusinessException("Available copies cannot exceed the remaining non-issued copies.");
        }

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setCategory(request.getCategory());
        book.setTotalCopies(request.getTotalCopies());
        book.setAvailableCopies(resolveAvailableCopies(request, issuedCopies));
        book.setShelfLocation(request.getShelfLocation());

        return toResponse(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        Book book = getActiveBook(id);
        if (getOpenIssueCount(id) > 0) {
            throw new BusinessException("Cannot delete a book that still has active issues.");
        }
        book.setIsDeleted(true);
        bookRepository.save(book);
    }

    @Transactional(readOnly = true)
    public BookResponse getById(Long id) {
        return toResponse(getActiveBook(id));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> list(String search) {
        if (!StringUtils.hasText(search)) {
            return bookRepository.findAllByIsDeletedFalseOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
        }

        Specification<Book> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isFalse(root.get("isDeleted")));
            String term = "%" + search.trim().toLowerCase() + "%";
            predicates.add(cb.or(
                cb.like(cb.lower(root.get("title")), term),
                cb.like(cb.lower(root.get("author")), term),
                cb.like(cb.lower(root.get("isbn")), term),
                cb.like(cb.lower(root.get("category")), term)
            ));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return bookRepository.findAll(spec).stream()
            .map(this::toResponse)
            .toList();
    }

    public Book getActiveBook(Long id) {
        return bookRepository.findByIdAndIsDeletedFalse(id)
            .orElseThrow(() -> new ResourceNotFoundException("Book not found."));
    }

    private void validateBookCopies(BookRequest request) {
        if (request.getTotalCopies() == null) {
            throw new BusinessException("Total copies is required.");
        }
        if (request.getAvailableCopies() != null && request.getAvailableCopies() > request.getTotalCopies()) {
            throw new BusinessException("Available copies cannot exceed total copies.");
        }
    }

    private Integer resolveAvailableCopies(BookRequest request) {
        return resolveAvailableCopies(request, 0);
    }

    private Integer resolveAvailableCopies(BookRequest request, long issuedCopies) {
        return request.getAvailableCopies() != null
            ? request.getAvailableCopies()
            : (int) (request.getTotalCopies() - issuedCopies);
    }

    private long getOpenIssueCount(Long bookId) {
        return transactionRepository.countByBookIdAndStatusIn(
            bookId,
            List.of(TransactionStatus.ISSUED, TransactionStatus.OVERDUE)
        );
    }

    private BookResponse toResponse(Book book) {
        return BookResponse.builder()
            .id(book.getId())
            .title(book.getTitle())
            .author(book.getAuthor())
            .isbn(book.getIsbn())
            .category(book.getCategory())
            .totalCopies(book.getTotalCopies())
            .availableCopies(book.getAvailableCopies())
            .shelfLocation(book.getShelfLocation())
            .createdAt(book.getCreatedAt())
            .updatedAt(book.getUpdatedAt())
            .build();
    }
}
