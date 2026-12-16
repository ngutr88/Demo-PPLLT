package com.aopdemo.sales.service;

import com.aopdemo.sales.annotation.RequireAuth;
import com.aopdemo.sales.model.OrderStatus;
import com.aopdemo.sales.model.SalesOrder;
import com.aopdemo.sales.repository.AuditLogRepository;
import com.aopdemo.sales.repository.ProductRepository;
import com.aopdemo.sales.repository.SalesOrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * Core Concern: Tổng hợp số liệu thống kê Dashboard.
 */
@Service
public class DashboardService {

    private final ProductRepository productRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final AuditLogRepository auditLogRepository;

    public DashboardService(ProductRepository productRepository,
                            SalesOrderRepository salesOrderRepository,
                            AuditLogRepository auditLogRepository) {
        this.productRepository = productRepository;
        this.salesOrderRepository = salesOrderRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @RequireAuth
    public DashboardSummary getSummary() {
        List<SalesOrder> allOrders = salesOrderRepository.findAllByOrderByCreatedAtDesc();

        BigDecimal totalRevenue = allOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED)
                .map(SalesOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal pendingRevenue = allOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.PENDING)
                .map(SalesOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, BigDecimal> revenueByCategory = new LinkedHashMap<>();
        for (SalesOrder order : allOrders) {
            if (order.getStatus() != OrderStatus.CANCELLED) {
                String cat = order.getProduct().getCategory();
                revenueByCategory.merge(cat, order.getTotalAmount(), BigDecimal::add);
            }
        }

        return new DashboardSummary(
                totalRevenue,
                pendingRevenue,
                allOrders.size(),
                salesOrderRepository.countByStatus(OrderStatus.COMPLETED),
                salesOrderRepository.countByStatus(OrderStatus.PENDING),
                productRepository.count(),
                productRepository.countByStockQuantityLessThanEqual(5),
                auditLogRepository.count(),
                auditLogRepository.countByStatus("ACCESS_DENIED"),
                revenueByCategory,
                salesOrderRepository.findTop5ByOrderByCreatedAtDesc()
        );
    }

    public record DashboardSummary(
            BigDecimal totalRevenue,
            BigDecimal pendingRevenue,
            long totalOrders,
            long completedOrders,
            long pendingOrders,
            long totalProducts,
            long lowStockProducts,
            long totalAuditLogs,
            long deniedAttempts,
            Map<String, BigDecimal> revenueByCategory,
            List<SalesOrder> recentOrders
    ) {}
}
