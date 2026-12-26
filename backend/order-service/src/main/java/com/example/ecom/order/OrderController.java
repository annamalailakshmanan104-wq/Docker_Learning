package com.example.ecom.order;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
@RestController @RequestMapping("/api/orders")
public class OrderController {
    private final OrderRepository repository;
    private final RestClient productClient;
    private final RestClient customerClient;
    public OrderController(OrderRepository repository,
            @Value("${clients.product-url}") String productUrl,
            @Value("${clients.customer-url}") String customerUrl) {
        this.repository = repository;
        this.productClient = RestClient.create(productUrl);
        this.customerClient = RestClient.create(customerUrl);
    }
    @GetMapping public List<CustomerOrder> all() { return repository.findAll(); }
    @GetMapping("/{id}") public CustomerOrder byId(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public CustomerOrder create(@RequestBody CreateOrderRequest request) {
        if (request.quantity() == null || request.quantity() < 1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be at least 1");
        ProductInfo product = productClient.get().uri("/api/products/{id}", request.productId()).retrieve().body(ProductInfo.class);
        CustomerInfo customer = customerClient.get().uri("/api/customers/{id}", request.customerId()).retrieve().body(CustomerInfo.class);
        if (product == null || customer == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Could not validate product or customer");
        if (product.stock() == null || product.stock() < request.quantity()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient stock");
        CustomerOrder order = new CustomerOrder();
        order.setCustomerId(customer.id()); order.setCustomerName(customer.name());
        order.setProductId(product.id()); order.setProductName(product.name());
        order.setQuantity(request.quantity());
        order.setTotalAmount(product.price().multiply(java.math.BigDecimal.valueOf(request.quantity())).setScale(2, RoundingMode.HALF_UP));
        order.setStatus("CREATED"); order.setCreatedAt(LocalDateTime.now());
        return repository.save(order);
    }
}
