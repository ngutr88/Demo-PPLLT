package com.aopdemo.sales.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Cross-cutting Concern 3: Exception Handling Aspect (@Order(3)).
 * Minh họa @AfterThrowing Advice: bắt và chuẩn hóa thông tin ngoại lệ phát sinh từ tầng Service.
 */
@Aspect
@Component
@Order(3)
public class ExceptionHandlingAspect {

    private static final Logger log = LoggerFactory.getLogger(ExceptionHandlingAspect.class);

    @AfterThrowing(
            pointcut = "execution(* com.aopdemo.sales.service.*.*(..)) && !within(com.aopdemo.sales.service.AuditLogService)",
            throwing = "ex"
    )
    public void handleServiceException(JoinPoint joinPoint, Throwable ex) {
        log.warn("[AOP-EXCEPTION] Ngoại lệ {} tại JoinPoint {}: {}",
                ex.getClass().getSimpleName(),
                joinPoint.getSignature().toShortString(),
                ex.getMessage());
    }
}
