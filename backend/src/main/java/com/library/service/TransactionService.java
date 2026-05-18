package com.library.service;

import com.library.dto.transaction.IssueBookRequest;
import com.library.dto.transaction.TransactionResponse;
import com.library.entity.Book;
import com.library.entity.Member;
import com.library.entity.MemberStatus;
import com.library.entity.Transaction;
import com.library.entity.TransactionStatus;
import com.library.exception.BusinessException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final BookService bookService;
    private final MemberService memberService;

    @Transactional
    public TransactionResponse issueBook(IssueBookRequest request) {
        Book book = bookService.getActiveBook(request.getBookId());
        Member member = memberService.getMember(request.getMemberId());

        if (book.getAvailableCopies() <= 0) {
            throw new BusinessException("Book is not available for issue.");
        }
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BusinessException("Only active members can issue books.");
        }
        if (transactionRepository.existsActiveIssue(
            book.getId(),
            member.getId(),
            List.of(TransactionStatus.ISSUED, TransactionStatus.OVERDUE)
        )) {
            throw new BusinessException("This member already has this book issued.");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);

        Transaction transaction = Transaction.builder()
            .book(book)
            .member(member)
            .dueDate(request.getDueDate())
            .status(TransactionStatus.ISSUED)
            .build();

        return toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse returnBook(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
            .orElseThrow(() -> new ResourceNotFoundException("Transaction not found."));

        if (transaction.getStatus() == TransactionStatus.RETURNED) {
            throw new BusinessException("This transaction is already returned.");
        }
        if (transaction.getReturnedAt() != null) {
            throw new BusinessException("Duplicate return is not allowed.");
        }

        Book book = transaction.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);

        transaction.setReturnedAt(LocalDateTime.now());
        transaction.setStatus(TransactionStatus.RETURNED);

        return toResponse(transactionRepository.save(transaction));
    }

    @Transactional
    public int markOverdueTransactions() {
        List<Transaction> overdueTransactions = transactionRepository
            .findAllByStatusAndDueDateBefore(TransactionStatus.ISSUED, LocalDateTime.now());

        overdueTransactions.forEach(transaction -> transaction.setStatus(TransactionStatus.OVERDUE));
        transactionRepository.saveAll(overdueTransactions);
        return overdueTransactions.size();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> list() {
        return transactionRepository.findAllByOrderByIssuedAtDesc().stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public TransactionResponse getById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Transaction not found."));
        return toResponse(transaction);
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return TransactionResponse.builder()
            .id(transaction.getId())
            .bookId(transaction.getBook().getId())
            .bookTitle(transaction.getBook().getTitle())
            .memberId(transaction.getMember().getId())
            .memberName(transaction.getMember().getName())
            .issuedAt(transaction.getIssuedAt())
            .dueDate(transaction.getDueDate())
            .returnedAt(transaction.getReturnedAt())
            .status(transaction.getStatus())
            .build();
    }
}
