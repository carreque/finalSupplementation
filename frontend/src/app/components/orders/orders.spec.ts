import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { Orders } from './orders';
import { OrderService } from '../../services/order.service';
import { OrderTO } from '../../models/orderTO';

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

const otherOrder: OrderTO = {
  id: 'order-uuid-2',
  cartId: 'cart-uuid-2',
  totalAmount: 50,
  status: 'PENDING',
  createdAt: '2026-05-23T11:00:00Z',
  items: [
    { id: 'item-3', itemId: 'tshirt-1', name: 'White T-shirt', itemType: 'TSHIRT', quantity: 1, unitPrice: 50 },
  ],
};

const makeOrderSpy = (orders: OrderTO[] = [mockOrder, otherOrder]) => ({
  getAllOrders: vi.fn().mockReturnValue(of(orders)),
});

describe('Orders', () => {
  let component: Orders;
  let fixture: ComponentFixture<Orders>;
  let orderSpy: ReturnType<typeof makeOrderSpy>;

  const setup = (spy: ReturnType<typeof makeOrderSpy> = makeOrderSpy()) => {
    orderSpy = spy;
    TestBed.configureTestingModule({
      imports: [Orders],
      providers: [{ provide: OrderService, useValue: orderSpy }],
    });
    fixture = TestBed.createComponent(Orders);
    component = fixture.componentInstance;
    fixture.detectChanges();
  };

  describe('initialization', () => {
    it('should create', () => {
      setup();
      expect(component).toBeTruthy();
    });

    it('should call OrderService.getAllOrders on init', () => {
      setup();
      expect(orderSpy.getAllOrders).toHaveBeenCalled();
    });

    it('should populate the orders signal with the response', () => {
      setup();
      expect(component.orders()).toEqual([mockOrder, otherOrder]);
      expect(component.loading()).toBe(false);
      expect(component.error()).toBeNull();
    });

    it('should render a row for each loaded order', () => {
      setup();
      const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
      expect(text).toContain(mockOrder.id);
      expect(text).toContain(otherOrder.id);
      expect(text).toContain('PAID');
      expect(text).toContain('PENDING');
    });

    it('should render empty-state message when the list is empty', () => {
      setup({ getAllOrders: vi.fn().mockReturnValue(of([])) });
      const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
      expect(text).toContain('No orders found');
      expect(fixture.nativeElement.querySelector('table')).toBeNull();
    });

    it('should set the error message when the request fails', () => {
      setup({ getAllOrders: vi.fn().mockReturnValue(throwError(() => new Error('boom'))) });
      expect(component.error()).toContain('Could not load orders');
      expect(component.loading()).toBe(false);
      expect(component.orders()).toEqual([]);
    });
  });

  describe('filteredOrders', () => {
    beforeEach(() => setup());

    it('should return all orders when search is empty', () => {
      expect(component.filteredOrders()).toEqual([mockOrder, otherOrder]);
    });

    it('should filter orders by id substring, case insensitive', () => {
      component.searchId.set('UUID-1');
      expect(component.filteredOrders()).toEqual([mockOrder]);
    });

    it('should ignore surrounding whitespace in the search term', () => {
      component.searchId.set('  order-uuid-2  ');
      expect(component.filteredOrders()).toEqual([otherOrder]);
    });

    it('should return an empty list when nothing matches', () => {
      component.searchId.set('no-such-id');
      expect(component.filteredOrders()).toEqual([]);
    });

    it('should render a "no match" message when filter excludes everything', () => {
      component.searchId.set('no-such-id');
      fixture.detectChanges();
      const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
      expect(text).toContain('No orders match');
    });
  });

  describe('orderTotal()', () => {
    beforeEach(() => setup());

    it('should sum unitPrice * quantity across the order items', () => {
      // mockOrder: 30 * 2 + 30 * 1 = 90
      expect(component.orderTotal(mockOrder)).toBe(90);
      // otherOrder: 50 * 1 = 50
      expect(component.orderTotal(otherOrder)).toBe(50);
    });

    it('should return 0 for an order with no items', () => {
      expect(component.orderTotal({ ...mockOrder, items: [] })).toBe(0);
    });

    it('should render the computed order total in the items footer when expanded', () => {
      component.toggleExpand(mockOrder.id);
      fixture.detectChanges();
      const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
      expect(text).toContain('Order total');
      expect(text).toContain('90.00 €');
    });
  });

  describe('onSearchInput()', () => {
    beforeEach(() => setup());

    it('should update searchId from the input event', () => {
      const input = document.createElement('input');
      input.value = 'uuid-2';
      component.onSearchInput({ target: input } as unknown as Event);
      expect(component.searchId()).toBe('uuid-2');
    });
  });

  describe('toggleExpand()', () => {
    beforeEach(() => setup());

    it('should expand a collapsed row', () => {
      component.toggleExpand(mockOrder.id);
      expect(component.expandedId()).toBe(mockOrder.id);
    });

    it('should collapse a row that is currently expanded', () => {
      component.expandedId.set(mockOrder.id);
      component.toggleExpand(mockOrder.id);
      expect(component.expandedId()).toBeNull();
    });

    it('should switch expansion to the clicked row', () => {
      component.expandedId.set(mockOrder.id);
      component.toggleExpand(otherOrder.id);
      expect(component.expandedId()).toBe(otherOrder.id);
    });

    it('should render the items sub-table for the expanded order', () => {
      component.toggleExpand(mockOrder.id);
      fixture.detectChanges();
      const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
      expect(text).toContain('Whey Protein');
      expect(text).toContain('Blue Hoodie');
      expect(text).toContain('PROTEIN');
      expect(text).toContain('HOODIE');
      expect(text).toContain('60.00 €'); // protein subtotal: 30 * 2
    });
  });

  describe('clearSearch()', () => {
    beforeEach(() => setup());

    it('should reset the search term', () => {
      component.searchId.set('foo');
      component.clearSearch();
      expect(component.searchId()).toBe('');
    });
  });

  describe('loadOrders()', () => {
    beforeEach(() => setup());

    it('should re-fetch the order list when called', () => {
      orderSpy.getAllOrders.mockClear();
      orderSpy.getAllOrders.mockReturnValueOnce(of([mockOrder]));
      component.loadOrders();
      expect(orderSpy.getAllOrders).toHaveBeenCalledTimes(1);
      expect(component.orders()).toEqual([mockOrder]);
    });

    it('should clear a previous error on successful reload', () => {
      component.error.set('previous failure');
      orderSpy.getAllOrders.mockReturnValueOnce(of([]));
      component.loadOrders();
      expect(component.error()).toBeNull();
    });
  });
});
