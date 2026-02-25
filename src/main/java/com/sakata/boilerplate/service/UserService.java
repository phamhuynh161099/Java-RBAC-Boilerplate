package com.sakata.boilerplate.service;

import com.sakata.boilerplate.dto.*;
import com.sakata.boilerplate.dto.Auth.RegisterRequest;
import com.sakata.boilerplate.dto.Permission.PermissionResponse;
import com.sakata.boilerplate.dto.Role.RoleResponse;
import com.sakata.boilerplate.dto.User.UserResponse;
import com.sakata.boilerplate.models.*;
import com.sakata.boilerplate.models.Permission;
import com.sakata.boilerplate.models.Role;
import com.sakata.boilerplate.models.User;
import com.sakata.boilerplate.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder encoder;

    public UserResponse register(RegisterRequest req) {
        if (userRepo.existsByUsername(req.username()))
            throw new IllegalArgumentException("Username already taken");

        Role defaultRole = roleRepo.findByName("USER")
                .orElseThrow(() -> new RuntimeException("Default role USER not found"));

        User user = User.builder()
                .username(req.username())
                .email(req.email())
                .password(encoder.encode(req.password()))
                .roles(new HashSet<>(Set.of(defaultRole)))
                .build();

        return toResponse(userRepo.save(user));
    }

    @Transactional(readOnly = true)
    public UserResponse getByUsername(String username) {
        return toResponse(userRepo.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("User not found")));
    }

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return toResponse(userRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found")));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAll() {
        return userRepo.findAll().stream().map(this::toResponse).toList();
    }

    public UserResponse assignRoles(Long userId, List<Long> roleIds) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        Set<Role> roles = new HashSet<>(roleRepo.findAllById(roleIds));
        user.setRoles(roles);
        return toResponse(userRepo.save(user));
    }

    public void delete(Long id) {
        userRepo.deleteById(id);
    }

    private UserResponse toResponse(com.sakata.boilerplate.models.User user) {
        var roles = user.getRoles().stream()
                .map(r -> new RoleResponse(r.getId(), r.getName(), r.getDescription(),
                        r.getPermissions().stream()
                                .map(p -> new PermissionResponse(p.getId(), p.getName(), p.getResource(), p.getAction(),
                                        p.getDescription()))
                                .toList()))
                .toList();

        var permissions = user.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .map(Permission::getName)
                .distinct().sorted().toList();

        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(),
                user.isEnabled(), roles, permissions);
    }
}
