package com.example.ecom.customer;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class CustomerData {
    @Bean CommandLineRunner seedCustomers(CustomerRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                Customer customer = new Customer(); customer.setName("Demo Customer"); customer.setEmail("demo@example.com"); customer.setPhone("9000000000"); repository.save(customer);
            }
        };
    }
}
