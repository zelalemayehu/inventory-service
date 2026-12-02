package com.example.inventory.service.impl;

import com.example.inventory.dto.CreateUserRequest;
import com.example.inventory.dto.UserResponse;
import com.example.inventory.entity.AppUser;
import com.example.inventory.exception.DuplicateResourceException;
import com.example.inventory.exception.OperationNotAllowedException;
import com.example.inventory.exception.ResourceNotFoundException;
import com.example.inventory.repository.UserRepository;
import com.example.inventory.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String username = request.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username '" + username + "' is already taken");
        }
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        return toResponse(userRepository.save(user));
    }

    @Override
    public List<UserResponse> getAll() {
        return userRepository.findAll().stream().map(UserServiceImpl::toResponse).toList();
    }

    @Override
    @Transactional
    public UserResponse setEnabled(Long id, boolean enabled, String actingUsername) {
        AppUser user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User " + id + " not found"));
        if (!enabled && user.getUsername().equals(actingUsername)) {
            throw new OperationNotAllowedException("You cannot disable your own account");
        }
        user.setEnabled(enabled);
        return toResponse(user);
    }

    private static UserResponse toResponse(AppUser u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getRole(), u.isEnabled(), u.getCreatedAt());
    }
}
