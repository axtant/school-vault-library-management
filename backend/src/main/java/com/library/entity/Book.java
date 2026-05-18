package com.library.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "books", indexes = {
    @Index(name = "idx_book_title", columnList = "title"),
    @Index(name = "idx_book_isbn", columnList = "isbn"),
    @Index(name = "idx_book_author", columnList = "author")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @NotBlank
    @Column(nullable = false)
    private String author;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String isbn;

    private String category;

    @Min(0)
    @Column(name = "total_copies", nullable = false)
    private Integer totalCopies;

    @Min(0)
    @Column(name = "available_copies", nullable = false)
    private Integer availableCopies;

    @Column(name = "shelf_location")
    private String shelfLocation;

    @Column(name = "is_deleted")
    @Builder.Default
    private Boolean isDeleted = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (totalCopies == null) totalCopies = 0;
        if (availableCopies == null) availableCopies = 0;
        if (isDeleted == null) isDeleted = false;
        validateCopyCounts();
    }

    @PreUpdate
    public void preUpdate() {
        validateCopyCounts();
    }

    private void validateCopyCounts() {
        if (totalCopies < 0 || availableCopies < 0) {
            throw new IllegalStateException("Copy counts cannot be negative.");
        }
        if (availableCopies > totalCopies) {
            throw new IllegalStateException("Available copies cannot exceed total copies.");
        }
    }
}
