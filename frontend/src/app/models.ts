export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  stock: number;
}

export interface Customer {
  id: number;
  name: string;
  email: string;
  phone: string;
}

export interface CustomerOrder {
  id: number;
  customerId: number;
  customerName: string;
  productId: number;
  productName: string;
  quantity: number;
  totalAmount: number;
  status: string;
  createdAt: string;
}

export interface Payment {
  id: number;
  orderId: number;
  amount: number;
  paymentMethod: string;
  status: string;
  createdAt: string;
}
