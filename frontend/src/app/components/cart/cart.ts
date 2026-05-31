import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CartService } from '../../services/cart.service';
import { CartItem } from '../../models/cartItem';

@Component({
  selector: 'app-cart',
  imports: [RouterLink],
  templateUrl: './cart.html',
  styleUrl: './cart.scss',
})
export class Cart {
  constructor(public cartService: CartService) {}

  isClothes(item: CartItem): boolean {
    return ['hoodie', 'tshirt', 'trouser'].includes(item.type);
  }

  onQuantityChange(item: CartItem, event: Event): void {
    const qty = parseInt((event.target as HTMLInputElement).value, 10);
    this.cartService
      .updateQuantity(item.product.id, isNaN(qty) ? 1 : qty, item.selectedSize)
      .subscribe();
  }

  remove(item: CartItem): void {
    this.cartService.removeItem(item.product.id, item.selectedSize).subscribe();
  }

  clearCart(): void {
    this.cartService.clearCart().subscribe();
  }
}
