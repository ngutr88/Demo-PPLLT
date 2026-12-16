package com.aopdemo.sales.service;

import com.aopdemo.sales.annotation.RequireAuth;
import com.aopdemo.sales.annotation.RequireRole;
import com.aopdemo.sales.exception.BusinessException;
import com.aopdemo.sales.model.OrderStatus;
import com.aopdemo.sales.model.Product;
import com.aopdemo.sales.model.Role;
import com.aopdemo.sales.model.SalesOrder;
import com.aopdemo.sales.repository.ProductRepository;
import com.aopdemo.sales.repository.SalesOrderRepository;
import com.aopdemo.sales.security.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Core Concern: Nghiệp vụ quản lý Đơn hàng (Tạo đơn, trừ tồn kho, cập nhật trạng thái, xóa đơn).
 * Tuân thủ SRP - không có mã ghi log hay kiểm tra phân quyền thủ công.
 */
@Service
public class OrderService {

    private final SalesOrderRepository salesOrderRepository;
    private final ProductRepository productRepository;

    public OrderService(SalesOrderRepository salesOrderRepository, ProductRepository productRepository) {
        this.salesOrderRepository = salesOrderRepository;
        this.productRepository = productRepository;
    }

    @RequireAuth
    public List<SalesOrder> findAll() {
        return salesOrderRepository.findAllByOrderByCreatedAtDesc();
    }

    @RequireAuth
    public SalesOrder findById(Long id) {
        return salesOrderRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đơn hàng với ID = " + id));
    }

    @RequireRole({Role.ADMIN, Role.STAFF})
    @Transactional
    public SalesOrder createOrder(String customerName, String customerPhone, Long productId, Integer quantity) {
        if (customerName == null || customerName.isBlank()) {
            throw new BusinessException("Tên khách hàng không được để trống.");
        }
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("Số lượng đặt hàng phải lớn hơn 0.");
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("Sản phẩm không tồn tại."));

        if (product.getStockQuantity() < quantity) {
            throw new BusinessException("Tồn kho không đủ! Sản phẩm '" + product.getName()
                    + "' chỉ còn " + product.getStockQuantity() + " chiếc.");
        }

        // Trừ tồn kho
        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);

        String orderCode = "ORD-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd-HHmmss"));
        String actor = UserContext.getCurrentUsername();

        SalesOrder order = new SalesOrder(
                orderCode,
                customerName.trim(),
                customerPhone != null ? customerPhone.trim() : "",
                product,
                quantity,
                product.getPrice(),
                OrderStatus.PENDING,
                actor
        );
        return salesOrderRepository.save(order);
    }

    @RequireRole({Role.ADMIN, Role.STAFF})
    @Transactional
    public SalesOrder updateOrderStatus(Long orderId, OrderStatus newStatus) {
        SalesOrder order = findById(orderId);
        OrderStatus oldStatus = order.getStatus();

        if (oldStatus == newStatus) {
            return order;
        }
        // Hoàn lại tồn kho nếu chuyển sang CANCELLED
        if (newStatus == OrderStatus.CANCELLED && oldStatus != OrderStatus.CANCELLED) {
            Product product = order.getProduct();
            product.setStockQuantity(product.getStockQuantity() + order.getQuantity());
            productRepository.save(product);
        }
        order.setStatus(newStatus);
        return salesOrderRepository.save(order);
    }

    @RequireRole({Role.ADMIN})
    @Transactional
    public void deleteOrder(Long orderId) {
        SalesOrder order = findById(orderId);
        salesOrderRepository.delete(order);
    }
}
