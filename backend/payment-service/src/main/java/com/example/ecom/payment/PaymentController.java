package com.example.ecom.payment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;
@RestController @RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentRepository repository;
    private final RestClient orderClient;
    public PaymentController(PaymentRepository repository, @Value("${clients.order-url}") String orderUrl) {
        this.repository = repository; this.orderClient = RestClient.create(orderUrl);
    }
    @GetMapping public List<Payment> all() { return repository.findAll(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Payment create(@RequestBody CreatePaymentRequest request) {
        if (request.orderId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "orderId is required");
        OrderInfo order = orderClient.get().uri("/api/orders/{id}", request.orderId()).retrieve().body(OrderInfo.class);
        if (order == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order not found");
        Payment payment = new Payment(); payment.setOrderId(order.id()); payment.setAmount(order.totalAmount());
        payment.setPaymentMethod(request.paymentMethod() == null ? "DEMO" : request.paymentMethod());
        payment.setStatus("SUCCESS"); payment.setCreatedAt(LocalDateTime.now());
        return repository.save(payment);
    }
}
