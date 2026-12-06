import { Routes } from '@angular/router';
import { DashboardComponent } from './pages/dashboard.component';
import { CustomersComponent } from './pages/customers.component';
import { ProductsComponent } from './pages/products.component';
import { OrdersComponent } from './pages/orders.component';
import { AnalyticsComponent } from './pages/analytics.component';

export const routes: Routes = [
  { path: '', component: DashboardComponent },
  { path: 'customers', component: CustomersComponent },
  { path: 'products', component: ProductsComponent },
  { path: 'orders', component: OrdersComponent },
  { path: 'analytics', component: AnalyticsComponent },
  { path: '**', redirectTo: '' }
];