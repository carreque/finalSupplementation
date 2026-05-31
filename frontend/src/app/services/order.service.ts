import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { OrderTO } from '../models/orderTO';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class OrderService {
  private readonly BASE_URL = `${environment.apiBaseUrl}/order`;

  constructor(private http: HttpClient) {}

  getAllOrders(): Observable<OrderTO[]> {
    return this.http.get<OrderTO[]>(this.BASE_URL);
  }

  getOrder(id: string): Observable<OrderTO> {
    return this.http.get<OrderTO>(`${this.BASE_URL}/${id}`);
  }
}
