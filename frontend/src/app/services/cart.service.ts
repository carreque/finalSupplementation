import { Injectable, computed, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of, switchMap, tap, map } from 'rxjs';
import { CartItem } from '../models/cartItem';
import { CartTO } from '../models/cartTO';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly BASE_URL = `${environment.apiBaseUrl}/cart`;

  cartId = signal<string | null>(null);
  cartItems = signal<CartItem[]>([]);
  loading = signal(false);

  itemCount = computed(() =>
    this.cartItems().reduce((sum, item) => sum + item.quantity, 0)
  );

  total = computed(() =>
    this.cartItems().reduce((sum, item) => sum + item.product.price * item.quantity, 0)
  );

  constructor(private http: HttpClient) {}

  private toItemType(type: string): string {
    return type.toUpperCase();
  }

  private createCart(): Observable<CartTO> {
    return this.http.post<CartTO>(this.BASE_URL, {}).pipe(
      tap((cart) => this.cartId.set(cart.id))
    );
  }

  private ensureCart(): Observable<string> {
    const id = this.cartId();
    if (id) return of(id);
    return this.createCart().pipe(map((cart) => cart.id));
  }

  private syncItemIds(cartId: string): Observable<void> {
    return this.http.get<CartTO>(`${this.BASE_URL}/${cartId}`).pipe(
      tap((cart) => {
        this.cartItems.update((items) =>
          items.map((item) => {
            const match = cart.items.find(
              (to) =>
                to.itemId === item.product.id &&
                to.itemType === this.toItemType(item.type)
            );
            return match ? { ...item, cartItemId: match.id } : item;
          })
        );
      }),
      map(() => undefined)
    );
  }

  addItem(product: any, type: string, quantity: number, selectedSize?: string): Observable<void> {
    const existing = this.cartItems().find(
      (i) => i.product.id === product.id && i.selectedSize === selectedSize
    );
    if (existing?.cartItemId) {
      return this.updateQuantity(product.id, existing.quantity + quantity, selectedSize);
    }

    this.loading.set(true);
    return this.ensureCart().pipe(
      switchMap((cartId) =>
        this.http.post<void>(`${this.BASE_URL}/${cartId}/items`, {
          itemId: product.id,
          itemType: this.toItemType(type),
          quantity,
        })
      ),
      switchMap(() => {
        this.cartItems.update((items) => [
          ...items,
          { product, type, quantity, selectedSize },
        ]);
        return this.syncItemIds(this.cartId()!);
      }),
      tap({ finalize: () => this.loading.set(false) })
    );
  }

  removeItem(productId: string, selectedSize?: string): Observable<void> {
    const item = this.cartItems().find(
      (i) => i.product.id === productId && i.selectedSize === selectedSize
    );
    if (!item?.cartItemId || !this.cartId()) return of(undefined);

    this.loading.set(true);
    return this.http
      .delete<void>(`${this.BASE_URL}/${this.cartId()}/items/${item.cartItemId}`)
      .pipe(
        tap(() =>
          this.cartItems.update((items) =>
            items.filter(
              (i) => !(i.product.id === productId && i.selectedSize === selectedSize)
            )
          )
        ),
        tap({ finalize: () => this.loading.set(false) }),
        map(() => undefined)
      );
  }

  updateQuantity(productId: string, qty: number, selectedSize?: string): Observable<void> {
    if (qty <= 0) return this.removeItem(productId, selectedSize);

    const item = this.cartItems().find(
      (i) => i.product.id === productId && i.selectedSize === selectedSize
    );
    if (!item?.cartItemId || !this.cartId()) return of(undefined);

    this.loading.set(true);
    return this.http
      .put<void>(
        `${this.BASE_URL}/${this.cartId()}/items/${item.cartItemId}`,
        qty
      )
      .pipe(
        tap(() =>
          this.cartItems.update((items) =>
            items.map((i) =>
              i.product.id === productId && i.selectedSize === selectedSize
                ? { ...i, quantity: qty }
                : i
            )
          )
        ),
        tap({ finalize: () => this.loading.set(false) }),
        map(() => undefined)
      );
  }

  clearCart(): Observable<void> {
    const id = this.cartId();
    if (!id) return of(undefined);

    this.loading.set(true);
    return this.http.delete<void>(`${this.BASE_URL}/${id}`).pipe(
      tap(() => {
        this.cartItems.set([]);
        this.cartId.set(null);
      }),
      tap({ finalize: () => this.loading.set(false) }),
      map(() => undefined)
    );
  }
}
