import { Component, OnInit, computed, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { OrderService } from '../../services/order.service';
import { OrderTO } from '../../models/orderTO';

@Component({
  selector: 'app-orders',
  imports: [FormsModule, DatePipe],
  templateUrl: './orders.html',
  styleUrl: './orders.scss',
})
export class Orders implements OnInit {
  searchId = signal('');
  orders = signal<OrderTO[]>([]);
  expandedId = signal<string | null>(null);
  loading = signal(false);
  error = signal<string | null>(null);

  filteredOrders = computed(() => {
    const term = this.searchId().trim().toLowerCase();
    if (!term) return this.orders();
    return this.orders().filter((o) => o.id.toLowerCase().includes(term));
  });

  orderTotal(order: OrderTO): number {
    return order.items.reduce((sum, item) => sum + item.unitPrice * item.quantity, 0);
  }

  constructor(private orderService: OrderService) {}

  ngOnInit(): void {
    this.loadOrders();
  }

  loadOrders(): void {
    this.loading.set(true);
    this.error.set(null);

    this.orderService.getAllOrders().subscribe({
      next: (orders) => {
        this.orders.set(orders);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Could not load orders. Please try again.');
        this.loading.set(false);
      },
    });
  }

  onSearchInput(event: Event): void {
    this.searchId.set((event.target as HTMLInputElement).value);
  }

  toggleExpand(id: string): void {
    this.expandedId.update((current) => (current === id ? null : id));
  }

  clearSearch(): void {
    this.searchId.set('');
  }
}
