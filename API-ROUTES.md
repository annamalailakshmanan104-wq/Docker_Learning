# API routes

All routes below are called through the API Gateway at `http://localhost:8081` (or through the Angular/Nginx same-origin `/api` proxy).

## Products
- `GET /api/products`
- `GET /api/products/{id}`
- `POST /api/products` – JSON: `{ "name": "Monitor", "description": "27 inch", "price": 12000, "stock": 5 }`
- `PUT /api/products/{id}` – same fields as POST
- `DELETE /api/products/{id}`

## Customers
- `GET /api/customers`
- `GET /api/customers/{id}`
- `POST /api/customers` – JSON: `{ "name": "Anu", "email": "anu@example.com", "phone": "9000000000" }`
- `PUT /api/customers/{id}`
- `DELETE /api/customers/{id}`

## Orders
- `GET /api/orders`
- `GET /api/orders/{id}`
- `POST /api/orders` – JSON: `{ "customerId": 1, "productId": 1, "quantity": 2 }`

The Order Service calls the Product and Customer services by their Docker Compose DNS names before saving the order.

## Payments
- `GET /api/payments`
- `POST /api/payments` – JSON: `{ "orderId": 1, "paymentMethod": "UPI" }`

The Payment Service asks the Order Service for the order amount. It creates a simulated `SUCCESS` payment record only; no real payment provider is connected.
