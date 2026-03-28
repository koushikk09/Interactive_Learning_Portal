import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  ParentFeedbackPayload,
  FeedbackSubmitResponse,
} from '../models/feedback';

@Injectable({
  providedIn: 'root',
})
export class FeedbackService {
  private readonly baseUrl = 'http://localhost:8080/api/feedback';

  constructor(private http: HttpClient) {}

  /**
   * POST /api/feedback/parent
   *
   * Sends the payload as the JSON `data` part of a multipart/form-data request.
   * Optional files are appended under the `files` part.
   *
   * The Authorization header is added automatically by authInterceptor via
   * the JWT stored in sessionStorage — never passed here manually.
   */
  submitParentFeedback(
    payload: ParentFeedbackPayload,
    files: File[] = []
  ): Observable<FeedbackSubmitResponse> {
    const formData = new FormData();

    // Backend expects the JSON as a part named "data" with Content-Type application/json
    const jsonBlob = new Blob([JSON.stringify(payload)], {
      type: 'application/json',
    });
    formData.append('data', jsonBlob);

    // Optional file attachments
    files.forEach((file) => formData.append('files', file));

    return this.http.post<FeedbackSubmitResponse>(
      `${this.baseUrl}/parent`,
      formData
      // Do NOT set Content-Type — browser sets it automatically with boundary
    );
  }
}