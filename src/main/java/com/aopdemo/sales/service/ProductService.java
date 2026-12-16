package com.aopdemo.sales.service;

import com.aopdemo.sales.annotation.RequireAuth;
import com.aopdemo.sales.annotation.RequireRole;
import com.aopdemo.sales.exception.BusinessException;
import com.aopdemo.sales.model.Product;
import com.aopdemo.sales.model.Role;
import com.aopdemo.sales.repository.ProductRepository;
import com.aopdemo.sales.repository.SalesOrderRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Core Concern: Nghiệp vụ quản lý Sản phẩm (CRUD).
 * Tuân thủ SRP - toàn bộ Logging và Kiểm tra quyền Admin được tách sang Aspect.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SalesOrderRepository salesOrderRepository;

    public ProductService(ProductRepository productRepository, SalesOrderRepository salesOrderRepository) {
        this.productRepository = productRepository;
        this.salesOrderRepository = salesOrderRepository;
    }

    @RequireAuth
    public List<Product> findAll() {
        return productRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @RequireAuth
    public List<Product> search(String keyword, String category) {
        if (keyword != null && !keyword.isBlank()) {
            return productRepository.findByNameContainingIgnoreCaseOrSkuContainingIgnoreCaseOrderByIdDesc(
                    keyword.trim(), keyword.trim());
        }
        if (category != null && !category.isBlank()) {
            return productRepository.findByCategoryOrderByIdDesc(category.trim());
        }
        return findAll();
    }

    public List<String> findAllCategories() {
        return productRepository.findAllCategories();
    }

    @RequireAuth
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy sản phẩm với ID = " + id));
    }

    @RequireRole({Role.ADMIN})
    public Product createProduct(Product product) {
        if (productRepository.existsBySku(product.getSku().trim())) {
            throw new BusinessException("Mã SKU '" + product.getSku() + "' đã tồn tại trong hệ thống.");
        }
        product.setSku(product.getSku().trim().toUpperCase());
        return productRepository.save(product);
    }

    @RequireRole({Role.ADMIN})
    public Product updateProduct(Long id, Product updated) {
        Product existing = findById(id);
        existing.setName(updated.getName());
        existing.setCategory(updated.getCategory());
        existing.setPrice(updated.getPrice());
        existing.setStockQuantity(updated.getStockQuantity());
        existing.setDescription(updated.getDescription());
        return productRepository.save(existing);
    }

    @RequireRole({Role.ADMIN})
    public void deleteProduct(Long id) {
        Product existing = findById(id);
        if (salesOrderRepository.existsByProductId(id)) {
            throw new BusinessException("Không thể xóa sản phẩm '" + existing.getName() + "' vì đã phát sinh đơn hàng.");
        }
        productRepository.delete(existing);
    }
}
