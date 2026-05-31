import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { FeedbackRequest, FeedbackResponse } from '../models/feedback';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class FeedbackService {
  private itemsEndpoint: string = `${environment.apiBaseUrl}/items`;

  constructor(private http: HttpClient) {}

  private feedbackUrl(itemId: string): string {
    return `${this.itemsEndpoint}/${itemId}/feedback`;
  }

  getByItem(itemId: string): Observable<FeedbackResponse[]> {
    return this.http.get<FeedbackResponse[]>(this.feedbackUrl(itemId));
  }

  save(itemId: string, feedback: FeedbackRequest): Observable<void> {
    return this.http.post<void>(this.feedbackUrl(itemId), feedback);
  }
}
