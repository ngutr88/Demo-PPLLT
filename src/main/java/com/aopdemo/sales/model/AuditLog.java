package com.aopdemo.sales.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    @Column(nullable = false, length = 60)
    private String username;

    @Column(nullable = false, length = 30)
    private String userRole;

    @Column(nullable = false, length = 80)
    private String aspectName;

    @Column(nullable = false, length = 100)
    private String targetClass;

    @Column(nullable = false, length = 100)
    private String methodName;

    @Column(length = 500)
    private String arguments;

    @Column(nullable = false)
    private Long executionTimeMs;

    @Column(nullable = false, length = 25)
    private String status; // SUCCESS, ACCESS_DENIED, ERROR

    @Column(length = 500)
    private String message;

    public AuditLog() {}

    public AuditLog(String username, String userRole, String aspectName, String targetClass,
                    String methodName, String arguments, Long executionTimeMs, String status, String message) {
        this.timestamp = LocalDateTime.now();
        this.username = username;
        this.userRole = userRole;
        this.aspectName = aspectName;
        this.targetClass = targetClass;
        this.methodName = methodName;
        this.arguments = arguments;
        this.executionTimeMs = executionTimeMs;
        this.status = status;
        this.message = message;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getUserRole() { return userRole; }
    public void setUserRole(String userRole) { this.userRole = userRole; }

    public String getAspectName() { return aspectName; }
    public void setAspectName(String aspectName) { this.aspectName = aspectName; }

    public String getTargetClass() { return targetClass; }
    public void setTargetClass(String targetClass) { this.targetClass = targetClass; }

    public String getMethodName() { return methodName; }
    public void setMethodName(String methodName) { this.methodName = methodName; }

    public String getArguments() { return arguments; }
    public void setArguments(String arguments) { this.arguments = arguments; }

    public Long getExecutionTimeMs() { return executionTimeMs; }
    public void setExecutionTimeMs(Long executionTimeMs) { this.executionTimeMs = executionTimeMs; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
