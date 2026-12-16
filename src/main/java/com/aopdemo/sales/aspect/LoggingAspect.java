package com.aopdemo.sales.aspect;

import com.aopdemo.sales.exception.AccessDeniedException;
import com.aopdemo.sales.model.AuditLog;
import com.aopdemo.sales.repository.AuditLogRepository;
import com.aopdemo.sales.security.UserContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Cross-cutting Concern 1: Logging Aspect (@Order(1) - lớp bọc ngoài cùng).
 * Tự động chặn tại tất cả Join Point của tầng Service bằng @Around Advice
 * để ghi nhận người thực hiện, phương thức, tham số, thời gian thực thi và trạng thái.
 */
@Aspect
@Component
@Order(1)
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);
    private final AuditLogRepository auditLogRepository;

    public LoggingAspect(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Pointcut("execution(* com.aopdemo.sales.service.*.*(..)) && !within(com.aopdemo.sales.service.AuditLogService)")
    public void serviceLayerPointcut() {
    }

    @Around("serviceLayerPointcut()")
    public Object logServiceExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long startNanos = System.nanoTime();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String argsText = formatArguments(methodName, joinPoint.getArgs());
        String username = UserContext.getCurrentUsername();
        String userRole = UserContext.getCurrentRoleName();

        try {
            Object result = joinPoint.proceed();
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;

            // Nếu vừa đăng nhập thành công, cập nhật lại actor hiển thị trong log
            if ("login".equals(methodName) && joinPoint.getArgs().length > 0) {
                username = String.valueOf(joinPoint.getArgs()[0]);
            }

            log.info("[AOP-LOG][SUCCESS] user={}({}) | {}.{}({}) | {}ms",
                    username, userRole, className, methodName, argsText, durationMs);

            auditLogRepository.save(new AuditLog(
                    username, userRole, "LoggingAspect (@Around)",
                    className, methodName, argsText, durationMs,
                    "SUCCESS", "Thực thi thành công"
            ));
            return result;

        } catch (AccessDeniedException ex) {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
            log.warn("[AOP-LOG][ACCESS_DENIED] user={}({}) | {}.{}({}) | {}ms | reason={}",
                    username, userRole, className, methodName, argsText, durationMs, ex.getMessage());

            auditLogRepository.save(new AuditLog(
                    username, userRole, "AuthorizationAspect (@Before)",
                    className, methodName, argsText, durationMs,
                    "ACCESS_DENIED", truncate(ex.getMessage(), 480)
            ));
            throw ex;

        } catch (Throwable ex) {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
            log.error("[AOP-LOG][ERROR] user={}({}) | {}.{}({}) | {}ms | error={}",
                    username, userRole, className, methodName, argsText, durationMs, ex.getMessage());

            auditLogRepository.save(new AuditLog(
                    username, userRole, "LoggingAspect (@Around)",
                    className, methodName, argsText, durationMs,
                    "ERROR", truncate(ex.getMessage(), 480)
            ));
            throw ex;
        }
    }

    private String formatArguments(String methodName, Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        // Che giấu mật khẩu ở tham số thứ 2 của login/register
        if (("login".equals(methodName) || "register".equals(methodName)) && args.length >= 2) {
            Object[] masked = Arrays.copyOf(args, args.length);
            masked[1] = "******";
            return truncate(Arrays.toString(masked), 480);
        }
        String joined = Arrays.stream(args)
                .map(arg -> arg == null ? "null" : arg.toString())
                .collect(Collectors.joining(", ", "[", "]"));
        return truncate(joined, 480);
    }

    private String truncate(String value, int maxLen) {
        if (value == null) return "";
        return value.length() <= maxLen ? value : value.substring(0, maxLen - 3) + "...";
    }
}
