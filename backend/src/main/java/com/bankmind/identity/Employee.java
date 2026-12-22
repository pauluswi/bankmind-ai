package com.bankmind.identity;

public record Employee(String id, String username, String displayName, String password, Role role, String department) {
}
