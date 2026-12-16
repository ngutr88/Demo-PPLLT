package com.aopdemo.sales.service;

import com.aopdemo.sales.exception.BusinessException;
import com.aopdemo.sales.model.Role;
import com.aopdemo.sales.model.User;
import com.aopdemo.sales.repository.UserRepository;
import com.aopdemo.sales.security.UserSession;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

/**
 * Core Concern: Quản lý xác thực và tài khoản người dùng.
 * Tuân thủ SRP - không chứa mã ghi nhật ký (Logging) hay kiểm soát truy cập rải rác.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserSession login(String username, String rawPassword) {
        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new BusinessException("Tài khoản hoặc mật khẩu không chính xác."));
        if (!user.getPasswordHash().equals(hashPassword(rawPassword))) {
            throw new BusinessException("Tài khoản hoặc mật khẩu không chính xác.");
        }
        return new UserSession(user.getId(), user.getUsername(), user.getFullName(), user.getRole());
    }

    public User register(String username, String rawPassword, String fullName) {
        String normalized = username.trim().toLowerCase();
        if (normalized.length() < 3) {
            throw new BusinessException("Tên đăng nhập phải có ít nhất 3 ký tự.");
        }
        if (rawPassword == null || rawPassword.length() < 4) {
            throw new BusinessException("Mật khẩu phải có ít nhất 4 ký tự.");
        }
        if (userRepository.existsByUsername(normalized)) {
            throw new BusinessException("Tên đăng nhập '" + normalized + "' đã tồn tại.");
        }
        User newUser = new User(normalized, hashPassword(rawPassword), fullName.trim(), Role.STAFF);
        return userRepository.save(newUser);
    }

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    public static String hashPassword(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
