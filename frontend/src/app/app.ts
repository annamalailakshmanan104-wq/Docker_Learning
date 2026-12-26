import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';
import { Customer, CustomerOrder, Payment, Product } from './models';

type Tab = 'products' | 'customers' | 'orders' | 'payments';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class AppComponent implements OnInit {
  private readonly api = inject(ApiService);
  activeTab: Tab = 'products';
  products: Product[] = [];
  customers: Customer[] = [];
  orders: CustomerOrder[] = [];
  payments: Payment[] = [];
  message = '';
  error = '';
  loading = false;

  productForm = { name: '', description: '', price: 0, stock: 1 };
  customerForm = { name: '', email: '', phone: '' };
  orderForm = { customerId: 0, productId: 0, quantity: 1 };
  paymentForm = { orderId: 0, paymentMethod: 'UPI' };

  ngOnInit(): void { this.refreshAll(); }

  refreshAll(): void {
    this.loading = true;
    this.api.getProducts().subscribe({ next: data => this.products = data, error: e => this.showError(e) });
    this.api.getCustomers().subscribe({ next: data => this.customers = data, error: e => this.showError(e) });
    this.api.getOrders().subscribe({ next: data => this.orders = data, error: e => this.showError(e) });
    this.api.getPayments().subscribe({ next: data => { this.payments = data; this.loading = false; }, error: e => { this.showError(e); this.loading = false; } });
  }

  selectTab(tab: Tab): void { this.activeTab = tab; this.message = ''; this.error = ''; }

  addProduct(): void {
    this.clearMessages();
    this.api.addProduct(this.productForm).subscribe({
      next: () => { this.productForm = { name: '', description: '', price: 0, stock: 1 }; this.message = 'Product added.'; this.api.getProducts().subscribe(data => this.products = data); },
      error: e => this.showError(e)
    });
  }

  deleteProduct(id: number): void {
    if (!confirm('Delete this product?')) return;
    this.api.deleteProduct(id).subscribe({ next: () => { this.message = 'Product deleted.'; this.api.getProducts().subscribe(data => this.products = data); }, error: e => this.showError(e) });
  }

  addCustomer(): void {
    this.clearMessages();
    this.api.addCustomer(this.customerForm).subscribe({
      next: () => { this.customerForm = { name: '', email: '', phone: '' }; this.message = 'Customer added.'; this.api.getCustomers().subscribe(data => this.customers = data); },
      error: e => this.showError(e)
    });
  }

  deleteCustomer(id: number): void {
    if (!confirm('Delete this customer?')) return;
    this.api.deleteCustomer(id).subscribe({ next: () => { this.message = 'Customer deleted.'; this.api.getCustomers().subscribe(data => this.customers = data); }, error: e => this.showError(e) });
  }

  createOrder(): void {
    this.clearMessages();
    this.api.createOrder(this.orderForm).subscribe({
      next: order => { this.message = `Order #${order.id} created. Total ₹${order.totalAmount}.`; this.api.getOrders().subscribe(data => this.orders = data); },
      error: e => this.showError(e)
    });
  }

  createPayment(): void {
    this.clearMessages();
    this.api.createPayment(this.paymentForm).subscribe({
      next: payment => { this.message = `Payment #${payment.id} recorded as ${payment.status}.`; this.api.getPayments().subscribe(data => this.payments = data); },
      error: e => this.showError(e)
    });
  }

  private clearMessages(): void { this.message = ''; this.error = ''; }
  private showError(error: unknown): void {
    const err = error as { error?: { message?: string; detail?: string }; message?: string };
    this.error = err.error?.detail ?? err.error?.message ?? err.message ?? 'Request failed. Check that all services are running.';
  }
}
