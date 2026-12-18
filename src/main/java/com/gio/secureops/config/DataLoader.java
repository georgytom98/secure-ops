package com.gio.secureops.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.gio.secureops.product.Product;
import com.gio.secureops.product.ProductRepository;

@Configuration
@ConditionalOnProperty(name = "app.seeding.enable", havingValue = "true")
public class DataLoader {
   
    @Bean
    CommandLineRunner seedProducts(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() > 0) return;

            productRepository.save(new Product(
                "Liquitex Heavy Body Titanium White 500ml",
                new BigDecimal("34.29"),
                14));

            productRepository.save(new Product(
                "Liquitex Heavy Body Cadmium Red 150ml",
                new BigDecimal("14.89"),
                18
            ));

            productRepository.save(new Product(
                "Winsor & Newton Series 7 Kolinsky Brush",
                new BigDecimal("65.99"),
                11
            ));

            productRepository.save(new Product(
                "Iwata Eclipse HP-CS Airbrush Kit",
                new BigDecimal("265.49"),
                5
            ));
            
        };
    }
}
