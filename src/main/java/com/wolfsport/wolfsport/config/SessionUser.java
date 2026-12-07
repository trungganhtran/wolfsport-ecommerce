package com.wolfsport.wolfsport.config;

import java.io.Serializable;

import com.wolfsport.wolfsport.entity.User;

public record SessionUser(Long id, String fullName, String role) implements Serializable {

    public static final String KEY = "currentUser";

    public static SessionUser of(User user) {
        String role = user.getRole() == null ? "" : user.getRole().trim().toUpperCase();
        return new SessionUser(user.getUserId(), user.getFullName(), role);
    }

    // Getter kiểu JavaBean để Thymeleaf đọc được: ${currentUser.fullName}
    public String getFullName() {
        return fullName;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}