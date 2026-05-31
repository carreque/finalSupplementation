import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class HoodieService {

  private hoodieEndpoint : string = `${environment.apiBaseUrl}/hoodie`;

  constructor(private http : HttpClient){}

  getHoodies() : Observable<hoodie[]> {
    return this.http.get<hoodie[]>(this.hoodieEndpoint);
  }

  getById(id: string): Observable<hoodie> {
    return this.http.get<hoodie>(`${this.hoodieEndpoint}/${id}`);
  }
}
