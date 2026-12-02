package com.example.inventory.controller;

import com.example.inventory.dto.CreateUserRequest;
import com.example.inventory.dto.EnabledRequest;
import com.example.inventory.dto.UserResponse;
import com.example.inventory.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users (ADMIN only)", description = "Manage ADMIN and STOCK_USER accounts")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a user with the ADMIN or STOCK_USER role")
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return userService.create(request);
    }

    @GetMapping
    @Operation(summary = "List all users")
    public List<UserResponse> list() {
        return userService.getAll();
    }

    @PutMapping("/{id}/enabled")
    @Operation(summary = "Enable or disable a user account")
    public UserResponse setEnabled(@PathVariable Long id,
                                   @Valid @RequestBody EnabledRequest request,
                                   Authentication authentication) {
        return userService.setEnabled(id, request.enabled(), authentication.getName());
    }
}
