import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { Cart } from './cart';
import { CartService } from '../../services/cart.service';
import { CartItem } from '../../models/cartItem';
import { mockProteinResponse, mockHoodieResponse } from '../../mock/mock-data';

const makeCartSpy = (items: CartItem[] = []) => ({
  cartItems: vi.fn(() => items),
  itemCount: vi.fn(() => items.reduce((s, i) => s + i.quantity, 0)),
  total: vi.fn(() => items.reduce((s, i) => s + i.product.price * i.quantity, 0)),
  loading: vi.fn(() => false),
  removeItem: vi.fn().mockReturnValue(of(undefined)),
  updateQuantity: vi.fn().mockReturnValue(of(undefined)),
  clearCart: vi.fn().mockReturnValue(of(undefined)),
});

describe('Cart', () => {
  let component: Cart;
  let fixture: ComponentFixture<Cart>;

  // --- empty cart ---

  describe('when cart is empty', () => {
    beforeEach(async () => {
      await TestBed.configureTestingModule({
        imports: [Cart],
        providers: [
          provideRouter([]),
          { provide: CartService, useValue: makeCartSpy() },
        ],
      }).compileComponents();

      fixture = TestBed.createComponent(Cart);
      component = fixture.componentInstance;
      fixture.detectChanges();
    });

    it('should create', () => {
      expect(component).toBeTruthy();
    });

    it('should show empty cart message', () => {
      expect((fixture.nativeElement as HTMLElement).textContent).toContain('carrito está vacío');
    });

    it('should not render any item cards', () => {
      const cards = fixture.nativeElement.querySelectorAll('.card');
      expect(cards.length).toBe(0);
    });
  });

  // --- cart with items ---

  describe('when cart has items', () => {
    const proteinItem: CartItem = {
      product: mockProteinResponse,
      type: 'protein',
      quantity: 2,
      cartItemId: 'item-uuid-1',
    };
    const hoodieItem: CartItem = {
      product: mockHoodieResponse,
      type: 'hoodie',
      quantity: 1,
      selectedSize: 'L',
      cartItemId: 'item-uuid-2',
    };
    let cartSpy: ReturnType<typeof makeCartSpy>;

    beforeEach(async () => {
      cartSpy = makeCartSpy([proteinItem, hoodieItem]);

      await TestBed.configureTestingModule({
        imports: [Cart],
        providers: [
          provideRouter([]),
          { provide: CartService, useValue: cartSpy },
        ],
      }).compileComponents();

      fixture = TestBed.createComponent(Cart);
      component = fixture.componentInstance;
      fixture.detectChanges();
    });

    it('should create', () => {
      expect(component).toBeTruthy();
    });

    it('should render a card for each cart item plus summary card', () => {
      const cards = fixture.nativeElement.querySelectorAll('.card');
      expect(cards.length).toBe(3); // 2 items + 1 summary
    });

    it('should display product names', () => {
      const text = (fixture.nativeElement as HTMLElement).textContent;
      expect(text).toContain('Whey Protein');
      expect(text).toContain('Blue Hoodie');
    });

    it('should display the selected size for clothes items', () => {
      expect((fixture.nativeElement as HTMLElement).textContent).toContain('Talla: L');
    });

    it('should display the correct subtotal for each item', () => {
      // protein: 30 * 2 = 60
      expect((fixture.nativeElement as HTMLElement).textContent).toContain('60.00 €');
    });

    it('should call removeItem and subscribe when remove button is clicked', () => {
      const removeBtns: NodeListOf<HTMLButtonElement> =
        fixture.nativeElement.querySelectorAll('.btn-outline-danger');
      removeBtns[0].click();
      expect(cartSpy.removeItem).toHaveBeenCalledWith(
        mockProteinResponse.id,
        undefined
      );
    });

    it('should call updateQuantity and subscribe when quantity input changes', () => {
      const input: HTMLInputElement =
        fixture.nativeElement.querySelector('input[type="number"]');
      input.value = '5';
      input.dispatchEvent(new Event('change'));
      expect(cartSpy.updateQuantity).toHaveBeenCalledWith(
        mockProteinResponse.id,
        5,
        undefined
      );
    });

    it('should call clearCart and subscribe when finalizar compra is clicked', () => {
      const btn: HTMLButtonElement = Array.from(
        fixture.nativeElement.querySelectorAll('button') as NodeListOf<HTMLButtonElement>
      ).find((b) => b.textContent?.includes('Finalizar compra'))!;
      btn.click();
      expect(cartSpy.clearCart).toHaveBeenCalled();
    });
  });

  // --- isClothes helper ---

  describe('isClothes()', () => {
    beforeEach(async () => {
      await TestBed.configureTestingModule({
        imports: [Cart],
        providers: [
          provideRouter([]),
          { provide: CartService, useValue: makeCartSpy() },
        ],
      }).compileComponents();
      fixture = TestBed.createComponent(Cart);
      component = fixture.componentInstance;
    });

    it('should return true for hoodie', () => {
      expect(
        component.isClothes({ product: mockHoodieResponse, type: 'hoodie', quantity: 1 })
      ).toBe(true);
    });

    it('should return true for tshirt', () => {
      expect(
        component.isClothes({ product: mockHoodieResponse, type: 'tshirt', quantity: 1 })
      ).toBe(true);
    });

    it('should return true for trouser', () => {
      expect(
        component.isClothes({ product: mockHoodieResponse, type: 'trouser', quantity: 1 })
      ).toBe(true);
    });

    it('should return false for protein', () => {
      expect(
        component.isClothes({ product: mockProteinResponse, type: 'protein', quantity: 1 })
      ).toBe(false);
    });
  });
});
