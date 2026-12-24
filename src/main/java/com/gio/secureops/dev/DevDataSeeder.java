package com.gio.secureops.dev;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Profile("dev")
@Component
public class DevDataSeeder {

    private static final Logger log =
            LoggerFactory.getLogger(DevDataSeeder.class);

    private final JdbcTemplate jdbcTemplate;

    public DevDataSeeder(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void seed() {
        Integer existingDevProducts = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM products WHERE name LIKE 'Dev %'",
                Integer.class
        );

        if (existingDevProducts != null && existingDevProducts > 0) {
            log.info("Dev data seeding skipped: dev products already exist");
            return;
        }

        log.info("Dev data seeding started");

        insertCategoryIfMissing("Dev Paints");
        insertCategoryIfMissing("Dev Brushes");
        insertCategoryIfMissing("Dev Medium Gel");

        Long devPaintsId = findCategoryIdByName("Dev Paints");
        Long devBrushId = findCategoryIdByName("Dev Brushes");
        Long devMediumId = findCategoryIdByName("Dev Medium Gel");

        insertDevProduct(
            "Dev Liquitex Crimson Red", new BigDecimal("16.79"), 18, devPaintsId, "Development seed Liquitex Crimson Red");
        
        insertDevProduct(
            "Dev Liquitex Ultramarine Blue", new BigDecimal("21.49"), 14, devPaintsId, "Development seed Liquitex Ultramarine Blue");

        insertDevProduct(
            "Dev Liquitex Cadmium Yellow", new BigDecimal("15.79"), 20, devPaintsId, "Development seed Liquitex Cadmium Yellow");

        insertDevProduct(
            "Dev Artist Loft Flat Brush", new BigDecimal("8.99"), 22, devBrushId, "Development seed Artist Loft Flat Brush");

        insertDevProduct(
            "Dev Artis Loft Round Brush", new BigDecimal("6.49"), 25, devBrushId, "Development seed Artist Loft Round Brush");

        insertDevProduct(
            "De Liquitex Acrylic Medium", new BigDecimal("16.99"), 12, devMediumId, "Development seed Artist Loft Acrylic Medium");

        log.info("Dev Data seeding completed");
    }

    private void insertCategoryIfMissing(String name) {
        jdbcTemplate.update("""
            INSERT IGNORE INTO categories(name)
            VALUES (?)
            """, name);
    }

    private Long findCategoryIdByName(String name) {
        return jdbcTemplate.queryForObject(
            "SELECT id FROM categories WHERE name = ?",
            Long.class,
            name
        );
        /*
        if uncertain row does exits, use queryForList

        List<Long> results = jdbcTemplate.queryForList(
            "SELECT id FROM categories WHERE name = ?",
            Long.class,
            name
        );
        return results.isEmpty() ? null : results.get(0);
         */
    }

    private void insertDevProduct(
        String name, BigDecimal price,
        Integer stockQuantiy, Long categoryId,
        String description
    ) {
        jdbcTemplate.update("""
            INSERT INTO products(
                name,
                price,
                category_id,
                description,
                stock_quantity
            ) VALUES (?, ?, ?, ?, ?)
        """, name, price, categoryId, description, stockQuantiy);
    }
}
