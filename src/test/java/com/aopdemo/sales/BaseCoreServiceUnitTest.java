package com.aopdemo.sales;

import com.aopdemo.sales.exception.BusinessException;
import com.aopdemo.sales.model.OrderStatus;
import com.aopdemo.sales.model.Product;
import com.aopdemo.sales.model.SalesOrder;
import com.aopdemo.sales.repository.ProductRepository;
import com.aopdemo.sales.repository.SalesOrderRepository;
import com.aopdemo.sales.service.OrderService;
import com.aopdemo.sales.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Kiểm thử đơn vị phần Cơ sở (Base Program Unit Tests - không dệt Aspect).
 * Minh họa chiến lược kiểm thử tách biệt phần lõi trước khi tích hợp AOP (Mục 2.6 & Bảng 3.2).
 */
@ExtendWith(MockitoExtension.class)
class BaseCoreServiceUnitTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private SalesOrderRepository salesOrderRepository;

    private ProductService productService;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository, salesOrderRepository);
        orderService = new OrderService(salesOrderRepository, productRepository);
    }

    @Test
    @DisplayName("TC01 [Cơ sở] ProductService.createProduct - Chuẩn hóa SKU và lưu sản phẩm mới")
    void createProduct_Success() {
        Product input = new Product("lap-999", "Asus Zenbook", "Laptop", new BigDecimal("25000000"), 10, "Mỏng nhẹ");
        when(productRepository.existsBySku("lap-999")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product saved = productService.createProduct(input);

        assertThat(saved.getSku()).isEqualTo("LAP-999");
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("TC02 [Cơ sở] ProductService.createProduct - Từ chối khi trùng mã SKU")
    void createProduct_DuplicateSku_ThrowsBusinessException() {
        Product input = new Product("LAP-001", "Duplicate", "Laptop", new BigDecimal("10000000"), 5, "");
        when(productRepository.existsBySku("LAP-001")).thenReturn(true);

        assertThatThrownBy(() -> productService.createProduct(input))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("đã tồn tại");
        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("TC03 [Cơ sở] OrderService.createOrder - Tính tổng tiền và trừ tồn kho chính xác")
    void createOrder_Success_DecrementsStock() {
        Product product = new Product("PHN-010", "iPhone 16", "Điện thoại", new BigDecimal("20000000"), 10, "");
        product.setId(1L);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(salesOrderRepository.save(any(SalesOrder.class))).thenAnswer(inv -> inv.getArgument(0));

        SalesOrder order = orderService.createOrder("Nguyễn Văn A", "0901234567", 1L, 3);

        assertThat(order.getTotalAmount()).isEqualByComparingTo("60000000");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(product.getStockQuantity()).isEqualTo(7);
        verify(productRepository).save(product);
    }

    @Test
    @DisplayName("TC04 [Cơ sở] OrderService.createOrder - Báo lỗi khi số lượng đặt vượt tồn kho")
    void createOrder_InsufficientStock_ThrowsBusinessException() {
        Product product = new Product("PHN-011", "Galaxy S25", "Điện thoại", new BigDecimal("25000000"), 2, "");
        product.setId(2L);
        when(productRepository.findById(2L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> orderService.createOrder("Trần Thị B", "0909999999", 2L, 5))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Tồn kho không đủ");
        assertThat(product.getStockQuantity()).isEqualTo(2);
        verify(salesOrderRepository, never()).save(any());
    }
}
