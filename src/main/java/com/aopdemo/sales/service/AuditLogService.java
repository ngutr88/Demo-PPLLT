package com.aopdemo.sales.service;

import com.aopdemo.sales.model.AuditLog;
import com.aopdemo.sales.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service truy vấn nhật ký hệ thống (được loại trừ khỏi Pointcut ghi log để tránh ghi log đệ quy).
 */
@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public List<AuditLog> findLogs(String statusFilter) {
        if (statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter)) {
            return auditLogRepository.findTop100ByStatusOrderByTimestampDesc(statusFilter.toUpperCase());
        }
        return auditLogRepository.findTop100ByOrderByTimestampDesc();
    }

    public long countAll() { return auditLogRepository.count(); }
    public long countByStatus(String status) { return auditLogRepository.countByStatus(status); }
}
