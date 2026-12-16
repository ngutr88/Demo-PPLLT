package com.aopdemo.sales.repository;

import com.aopdemo.sales.model.OrderStatus;
import com.aopdemo.sales.model.SalesOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {
    List<SalesOrder> findAllByOrderByCreatedAtDesc();
    List<SalesOrder> findTop5ByOrderByCreatedAtDesc();
    long countByStatus(OrderStatus status);
    boolean existsByProductId(Long productId);
}
