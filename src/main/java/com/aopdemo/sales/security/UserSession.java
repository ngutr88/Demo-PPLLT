package com.aopdemo.sales.security;

import com.aopdemo.sales.model.Role;
import java.io.Serializable;

public class UserSession implements Serializable {
    private final Long userId;
    private final String username;
    private final String fullName;
    private final Role role;

    public UserSession(Long userId, String username, String fullName, Role role) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
    public boolean isAdmin() { return role == Role.ADMIN; }
}
