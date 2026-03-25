import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  TestFeedbackRequest,
  CourseFeedbackRequest,
  ApplicationFeedbackRequest,
  FeedbackSubmitResponse
} from '../models/feedback';

@Injectable({ providedIn: 'root' })
export class FeedbackService {

 private base = 'http://localhost:8080/api/feedback';

  constructor(private http: HttpClient) {}

  // ── 1. Test Feedback ────────────────────────────────────────────────────────
  // POST /api/feedback/test/{testId}
  // Body: { rating, description? }
  submitTestFeedback(
    testId: number,
    body: TestFeedbackRequest
  ): Observable<FeedbackSubmitResponse> {
    return this.http.post<FeedbackSubmitResponse>(
      `${this.base}/test/${testId}`,
      body
    );
  }

  // ── 2. Course Feedback ──────────────────────────────────────────────────────
  // POST /api/feedback/course/{courseId}
  // Body: { rating, description? }
  submitCourseFeedback(
    courseId: number,
    body: CourseFeedbackRequest
  ): Observable<FeedbackSubmitResponse> {
    return this.http.post<FeedbackSubmitResponse>(
      `${this.base}/course/${courseId}`,
      body
    );
  }

  // ── 3. Application Feedback ─────────────────────────────────────────────────
  // POST /api/feedback/application
  // multipart/form-data: part "data" = ApplicationFeedbackRequest JSON, part "files" = optional files
  submitApplicationFeedback(
    body: ApplicationFeedbackRequest,
    files?: File[]
  ): Observable<FeedbackSubmitResponse> {
    const form = new FormData();

    // The backend reads @RequestPart("data") as JSON, so we send it as a Blob
    form.append(
      'data',
      new Blob([JSON.stringify(body)], { type: 'application/json' })
    );

    if (files && files.length) {
      files.forEach(f => form.append('files', f, f.name));
    }

    return this.http.post<FeedbackSubmitResponse>(
      `${this.base}/application`,
      form
    );
  }
}