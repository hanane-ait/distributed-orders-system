import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AnalyticsWindow, Customer, Order, Product } from '../models';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);
  private base = environment.apiBaseUrl;

  customers(): Observable<Customer[]> { return this.http.get<Customer[]>(`${this.base}/customers`); }
  createCustomer(data: Customer): Observable<Customer> { return this.http.post<Customer>(`${this.base}/customers`, data); }
  updateCustomer(id: string, data: Customer): Observable<Customer> { return this.http.put<Customer>(`${this.base}/customers/${encodeURIComponent(id)}`, data); }
  deleteCustomer(id: string): Observable<void> { return this.http.delete<void>(`${this.base}/customers/${encodeURIComponent(id)}`); }

  products(): Observable<Product[]> { return this.http.get<Product[]>(`${this.base}/products`); }
  createProduct(data: Product): Observable<Product> { return this.http.post<Product>(`${this.base}/products`, data); }
  updateProduct(id: string, data: Product): Observable<Product> { return this.http.put<Product>(`${this.base}/products/${encodeURIComponent(id)}`, data); }
  deleteProduct(id: string): Observable<void> { return this.http.delete<void>(`${this.base}/products/${encodeURIComponent(id)}`); }

  orders(): Observable<Order[]> { return this.http.get<Order[]>(`${this.base}/orders`); }
  createOrder(data: Order): Observable<Order> { return this.http.post<Order>(`${this.base}/orders`, data); }
  confirmOrder(id: string): Observable<unknown> { return this.http.put(`${this.base}/orders/${encodeURIComponent(id)}/confirm`, {}); }
  cancelOrder(id: string): Observable<unknown> { return this.http.put(`${this.base}/orders/${encodeURIComponent(id)}/cancel`, {}); }

  analytics(): Observable<Record<string, AnalyticsWindow>> {
    return this.http.get<Record<string, AnalyticsWindow>>(`${this.base}/analytics/orders`);
  }
}