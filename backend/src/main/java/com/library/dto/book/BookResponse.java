package com.library.dto.book;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class BookResponse {

    private Long id;
    private String title;
    private String author;
    private String isbn;
    private String category;
    private Integer totalCopies;
    private Integer availableCopies;
    private String shelfLocation;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
