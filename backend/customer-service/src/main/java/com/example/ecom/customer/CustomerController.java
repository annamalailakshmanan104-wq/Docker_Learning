package com.example.ecom.customer;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController @RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerRepository repository;
    public CustomerController(CustomerRepository repository) { this.repository = repository; }
    @GetMapping public List<Customer> all() { return repository.findAll(); }
    @GetMapping("/{id}") public Customer byId(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Customer create(@RequestBody Customer customer) {
        customer.setId(null); return repository.save(customer);
    }
    @PutMapping("/{id}") public Customer update(@PathVariable Long id, @RequestBody Customer input) {
        Customer current = byId(id); current.setName(input.getName()); current.setEmail(input.getEmail()); current.setPhone(input.getPhone());
        return repository.save(current);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { repository.delete(byId(id)); }
}
