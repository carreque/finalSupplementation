import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class VitaminService {
  private vitaminEndpoint : string = `${environment.apiBaseUrl}/vitamin`;

  constructor(private http : HttpClient){}

  getVitamins() : Observable<vitamin[]> {
    return this.http.get<vitamin[]>(this.vitaminEndpoint);
  }

  getById(id: string): Observable<vitamin> {
    return this.http.get<vitamin>(`${this.vitaminEndpoint}/${id}`);
  }
}
