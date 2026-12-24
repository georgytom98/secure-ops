package com.gio.secureops.product;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long>,
    JpaSpecificationExecutor<Product> {

    List<Product> findByNameContainingIgnoreCase(String name);

    List<Product> findByPriceGreaterThanEqual(BigDecimal price);

    List<Product> findByPriceLessThanEqual(BigDecimal price);

    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    List<Product> findByNameContainingIgnoreCaseAndPriceBetween(
        String name,
        BigDecimal minPrice,
        BigDecimal maxPrice
    );

    List<Product> findByStockQuantityLessThanEqualOrderByStockQuantityAsc(Integer stockQuantity);
    
    boolean existsByCategoryId(Long categoryId);
    
    @Query(
        """
        select p from Product p
        where lower(p.name) like lower(concat('%', :name, '%'))
        and p.price BETWEEN :minPrice and :maxPrice
        """
    )
    List<Product> searchByNameAndPriceRange(
        @Param("name") String name,
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice
    );

    @Query(
       """
        select p from Product p
        where p.price >= :minPrice
        order by p.price desc
       """
    )
    List<Product> findProductAtleastOrderByPriceDesc(
        @Param("minPrice") BigDecimal minPrice
    );

    @Query(value =
        """
        select * from Product
        where price >= :minPrice
        order by price desc
        """, nativeQuery = true)
    List<Product> findProductAtleastNative(
        @Param("minPrice") BigDecimal minPrice
    );
}
