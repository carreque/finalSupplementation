import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TshirtService } from './tshirt.service';
import { mockTshirtResponse } from '../mock/mock-data';
import { environment } from '../../environments/environment';

const BASE = `${environment.apiBaseUrl}/tshirt`;

describe('TshirtService', () => {
  let service: TshirtService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [TshirtService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(TshirtService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('getTShirts should send a GET to the base endpoint', () => {
    service.getTShirts().subscribe();
    const req = httpMock.expectOne(BASE);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('getTShirts should return the response data', () => {
    let result: any;
    service.getTShirts().subscribe(data => (result = data));
    httpMock.expectOne(BASE).flush([mockTshirtResponse]);
    expect(result).toEqual([mockTshirtResponse]);
  });

  it('getById should send a GET to the endpoint with the given id', () => {
    service.getById('uuid-5').subscribe();
    const req = httpMock.expectOne(`${BASE}/uuid-5`);
    expect(req.request.method).toBe('GET');
    req.flush(mockTshirtResponse);
  });

  it('getById should return the response data', () => {
    let result: any;
    service.getById('uuid-5').subscribe(data => (result = data));
    httpMock.expectOne(`${BASE}/uuid-5`).flush(mockTshirtResponse);
    expect(result).toEqual(mockTshirtResponse);
  });
});
