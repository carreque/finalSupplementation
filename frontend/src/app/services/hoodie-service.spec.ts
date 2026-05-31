import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { HoodieService } from './hoodie-service';
import { mockHoodieResponse } from '../mock/mock-data';
import { environment } from '../../environments/environment';

const BASE = `${environment.apiBaseUrl}/hoodie`;

describe('HoodieService', () => {
  let service: HoodieService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [HoodieService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(HoodieService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('getHoodies should send a GET to the base endpoint', () => {
    service.getHoodies().subscribe();
    const req = httpMock.expectOne(BASE);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('getHoodies should return the response data', () => {
    let result: any;
    service.getHoodies().subscribe(data => (result = data));
    httpMock.expectOne(BASE).flush([mockHoodieResponse]);
    expect(result).toEqual([mockHoodieResponse]);
  });

  it('getById should send a GET to the endpoint with the given id', () => {
    service.getById('uuid-3').subscribe();
    const req = httpMock.expectOne(`${BASE}/uuid-3`);
    expect(req.request.method).toBe('GET');
    req.flush(mockHoodieResponse);
  });

  it('getById should return the response data', () => {
    let result: any;
    service.getById('uuid-3').subscribe(data => (result = data));
    httpMock.expectOne(`${BASE}/uuid-3`).flush(mockHoodieResponse);
    expect(result).toEqual(mockHoodieResponse);
  });
});
