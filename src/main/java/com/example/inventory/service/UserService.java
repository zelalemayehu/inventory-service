package com.example.inventory.service;

import com.example.inventory.dto.CreateUserRequest;
import com.example.inventory.dto.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse create(CreateUserRequest request);

    List<UserResponse> getAll();

    /** Enables or disables an account. An admin cannot disable their own account. */
    UserResponse setEnabled(Long id, boolean enabled, String actingUsername);
}
