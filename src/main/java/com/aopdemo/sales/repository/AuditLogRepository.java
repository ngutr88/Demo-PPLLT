package com.aopdemo.sales.repository;

import com.aopdemo.sales.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findTop100ByOrderByTimestampDesc();
    List<AuditLog> findTop100ByStatusOrderByTimestampDesc(String status);
    long countByStatus(String status);
}
