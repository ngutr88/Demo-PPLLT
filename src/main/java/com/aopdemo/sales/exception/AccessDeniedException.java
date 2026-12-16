package com.aopdemo.sales.exception;

public class AccessDeniedException extends RuntimeException {
    private final String requiredRoles;
    private final String actualRole;

    public AccessDeniedException(String message, String requiredRoles, String actualRole) {
        super(message);
        this.requiredRoles = requiredRoles;
        this.actualRole = actualRole;
    }

    public String getRequiredRoles() { return requiredRoles; }
    public String getActualRole() { return actualRole; }
}
