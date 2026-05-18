import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';

import { ApiError } from '../../core/models/api-error.model';
import { Book, BookRequest } from '../../core/models/book.model';
import { BookApiService } from '../../core/services/book-api.service';

@Component({
  selector: 'app-books',
  templateUrl: './books.component.html'
})
export class BooksComponent implements OnInit {
  books: Book[] = [];
  selectedBook: Book | null = null;
  editingBookId: number | null = null;
  searchTerm = '';
  loading = false;
  submitting = false;
  successMessage = '';
  errorMessage = '';

  readonly form: FormGroup;

  constructor(
    private readonly formBuilder: FormBuilder,
    private readonly bookApi: BookApiService
  ) {
    this.form = this.formBuilder.nonNullable.group({
      title: ['', [Validators.required]],
      author: ['', [Validators.required]],
      isbn: ['', [Validators.required]],
      category: [''],
      totalCopies: [0, [Validators.required, Validators.min(0)]],
      availableCopies: [0, [Validators.min(0)]],
      shelfLocation: ['']
    });
  }

  ngOnInit(): void {
    this.loadBooks();
  }

  loadBooks(): void {
    this.loading = true;
    this.errorMessage = '';

    this.bookApi.list(this.searchTerm.trim() || undefined).subscribe({
      next: (books) => {
        this.books = books;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load books.';
        this.loading = false;
      }
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting = true;
    this.successMessage = '';
    this.errorMessage = '';

    const rawValue = this.form.getRawValue();
    const payload: BookRequest = {
      title: rawValue.title,
      author: rawValue.author,
      isbn: rawValue.isbn,
      category: rawValue.category,
      totalCopies: rawValue.totalCopies,
      availableCopies: rawValue.availableCopies,
      shelfLocation: rawValue.shelfLocation
    };

    const request = this.editingBookId
      ? this.bookApi.update(this.editingBookId, payload)
      : this.bookApi.create(payload);

    request.subscribe({
      next: () => {
        this.successMessage = this.editingBookId ? 'Book updated successfully.' : 'Book created successfully.';
        this.submitting = false;
        this.resetForm();
        this.loadBooks();
      },
      error: (error: { error?: ApiError }) => {
        this.errorMessage = error.error?.message ?? 'Unable to save book.';
        this.submitting = false;
      }
    });
  }

  edit(book: Book): void {
    this.editingBookId = book.id;
    this.selectedBook = book;
    this.form.patchValue({
      title: book.title,
      author: book.author,
      isbn: book.isbn,
      category: book.category ?? '',
      totalCopies: book.totalCopies,
      availableCopies: book.availableCopies,
      shelfLocation: book.shelfLocation ?? ''
    });
  }

  view(book: Book): void {
    this.selectedBook = book;
  }

  remove(book: Book): void {
    if (!confirm(`Delete "${book.title}"?`)) {
      return;
    }

    this.bookApi.delete(book.id).subscribe({
      next: () => {
        this.successMessage = 'Book deleted successfully.';
        if (this.selectedBook?.id === book.id) {
          this.selectedBook = null;
        }
        this.loadBooks();
      },
      error: (error: { error?: ApiError }) => {
        this.errorMessage = error.error?.message ?? 'Unable to delete book.';
      }
    });
  }

  resetForm(): void {
    this.editingBookId = null;
    this.form.reset({
      title: '',
      author: '',
      isbn: '',
      category: '',
      totalCopies: 0,
      availableCopies: 0,
      shelfLocation: ''
    });
  }
}
