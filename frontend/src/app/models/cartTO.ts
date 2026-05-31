export interface CartItemTO {
  id: string;
  itemId: string;
  itemType: string;
  quantity: number;
}

export interface CartTO {
  id: string;
  items: CartItemTO[];
}
