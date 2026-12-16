package com.aopdemo.sales.model;

public enum Role {
    ADMIN("Quản trị viên"),
    STAFF("Nhân viên bán hàng");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
