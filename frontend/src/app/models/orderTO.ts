export type OrderStatus = 'PENDING' | 'PAID' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';

export type ItemType = 'PROTEIN' | 'VITAMIN' | 'HOODIE' | 'TSHIRT' | 'TROUSER';

export interface OrderItemTO {
  id: string;
  itemId: string;
  name: string;
  itemType: ItemType;
  quantity: number;
  unitPrice: number;
}

export interface OrderTO {
  id: string;
  cartId: string;
  totalAmount: number;
  status: OrderStatus;
  createdAt: string;
  items: OrderItemTO[];
}
