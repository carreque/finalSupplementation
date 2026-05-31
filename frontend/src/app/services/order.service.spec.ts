import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { OrderService } from './order.service';
import { OrderTO } from '../models/orderTO';
import { environment } from '../../environments/environment';

const BASE = `${environment.apiBaseUrl}/order`;

const mockOrder: OrderTO = {
  id: 'order-uuid-1',
  cartId: 'cart-uuid-1',
  totalAmount: 90,
  status: 'PAID',
  createdAt: '2026-05-23T10:00:00Z',
  items: [
    { id: 'item-1', itemId: 'prot-1', name: 'Whey Protein', itemType: 'PROTEIN', quantity: 2, unitPrice: 30 },
    { id: 'item-2', itemId: 'hood-1', name: 'Blue Hoodie', itemType: 'HOODIE', quantity: 1, unitPrice: 30 },
  ],
};

describe('OrderService', () => {
  let service: OrderService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [OrderService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(OrderService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('getAllOrders should send a GET to the base endpoint', () => {
    service.getAllOrders().subscribe();
    const req = httpMock.expectOne(BASE);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('getAllOrders should return the response data', () => {
    let result: OrderTO[] | undefined;
    service.getAllOrders().subscribe(data => (result = data));
    httpMock.expectOne(BASE).flush([mockOrder]);
    expect(result).toEqual([mockOrder]);
  });

  it('getOrder should send a GET to the endpoint with the given id', () => {
    service.getOrder('order-uuid-1').subscribe();
    const req = httpMock.expectOne(`${BASE}/order-uuid-1`);
    expect(req.request.method).toBe('GET');
    req.flush(mockOrder);
  });

  it('getOrder should return the response data', () => {
    let result: OrderTO | undefined;
    service.getOrder('order-uuid-1').subscribe(data => (result = data));
    httpMock.expectOne(`${BASE}/order-uuid-1`).flush(mockOrder);
    expect(result).toEqual(mockOrder);
  });
});
