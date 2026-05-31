import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class TrouserService {
  private trouserEndpoint : string = `${environment.apiBaseUrl}/trouser`;

  constructor(private http : HttpClient){}

  getTrousers() : Observable<trouser[]> {
    return this.http.get<trouser[]>(this.trouserEndpoint);
  }

  getById(id: string): Observable<trouser> {
    return this.http.get<trouser>(`${this.trouserEndpoint}/${id}`);
  }
}
