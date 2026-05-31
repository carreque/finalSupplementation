import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ProteinService } from './protein.service';
import { mockProteinResponse } from '../mock/mock-data';
import { environment } from '../../environments/environment';

const BASE = `${environment.apiBaseUrl}/protein`;

describe('ProteinService', () => {
  let service: ProteinService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ProteinService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ProteinService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('getAllProteins should send a GET to the base endpoint', () => {
    service.getAllProteins().subscribe();
    const req = httpMock.expectOne(BASE);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('getAllProteins should return the response data', () => {
    let result: any;
    service.getAllProteins().subscribe(data => (result = data));
    httpMock.expectOne(BASE).flush([mockProteinResponse]);
    expect(result).toEqual([mockProteinResponse]);
  });

  it('getById should send a GET to the endpoint with the given id', () => {
    service.getById('uuid-1').subscribe();
    const req = httpMock.expectOne(`${BASE}/uuid-1`);
    expect(req.request.method).toBe('GET');
    req.flush(mockProteinResponse);
  });

  it('getById should return the response data', () => {
    let result: any;
    service.getById('uuid-1').subscribe(data => (result = data));
    httpMock.expectOne(`${BASE}/uuid-1`).flush(mockProteinResponse);
    expect(result).toEqual(mockProteinResponse);
  });
});
