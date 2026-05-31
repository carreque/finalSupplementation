import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { VitaminService } from './vitamin.service';
import { mockVitaminResponse } from '../mock/mock-data';
import { environment } from '../../environments/environment';

const BASE = `${environment.apiBaseUrl}/vitamin`;

describe('VitaminService', () => {
  let service: VitaminService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [VitaminService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(VitaminService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('getVitamins should send a GET to the base endpoint', () => {
    service.getVitamins().subscribe();
    const req = httpMock.expectOne(BASE);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('getVitamins should return the response data', () => {
    let result: any;
    service.getVitamins().subscribe(data => (result = data));
    httpMock.expectOne(BASE).flush([mockVitaminResponse]);
    expect(result).toEqual([mockVitaminResponse]);
  });

  it('getById should send a GET to the endpoint with the given id', () => {
    service.getById('uuid-2').subscribe();
    const req = httpMock.expectOne(`${BASE}/uuid-2`);
    expect(req.request.method).toBe('GET');
    req.flush(mockVitaminResponse);
  });

  it('getById should return the response data', () => {
    let result: any;
    service.getById('uuid-2').subscribe(data => (result = data));
    httpMock.expectOne(`${BASE}/uuid-2`).flush(mockVitaminResponse);
    expect(result).toEqual(mockVitaminResponse);
  });
});
