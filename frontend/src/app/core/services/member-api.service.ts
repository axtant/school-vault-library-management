import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { API_BASE_URL } from '../constants/api.constants';
import { Member, MemberRequest } from '../models/member.model';

@Injectable({ providedIn: 'root' })
export class MemberApiService {
  private readonly baseUrl = `${API_BASE_URL}/members`;

  constructor(private readonly http: HttpClient) {}

  list(): Observable<Member[]> {
    return this.http.get<Member[]>(this.baseUrl);
  }

  getById(id: number): Observable<Member> {
    return this.http.get<Member>(`${this.baseUrl}/${id}`);
  }

  create(payload: MemberRequest): Observable<Member> {
    return this.http.post<Member>(this.baseUrl, payload);
  }

  update(id: number, payload: MemberRequest): Observable<Member> {
    return this.http.put<Member>(`${this.baseUrl}/${id}`, payload);
  }

  deactivate(id: number): Observable<Member> {
    return this.http.put<Member>(`${this.baseUrl}/${id}/deactivate`, {});
  }
}
