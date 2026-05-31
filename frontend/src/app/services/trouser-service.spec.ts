import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TrouserService } from './trouser.service';
import { mockTrouserResponse } from '../mock/mock-data';
import { environment } from '../../environments/environment';

const BASE = `${environment.apiBaseUrl}/trouser`;

describe('TrouserService', () => {
  let service: TrouserService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [TrouserService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(TrouserService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('getTrousers should send a GET to the base endpoint', () => {
    service.getTrousers().subscribe();
    const req = httpMock.expectOne(BASE);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('getTrousers should return the response data', () => {
    let result: any;
    service.getTrousers().subscribe(data => (result = data));
    httpMock.expectOne(BASE).flush([mockTrouserResponse]);
    expect(result).toEqual([mockTrouserResponse]);
  });

  it('getById should send a GET to the endpoint with the given id', () => {
    service.getById('uuid-4').subscribe();
    const req = httpMock.expectOne(`${BASE}/uuid-4`);
    expect(req.request.method).toBe('GET');
    req.flush(mockTrouserResponse);
  });

  it('getById should return the response data', () => {
    let result: any;
    service.getById('uuid-4').subscribe(data => (result = data));
    httpMock.expectOne(`${BASE}/uuid-4`).flush(mockTrouserResponse);
    expect(result).toEqual(mockTrouserResponse);
  });
});
