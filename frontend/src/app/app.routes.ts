import { Routes } from '@angular/router';
import { ProductDetail } from './components/product-detail/product-detail';
import { Catalog } from './components/catalog/catalog';
import { Cart } from './components/cart/cart';
import { Orders } from './components/orders/orders';

export const routes: Routes = [
    { path: '', component: Catalog},
    { path: 'product/:id', component: ProductDetail},
    { path: 'cart', component: Cart},
    { path: 'orders', component: Orders}
];
