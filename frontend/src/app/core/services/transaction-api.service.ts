import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../constants/api.constants';
import { IssueBookRequest, Transaction } from '../models/transaction.model';

@Injectable({ providedIn: 'root' })
export class TransactionApiService {
  private readonly baseUrl = `${API_BASE_URL}/transactions`;

  constructor(private readonly http: HttpClient) {}

  list(): Observable<Transaction[]> {
    return this.http.get<Transaction[]>(this.baseUrl);
  }

  issue(payload: IssueBookRequest): Observable<Transaction> {
    return this.http.post<Transaction>(`${this.baseUrl}/issue`, payload);
  }

  returnBook(id: number): Observable<Transaction> {
    return this.http.post<Transaction>(`${this.baseUrl}/${id}/return`, {});
  }

  markOverdue(): Observable<{ updatedCount: number }> {
    return this.http.post<{ updatedCount: number }>(`${this.baseUrl}/mark-overdue`, {});
  }
}
