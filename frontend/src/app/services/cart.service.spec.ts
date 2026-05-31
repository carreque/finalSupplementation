import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { CartService } from './cart.service';
import { mockProteinResponse, mockHoodieResponse } from '../mock/mock-data';
import { CartTO } from '../models/cartTO';
import { environment } from '../../environments/environment';

const BASE = `${environment.apiBaseUrl}/cart`;
const CART_ID = 'cart-uuid-1';
const ITEM_ID = 'item-uuid-1';

const mockCartTO: CartTO = {
  id: CART_ID,
  items: [{ id: ITEM_ID, itemId: mockProteinResponse.id, itemType: 'PROTEIN', quantity: 1 }],
};

const emptyCartTO: CartTO = { id: CART_ID, items: [] };

describe('CartService', () => {
  let service: CartService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [CartService, provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(CartService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  // --- initial state ---

  it('should start with an empty cart', () => {
    expect(service.cartItems()).toEqual([]);
  });

  it('should have itemCount of 0 initially', () => {
    expect(service.itemCount()).toBe(0);
  });

  it('should have total of 0 initially', () => {
    expect(service.total()).toBe(0);
  });

  it('should have no cartId initially', () => {
    expect(service.cartId()).toBeNull();
  });

  // --- addItem: new cart creation ---

  it('should POST /cart when no cart exists yet', () => {
    service.addItem(mockProteinResponse, 'protein', 1).subscribe();

    const createReq = httpMock.expectOne(BASE);
    expect(createReq.request.method).toBe('POST');
    createReq.flush({ id: CART_ID, items: [] });

    const addReq = httpMock.expectOne(`${BASE}/${CART_ID}/items`);
    addReq.flush(null);

    const syncReq = httpMock.expectOne(`${BASE}/${CART_ID}`);
    syncReq.flush(mockCartTO);
  });

  it('should set cartId after cart creation', () => {
    service.addItem(mockProteinResponse, 'protein', 1).subscribe();

    httpMock.expectOne(BASE).flush({ id: CART_ID, items: [] });
    httpMock.expectOne(`${BASE}/${CART_ID}/items`).flush(null);
    httpMock.expectOne(`${BASE}/${CART_ID}`).flush(mockCartTO);

    expect(service.cartId()).toBe(CART_ID);
  });

  it('should NOT POST /cart again when cartId already exists', () => {
    service.cartId.set(CART_ID);
    service.addItem(mockProteinResponse, 'protein', 1).subscribe();

    httpMock.expectNone(BASE);
    const addReq = httpMock.expectOne(`${BASE}/${CART_ID}/items`);
    addReq.flush(null);
    httpMock.expectOne(`${BASE}/${CART_ID}`).flush(mockCartTO);
  });

  it('should POST correct body to /cart/{cartId}/items', () => {
    service.cartId.set(CART_ID);
    service.addItem(mockProteinResponse, 'protein', 2).subscribe();

    const req = httpMock.expectOne(`${BASE}/${CART_ID}/items`);
    expect(req.request.body).toEqual({
      itemId: mockProteinResponse.id,
      itemType: 'PROTEIN',
      quantity: 2,
    });
    req.flush(null);
    httpMock.expectOne(`${BASE}/${CART_ID}`).flush(mockCartTO);
  });

  it('should update local cartItems signal after add', () => {
    service.cartId.set(CART_ID);
    service.addItem(mockProteinResponse, 'protein', 1).subscribe();

    httpMock.expectOne(`${BASE}/${CART_ID}/items`).flush(null);
    httpMock.expectOne(`${BASE}/${CART_ID}`).flush(mockCartTO);

    expect(service.cartItems().length).toBe(1);
    expect(service.cartItems()[0].product).toEqual(mockProteinResponse);
  });

  it('should sync cartItemId from backend after add', () => {
    service.cartId.set(CART_ID);
    service.addItem(mockProteinResponse, 'protein', 1).subscribe();

    httpMock.expectOne(`${BASE}/${CART_ID}/items`).flush(null);
    httpMock.expectOne(`${BASE}/${CART_ID}`).flush(mockCartTO);

    expect(service.cartItems()[0].cartItemId).toBe(ITEM_ID);
  });

  it('should uppercase the itemType when adding', () => {
    service.cartId.set(CART_ID);
    service.addItem(mockHoodieResponse, 'hoodie', 1, 'M').subscribe();

    const req = httpMock.expectOne(`${BASE}/${CART_ID}/items`);
    expect(req.request.body.itemType).toBe('HOODIE');
    req.flush(null);
    httpMock.expectOne(`${BASE}/${CART_ID}`).flush({ id: CART_ID, items: [] });
  });

  // --- addItem: merge existing item ---

  it('should call PUT instead of POST when adding an existing item', () => {
    service.cartId.set(CART_ID);
    service.cartItems.set([
      { product: mockProteinResponse, type: 'protein', quantity: 1, cartItemId: ITEM_ID },
    ]);

    service.addItem(mockProteinResponse, 'protein', 2).subscribe();

    const req = httpMock.expectOne(`${BASE}/${CART_ID}/items/${ITEM_ID}`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toBe(3); // 1 + 2
    req.flush(null);
  });

  // --- removeItem ---

  it('should DELETE /cart/{cartId}/items/{cartItemId} on removeItem', () => {
    service.cartId.set(CART_ID);
    service.cartItems.set([
      { product: mockProteinResponse, type: 'protein', quantity: 1, cartItemId: ITEM_ID },
    ]);

    service.removeItem(mockProteinResponse.id).subscribe();

    const req = httpMock.expectOne(`${BASE}/${CART_ID}/items/${ITEM_ID}`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });

  it('should remove item from local signal after successful delete', () => {
    service.cartId.set(CART_ID);
    service.cartItems.set([
      { product: mockProteinResponse, type: 'protein', quantity: 1, cartItemId: ITEM_ID },
    ]);

    service.removeItem(mockProteinResponse.id).subscribe();
    httpMock.expectOne(`${BASE}/${CART_ID}/items/${ITEM_ID}`).flush(null);

    expect(service.cartItems().length).toBe(0);
  });

  it('should do nothing if item has no cartItemId', () => {
    service.cartId.set(CART_ID);
    service.cartItems.set([
      { product: mockProteinResponse, type: 'protein', quantity: 1 },
    ]);

    service.removeItem(mockProteinResponse.id).subscribe();
    httpMock.expectNone(`${BASE}/${CART_ID}/items/${ITEM_ID}`);
  });

  // --- updateQuantity ---

  it('should PUT /cart/{cartId}/items/{cartItemId} with new quantity', () => {
    service.cartId.set(CART_ID);
    service.cartItems.set([
      { product: mockProteinResponse, type: 'protein', quantity: 1, cartItemId: ITEM_ID },
    ]);

    service.updateQuantity(mockProteinResponse.id, 5).subscribe();

    const req = httpMock.expectOne(`${BASE}/${CART_ID}/items/${ITEM_ID}`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toBe(5);
    req.flush(null);
  });

  it('should update quantity in local signal after PUT', () => {
    service.cartId.set(CART_ID);
    service.cartItems.set([
      { product: mockProteinResponse, type: 'protein', quantity: 1, cartItemId: ITEM_ID },
    ]);

    service.updateQuantity(mockProteinResponse.id, 4).subscribe();
    httpMock.expectOne(`${BASE}/${CART_ID}/items/${ITEM_ID}`).flush(null);

    expect(service.cartItems()[0].quantity).toBe(4);
  });

  it('should call removeItem when quantity is updated to 0', () => {
    service.cartId.set(CART_ID);
    service.cartItems.set([
      { product: mockProteinResponse, type: 'protein', quantity: 2, cartItemId: ITEM_ID },
    ]);

    service.updateQuantity(mockProteinResponse.id, 0).subscribe();

    const req = httpMock.expectOne(`${BASE}/${CART_ID}/items/${ITEM_ID}`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });

  it('should recalculate total after quantity update', () => {
    service.cartId.set(CART_ID);
    service.cartItems.set([
      { product: mockProteinResponse, type: 'protein', quantity: 1, cartItemId: ITEM_ID },
    ]);

    service.updateQuantity(mockProteinResponse.id, 3).subscribe();
    httpMock.expectOne(`${BASE}/${CART_ID}/items/${ITEM_ID}`).flush(null);

    expect(service.total()).toBe(mockProteinResponse.price * 3);
  });

  // --- clearCart ---

  it('should DELETE /cart/{id} on clearCart', () => {
    service.cartId.set(CART_ID);

    service.clearCart().subscribe();

    const req = httpMock.expectOne(`${BASE}/${CART_ID}`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });

  it('should reset cartItems and cartId after clearCart', () => {
    service.cartId.set(CART_ID);
    service.cartItems.set([
      { product: mockProteinResponse, type: 'protein', quantity: 1, cartItemId: ITEM_ID },
    ]);

    service.clearCart().subscribe();
    httpMock.expectOne(`${BASE}/${CART_ID}`).flush(null);

    expect(service.cartItems()).toEqual([]);
    expect(service.cartId()).toBeNull();
  });

  it('should do nothing when clearCart called with no cartId', () => {
    service.clearCart().subscribe();
    httpMock.expectNone(BASE);
  });
});
