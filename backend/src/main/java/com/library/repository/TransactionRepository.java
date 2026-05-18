package com.library.repository;

import com.library.entity.Transaction;
import com.library.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("""
        select (count(t) > 0) from Transaction t
        where t.book.id = :bookId
          and t.member.id = :memberId
          and t.status in :statuses
    """)
    boolean existsActiveIssue(
        @Param("bookId") Long bookId,
        @Param("memberId") Long memberId,
        @Param("statuses") List<TransactionStatus> statuses
    );

    Optional<Transaction> findByIdAndStatus(Long id, TransactionStatus status);

    List<Transaction> findAllByOrderByIssuedAtDesc();

    List<Transaction> findAllByStatusAndDueDateBefore(TransactionStatus status, LocalDateTime dueDate);

    long countByBookIdAndStatusIn(Long bookId, List<TransactionStatus> statuses);
}
