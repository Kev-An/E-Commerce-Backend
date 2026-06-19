package com.resumecommerce.config;

import com.resumecommerce.domain.Product;
import com.resumecommerce.domain.Role;
import com.resumecommerce.domain.User;
import com.resumecommerce.repository.ProductRepository;
import com.resumecommerce.repository.UserRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seedData(UserRepository userRepository, ProductRepository productRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByEmail("admin@commerce.dev")) {
                userRepository.save(new User(
                        "admin@commerce.dev",
                        passwordEncoder.encode("Admin@12345"),
                        "Demo Admin",
                        Role.ADMIN
                ));
            }

            seedProduct(productRepository, "KB-MECH-001", "Mechanical Keyboard", "Hot-swappable keyboard with blue switches.", "3499.00", 12);
            seedProduct(productRepository, "MS-WIRE-001", "Wireless Mouse", "Ergonomic 2.4GHz wireless mouse.", "1299.00", 20);
            seedProduct(productRepository, "MN-27-001", "27 Inch Monitor", "QHD IPS productivity monitor.", "15999.00", 6);
        };
    }

    private void seedProduct(ProductRepository repository, String sku, String name, String description, String price, int stock) {
        if (repository.existsBySku(sku)) {
            return;
        }
        repository.save(new Product(sku, name, description, new BigDecimal(price), stock));
    }
}
