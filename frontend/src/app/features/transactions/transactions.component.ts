import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';

import { Book } from '../../core/models/book.model';
import { Member } from '../../core/models/member.model';
import { Transaction } from '../../core/models/transaction.model';
import { ApiError } from '../../core/models/api-error.model';
import { BookApiService } from '../../core/services/book-api.service';
import { MemberApiService } from '../../core/services/member-api.service';
import { TransactionApiService } from '../../core/services/transaction-api.service';

@Component({
  selector: 'app-transactions',
  templateUrl: './transactions.component.html'
})
export class TransactionsComponent implements OnInit {
  books: Book[] = [];
  members: Member[] = [];
  transactions: Transaction[] = [];
  loading = false;
  submitting = false;
  successMessage = '';
  errorMessage = '';
  validationMessages: string[] = [];

  readonly issueForm: FormGroup;

  constructor(
    private readonly formBuilder: FormBuilder,
    private readonly bookApi: BookApiService,
    private readonly memberApi: MemberApiService,
    private readonly transactionApi: TransactionApiService
  ) {
    this.issueForm = this.formBuilder.group({
      bookId: [null as number | null, [Validators.required]],
      memberId: [null as number | null, [Validators.required]],
      dueDate: ['', [Validators.required]]
    });
  }

  ngOnInit(): void {
    this.loadPage();
  }

  loadPage(): void {
    this.loading = true;
    this.errorMessage = '';
    this.validationMessages = [];

    this.bookApi.list().subscribe({
      next: (books) => {
        this.books = books;
        this.memberApi.list().subscribe({
          next: (members) => {
            this.members = members;
            this.loadTransactions();
          },
          error: () => {
            this.errorMessage = 'Unable to load members.';
            this.loading = false;
          }
        });
      },
      error: () => {
        this.errorMessage = 'Unable to load books.';
        this.loading = false;
      }
    });
  }

  loadTransactions(): void {
    this.transactionApi.list().subscribe({
      next: (transactions) => {
        this.transactions = transactions;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load transactions.';
        this.loading = false;
      }
    });
  }

  issueBook(): void {
    if (this.issueForm.invalid) {
      this.issueForm.markAllAsTouched();
      this.validationMessages = [];
      return;
    }

    this.submitting = true;
    this.successMessage = '';
    this.errorMessage = '';
    this.validationMessages = [];

    const rawValue = this.issueForm.getRawValue();
    if (rawValue.bookId === null || rawValue.memberId === null) {
      this.errorMessage = 'Please select both a book and a member.';
      this.submitting = false;
      return;
    }

    this.transactionApi.issue({
      bookId: rawValue.bookId,
      memberId: rawValue.memberId,
      dueDate: rawValue.dueDate ?? ''
    }).subscribe({
      next: () => {
        this.successMessage = 'Book issued successfully.';
        this.submitting = false;
        this.validationMessages = [];
        this.issueForm.reset({
          bookId: null,
          memberId: null,
          dueDate: ''
        });
        this.loadPage();
      },
      error: (error: { error?: ApiError }) => {
        this.errorMessage = error.error?.message ?? 'Unable to issue book.';
        this.validationMessages = error.error?.validationErrors
          ? Object.entries(error.error.validationErrors).map(([field, message]) => `${field}: ${message}`)
          : [];
        this.submitting = false;
      }
    });
  }

  returnBook(transaction: Transaction): void {
    this.transactionApi.returnBook(transaction.id).subscribe({
      next: () => {
        this.successMessage = 'Book returned successfully.';
        this.validationMessages = [];
        this.loadPage();
      },
      error: (error: { error?: ApiError }) => {
        this.errorMessage = error.error?.message ?? 'Unable to return book.';
        this.validationMessages = error.error?.validationErrors
          ? Object.entries(error.error.validationErrors).map(([field, message]) => `${field}: ${message}`)
          : [];
      }
    });
  }

  markOverdue(): void {
    this.transactionApi.markOverdue().subscribe({
      next: (response) => {
        this.successMessage = `${response.updatedCount} transaction(s) marked overdue.`;
        this.validationMessages = [];
        this.loadTransactions();
      },
      error: () => {
        this.errorMessage = 'Unable to mark overdue transactions.';
        this.validationMessages = [];
      }
    });
  }

  getAvailableBooks(): Book[] {
    return this.books.filter((book) => book.availableCopies > 0);
  }
}
