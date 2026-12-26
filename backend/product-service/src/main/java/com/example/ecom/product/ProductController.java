package com.example.ecom.product;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductRepository repository;
    public ProductController(ProductRepository repository) { this.repository = repository; }
    @GetMapping public List<Product> all() { return repository.findAll(); }
    @GetMapping("/{id}") public Product byId(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Product create(@RequestBody Product product) {
        product.setId(null); return repository.save(product);
    }
    @PutMapping("/{id}") public Product update(@PathVariable Long id, @RequestBody Product input) {
        Product current = byId(id);
        current.setName(input.getName()); current.setDescription(input.getDescription());
        current.setPrice(input.getPrice()); current.setStock(input.getStock());
        return repository.save(current);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) {
        repository.delete(byId(id));
    }
}
