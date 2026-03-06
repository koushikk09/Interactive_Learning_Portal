// Purpose: Implements live classes UI, API integration, and realtime room features.
// Author: shivani
import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from './liveclass.tokens';
import {
  PollCreateRequest,
  PollResponse,
  PollVoteRequest
} from '../models/live-class.models';

@Injectable({ providedIn: 'root' })
export class PollApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(API_BASE_URL);
  private readonly endpoint = `${this.baseUrl}/api/polls`;

  create(request: PollCreateRequest): Observable<PollResponse> {
    return this.http.post<PollResponse>(this.endpoint, request);
  }

  vote(pollId: number, request: PollVoteRequest): Observable<PollResponse> {
    return this.http.post<PollResponse>(`${this.endpoint}/${pollId}/vote`, request);
  }

  close(pollId: number): Observable<PollResponse> {
    return this.http.put<PollResponse>(`${this.endpoint}/${pollId}/close`, {});
  }

  getById(pollId: number): Observable<PollResponse> {
    return this.http.get<PollResponse>(`${this.endpoint}/${pollId}`);
  }

  getByLiveClass(liveClassId: number): Observable<PollResponse[]> {
    return this.http.get<PollResponse[]>(`${this.endpoint}/live-class/${liveClassId}`);
  }
}

