package com.example.ecom.product;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;
@Configuration
public class ProductData {
    @Bean CommandLineRunner seedProducts(ProductRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                Product laptop = new Product(); laptop.setName("Laptop"); laptop.setDescription("16 GB RAM, 512 GB SSD"); laptop.setPrice(new BigDecimal("55000.00")); laptop.setStock(10); repository.save(laptop);
                Product phone = new Product(); phone.setName("Mobile"); phone.setDescription("Android smartphone"); phone.setPrice(new BigDecimal("25000.00")); phone.setStock(20); repository.save(phone);
                Product keyboard = new Product(); keyboard.setName("Keyboard"); keyboard.setDescription("Wireless keyboard"); keyboard.setPrice(new BigDecimal("2000.00")); keyboard.setStock(30); repository.save(keyboard);
            }
        };
    }
}
