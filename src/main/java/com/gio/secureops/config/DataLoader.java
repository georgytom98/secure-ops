package com.gio.secureops.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.gio.secureops.product.ProductRepository;

@Configuration
@ConditionalOnProperty(name = "app.seeding.enable", havingValue = "true")
public class DataLoader {
   
    @Bean
    CommandLineRunner seedProducts(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() > 0) return;
            
            //outdated design
        };
    }
}
