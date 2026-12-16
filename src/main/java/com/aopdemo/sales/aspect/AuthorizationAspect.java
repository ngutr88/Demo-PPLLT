package com.aopdemo.sales.aspect;

import com.aopdemo.sales.annotation.RequireAuth;
import com.aopdemo.sales.annotation.RequireRole;
import com.aopdemo.sales.exception.AccessDeniedException;
import com.aopdemo.sales.model.Role;
import com.aopdemo.sales.security.UserContext;
import com.aopdemo.sales.security.UserSession;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Cross-cutting Concern 2: Authorization / Security Aspect (@Order(2)).
 * Dùng @Before Advice chặn trước mọi phương thức gắn @RequireAuth hoặc @RequireRole.
 * Nếu người dùng chưa đăng nhập hoặc không đủ quyền, Aspect ném AccessDeniedException
 * trước khi logic nghiệp vụ lõi kịp chạy.
 */
@Aspect
@Component
@Order(2)
public class AuthorizationAspect {

    private static final Logger log = LoggerFactory.getLogger(AuthorizationAspect.class);

    @Before("@annotation(requireAuth)")
    public void checkAuthenticated(JoinPoint joinPoint, RequireAuth requireAuth) {
        UserSession currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            String method = joinPoint.getSignature().toShortString();
            log.warn("[AOP-AUTH] Chặn truy cập chưa xác thực vào {}", method);
            throw new AccessDeniedException(
                    "Vui lòng đăng nhập để thực hiện thao tác: " + method,
                    "AUTHENTICATED",
                    "GUEST"
            );
        }
    }

    @Before("@annotation(requireRole)")
    public void checkRole(JoinPoint joinPoint, RequireRole requireRole) {
        UserSession currentUser = UserContext.getCurrentUser();
        String method = joinPoint.getSignature().toShortString();
        String requiredRolesStr = Arrays.stream(requireRole.value())
                .map(Role::name)
                .collect(Collectors.joining(", "));

        if (currentUser == null) {
            log.warn("[AOP-AUTH] Chặn truy cập chưa đăng nhập vào {} (yêu cầu: [{}])", method, requiredRolesStr);
            throw new AccessDeniedException(
                    "Chưa đăng nhập! Chức năng " + method + " yêu cầu quyền [" + requiredRolesStr + "].",
                    requiredRolesStr,
                    "GUEST"
            );
        }

        boolean allowed = Arrays.asList(requireRole.value()).contains(currentUser.getRole());
        if (!allowed) {
            log.warn("[AOP-AUTH] Từ chối quyền: user='{}' (role={}) cố gọi {} (yêu cầu=[{}])",
                    currentUser.getUsername(), currentUser.getRole(), method, requiredRolesStr);
            throw new AccessDeniedException(
                    "Truy cập bị chặn bởi AuthorizationAspect! Chức năng " + method
                            + " chỉ dành cho quyền [" + requiredRolesStr + "], tài khoản '"
                            + currentUser.getUsername() + "' hiện có quyền [" + currentUser.getRole().name() + "].",
                    requiredRolesStr,
                    currentUser.getRole().name()
            );
        }
    }
}
