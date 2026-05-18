import { Component, OnInit } from '@angular/core';
import { forkJoin } from 'rxjs';

import { BookApiService } from '../../core/services/book-api.service';
import { MemberApiService } from '../../core/services/member-api.service';
import { TransactionApiService } from '../../core/services/transaction-api.service';
import { Transaction } from '../../core/models/transaction.model';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html'
})
export class DashboardComponent implements OnInit {
  loading = false;
  errorMessage = '';
  totalBooks = 0;
  totalMembers = 0;
  activeIssues = 0;
  overdueBooks = 0;
  recentTransactions: Transaction[] = [];

  constructor(
    private readonly bookApi: BookApiService,
    private readonly memberApi: MemberApiService,
    private readonly transactionApi: TransactionApiService
  ) {}

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.loading = true;
    this.errorMessage = '';

    forkJoin({
      books: this.bookApi.list(),
      members: this.memberApi.list(),
      transactions: this.transactionApi.list()
    }).subscribe({
      next: ({ books, members, transactions }) => {
        this.totalBooks = books.length;
        this.totalMembers = members.length;
        this.activeIssues = transactions.filter((item) => item.status === 'ISSUED').length;
        this.overdueBooks = transactions.filter((item) => item.status === 'OVERDUE').length;
        this.recentTransactions = transactions.slice(0, 5);
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load dashboard data.';
        this.loading = false;
      }
    });
  }
}
