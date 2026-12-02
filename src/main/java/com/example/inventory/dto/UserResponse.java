package com.example.inventory.dto;

import com.example.inventory.entity.Role;

import java.time.Instant;

public record UserResponse(Long id, String username, Role role, boolean enabled, Instant createdAt) {
}
