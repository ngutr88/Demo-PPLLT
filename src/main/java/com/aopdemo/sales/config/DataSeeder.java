package com.aopdemo.sales.config;

import com.aopdemo.sales.model.*;
import com.aopdemo.sales.repository.*;
import com.aopdemo.sales.service.AuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final AuditLogRepository auditLogRepository;

    public DataSeeder(UserRepository userRepository,
                      ProductRepository productRepository,
                      SalesOrderRepository salesOrderRepository,
                      AuditLogRepository auditLogRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.salesOrderRepository = salesOrderRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.saveAll(List.of(
                    new User("admin", AuthService.hashPassword("admin123"), "Nịnh Thanh Khương (Admin)", Role.ADMIN),
                    new User("staff", AuthService.hashPassword("staff123"), "Đặng Hải Anh (Nhân viên)", Role.STAFF)
            ));
        }

        if (productRepository.count() == 0) {
            Product p1 = productRepository.save(new Product("LAP-001", "MacBook Air M3 13 inch", "Laptop",
                    new BigDecimal("27990000"), 12, "Apple M3, 16GB RAM, 256GB SSD"));
            Product p2 = productRepository.save(new Product("LAP-002", "Dell XPS 13 9340", "Laptop",
                    new BigDecimal("34500000"), 4, "Intel Core Ultra 7, 16GB RAM, 512GB SSD"));
            Product p3 = productRepository.save(new Product("PHN-001", "iPhone 16 Pro 256GB", "Điện thoại",
                    new BigDecimal("28990000"), 18, "Titan Sa Mạc, Chip A18 Pro"));
            Product p4 = productRepository.save(new Product("PHN-002", "Samsung Galaxy S25 Ultra", "Điện thoại",
                    new BigDecimal("29990000"), 3, "Snapdragon 8 Elite, S-Pen tích hợp"));
            Product p5 = productRepository.save(new Product("ACC-001", "Tai nghe AirPods Pro 2 USB-C", "Phụ kiện",
                    new BigDecimal("5790000"), 25, "Chống ồn chủ động ANC, chip H2"));
            Product p6 = productRepository.save(new Product("ACC-002", "Bàn phím cơ Keychron K2 Pro", "Phụ kiện",
                    new BigDecimal("2490000"), 15, "QMK/VIA, Bluetooth 5.1, Hot-swap"));

            salesOrderRepository.saveAll(List.of(
                    new SalesOrder("ORD-261214-001", "Nguyễn Minh Tuấn", "0912345678", p1, 1, p1.getPrice(), OrderStatus.COMPLETED, "admin"),
                    new SalesOrder("ORD-261214-002", "Trần Thị Lan Anh", "0987654321", p3, 2, p3.getPrice(), OrderStatus.COMPLETED, "staff"),
                    new SalesOrder("ORD-261214-003", "Phạm Đức Hùng", "0905112233", p5, 3, p5.getPrice(), OrderStatus.PENDING, "staff"),
                    new SalesOrder("ORD-261214-004", "Lê Hoàng Nam", "0933445566", p6, 2, p6.getPrice(), OrderStatus.COMPLETED, "staff")
            ));

            auditLogRepository.save(new AuditLog(
                    "SYSTEM", "SYSTEM", "LoggingAspect", "DataSeeder", "initSeedData",
                    "[]", 12L, "SUCCESS", "Khởi tạo dữ liệu mẫu thành công (2 tài khoản, 6 sản phẩm, 4 đơn hàng)."
            ));
        }
    }
}
