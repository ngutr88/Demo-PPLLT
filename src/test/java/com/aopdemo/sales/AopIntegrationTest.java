package com.aopdemo.sales;

import com.aopdemo.sales.exception.AccessDeniedException;
import com.aopdemo.sales.model.AuditLog;
import com.aopdemo.sales.model.Product;
import com.aopdemo.sales.model.Role;
import com.aopdemo.sales.repository.AuditLogRepository;
import com.aopdemo.sales.security.UserContext;
import com.aopdemo.sales.security.UserSession;
import com.aopdemo.sales.service.AuthService;
import com.aopdemo.sales.service.OrderService;
import com.aopdemo.sales.service.ProductService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Kiểm thử tích hợp hệ thống sau khi dệt Aspect (Aspect-Integrated Tests).
 * Xác minh Pointcut, @Before / @Around / @AfterThrowing Advice và thứ tự ưu tiên @Order(1..3).
 */
@SpringBootTest
class AopIntegrationTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private AuthService authService;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    @DisplayName("TC05 [Tích hợp Aspect] AuthorizationAspect chặn STAFF gọi ProductService.createProduct()")
    void staffCannotCreateProduct_BlockedByAuthorizationAspect() {
        UserContext.setCurrentUser(new UserSession(2L, "staff", "Nhân viên", Role.STAFF));
        Product p = new Product("TEST-STAFF", "Blocked Product", "Laptop", new BigDecimal("10000000"), 5, "");

        assertThatThrownBy(() -> productService.createProduct(p))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("AuthorizationAspect");
    }

    @Test
    @DisplayName("TC06 [Tích hợp Aspect] AuthorizationAspect chặn người dùng chưa đăng nhập gọi ProductService.findAll()")
    void guestCannotViewProducts_BlockedByRequireAuth() {
        UserContext.clear();

        assertThatThrownBy(() -> productService.findAll())
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Vui lòng đăng nhập");
    }

    @Test
    @DisplayName("TC07 [Tích hợp Aspect] ADMIN tạo & xóa sản phẩm thành công, LoggingAspect tự động ghi AuditLog SUCCESS")
    void adminCreateAndDeleteProduct_LoggedByLoggingAspect() {
        UserContext.setCurrentUser(new UserSession(1L, "admin", "Quản trị viên", Role.ADMIN));
        long logsBefore = auditLogRepository.count();

        Product created = productService.createProduct(
                new Product("AOP-TEST-01", "Sản phẩm kiểm thử AOP", "Phụ kiện", new BigDecimal("1500000"), 8, "Test"));
        assertThat(created.getId()).isNotNull();

        productService.deleteProduct(created.getId());

        long logsAfter = auditLogRepository.count();
        assertThat(logsAfter).isGreaterThanOrEqualTo(logsBefore + 2);

        List<AuditLog> recent = auditLogRepository.findTop100ByOrderByTimestampDesc();
        assertThat(recent).anyMatch(l ->
                "ProductService".equals(l.getTargetClass())
                        && "createProduct".equals(l.getMethodName())
                        && "SUCCESS".equals(l.getStatus())
                        && "admin".equals(l.getUsername()));
    }

    @Test
    @DisplayName("TC08 [Tích hợp Aspect] Kiểm tra thứ tự ưu tiên @Order: LoggingAspect (@Order 1) ghi nhận ACCESS_DENIED từ AuthorizationAspect (@Order 2)")
    void aspectPrecedence_LoggingAspectRecordsAccessDeniedFromAuthorizationAspect() {
        UserContext.setCurrentUser(new UserSession(2L, "staff", "Nhân viên", Role.STAFF));

        assertThatThrownBy(() -> orderService.deleteOrder(1L))
                .isInstanceOf(AccessDeniedException.class);

        List<AuditLog> deniedLogs = auditLogRepository.findTop100ByStatusOrderByTimestampDesc("ACCESS_DENIED");
        assertThat(deniedLogs).anyMatch(l ->
                "OrderService".equals(l.getTargetClass())
                        && "deleteOrder".equals(l.getMethodName())
                        && "staff".equals(l.getUsername())
                        && "ACCESS_DENIED".equals(l.getStatus()));
    }

    @Test
    @DisplayName("TC09 [Tích hợp Aspect] LoggingAspect tự động che mật khẩu (******) khi ghi log AuthService.login()")
    void loggingAspect_MasksPasswordInAuditLog() {
        UserSession session = authService.login("admin", "admin123");
        assertThat(session.getRole()).isEqualTo(Role.ADMIN);

        List<AuditLog> recent = auditLogRepository.findTop100ByOrderByTimestampDesc();
        assertThat(recent).anyMatch(l ->
                "AuthService".equals(l.getTargetClass())
                        && "login".equals(l.getMethodName())
                        && l.getArguments().contains("******")
                        && !l.getArguments().contains("admin123"));
    }
}
