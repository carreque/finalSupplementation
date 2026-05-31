import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class TshirtService {
  private tshirtEndpoint : string = `${environment.apiBaseUrl}/tshirt`;

  constructor(private http : HttpClient){}

  getTShirts() : Observable<tShirt[]> {
    return this.http.get<tShirt[]>(this.tshirtEndpoint);
  }

  getById(id: string): Observable<tShirt> {
    return this.http.get<tShirt>(`${this.tshirtEndpoint}/${id}`);
  }
}
