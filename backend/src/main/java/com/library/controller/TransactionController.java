package com.library.controller;

import com.library.dto.transaction.IssueBookRequest;
import com.library.dto.transaction.TransactionResponse;
import com.library.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/issue")
    @ResponseStatus(CREATED)
    public TransactionResponse issueBook(@Valid @RequestBody IssueBookRequest request) {
        return transactionService.issueBook(request);
    }

    @PostMapping("/{id}/return")
    public TransactionResponse returnBook(@PathVariable Long id) {
        return transactionService.returnBook(id);
    }

    @PostMapping("/mark-overdue")
    public Map<String, Integer> markOverdue() {
        return Map.of("updatedCount", transactionService.markOverdueTransactions());
    }

    @GetMapping("/{id}")
    public TransactionResponse getById(@PathVariable Long id) {
        return transactionService.getById(id);
    }

    @GetMapping
    public List<TransactionResponse> list() {
        return transactionService.list();
    }
}
