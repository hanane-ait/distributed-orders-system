export interface Customer {
  id?: string;
  name: string;
  address?: string;
  email?: string;
  phone?: string;
}
export interface Product {
  id?: string;
  productId?: string;
  name?: string;
  productName?: string;
  description?: string;
  price?: number;
  unitPrice?: number;
  quantity?: number;
  stock?: number;
  category?: string;
  status?: string;
}
export interface OrderItem {
  productId: string;
  productName?: string;
  quantity: number;
  unitPrice: number;
  discount: number;
}
export interface Order {
  id?: string;
  orderId?: string;
  customerId: string;
  orderDate?: string;
  deliveryDate?: string;
  deliveryAddress?: string;
  status?: string;
  totalAmount?: number;
  items?: OrderItem[];
}
export interface AnalyticsWindow {
  orderCount?: number;
  totalAmount?: number | string;
  windowStart?: string;
  windowEnd?: string;
  [key: string]: unknown;
}