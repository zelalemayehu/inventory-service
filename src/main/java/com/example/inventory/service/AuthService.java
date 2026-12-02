package com.example.inventory.service;

import com.example.inventory.dto.LoginRequest;
import com.example.inventory.dto.LoginResponse;

public interface AuthService {

    /** Verifies the credentials and returns a signed JWT. Throws AuthenticationException on failure. */
    LoginResponse login(LoginRequest request);
}
