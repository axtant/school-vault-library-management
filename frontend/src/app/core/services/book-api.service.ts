import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../constants/api.constants';
import { Book, BookRequest } from '../models/book.model';

@Injectable({ providedIn: 'root' })
export class BookApiService {
  private readonly baseUrl = `${API_BASE_URL}/books`;

  constructor(private readonly http: HttpClient) {}

  list(search?: string): Observable<Book[]> {
    const params = search ? new HttpParams().set('search', search) : undefined;
    return this.http.get<Book[]>(this.baseUrl, { params });
  }

  getById(id: number): Observable<Book> {
    return this.http.get<Book>(`${this.baseUrl}/${id}`);
  }

  create(payload: BookRequest): Observable<Book> {
    return this.http.post<Book>(this.baseUrl, payload);
  }

  update(id: number, payload: BookRequest): Observable<Book> {
    return this.http.put<Book>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
