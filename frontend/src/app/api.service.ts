import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Customer, CustomerOrder, Payment, Product } from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api';

  getProducts() { return this.http.get<Product[]>(`${this.base}/products`); }
  addProduct(value: Partial<Product>) { return this.http.post<Product>(`${this.base}/products`, value); }
  updateProduct(id: number, value: Partial<Product>) { return this.http.put<Product>(`${this.base}/products/${id}`, value); }
  deleteProduct(id: number) { return this.http.delete<void>(`${this.base}/products/${id}`); }

  getCustomers() { return this.http.get<Customer[]>(`${this.base}/customers`); }
  addCustomer(value: Partial<Customer>) { return this.http.post<Customer>(`${this.base}/customers`, value); }
  deleteCustomer(id: number) { return this.http.delete<void>(`${this.base}/customers/${id}`); }

  getOrders() { return this.http.get<CustomerOrder[]>(`${this.base}/orders`); }
  createOrder(value: { customerId: number; productId: number; quantity: number }) {
    return this.http.post<CustomerOrder>(`${this.base}/orders`, value);
  }

  getPayments() { return this.http.get<Payment[]>(`${this.base}/payments`); }
  createPayment(value: { orderId: number; paymentMethod: string }) {
    return this.http.post<Payment>(`${this.base}/payments`, value);
  }
}
