import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class ProteinService {

  private proteinEndpoint : string = `${environment.apiBaseUrl}/protein`;

  constructor(private http: HttpClient){}

  getAllProteins() : Observable<protein[]> {
    return this.http.get<protein[]>(this.proteinEndpoint);
  }

  getById(id: string): Observable<protein> {
    return this.http.get<protein>(`${this.proteinEndpoint}/${id}`);
  }
}
