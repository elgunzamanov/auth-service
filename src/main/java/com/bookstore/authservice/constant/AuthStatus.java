package com.bookstore.userservice.constant;

import lombok.Getter;

@Getter
public enum UserStatus {
    CREATED("User created successfully."),
    UPDATED("User updated successfully."),
    DELETED("User deleted successfully.");

    private final String message;

    UserStatus(String message) {
        this.message = message;
    }
}
