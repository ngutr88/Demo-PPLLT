package com.aopdemo.sales.repository;

import com.aopdemo.sales.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySku(String sku);
    boolean existsBySku(String sku);
    List<Product> findByCategoryOrderByIdDesc(String category);

    @Query("SELECT DISTINCT p.category FROM Product p ORDER BY p.category")
    List<String> findAllCategories();

    List<Product> findByNameContainingIgnoreCaseOrSkuContainingIgnoreCaseOrderByIdDesc(String name, String sku);
    long countByStockQuantityLessThanEqual(int threshold);
}
