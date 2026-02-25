package com.sakata.boilerplate.controller;

import com.sakata.boilerplate.dto.*;
import com.sakata.boilerplate.service.UserService;
import com.sakata.boilerplate.dto.User.AssignRolesRequest;
import com.sakata.boilerplate.dto.User.UserResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // Requires permission "user:read" OR role ADMIN
    @GetMapping
    @PreAuthorize("hasAuthority('user:read')")
    public List<UserResponse> list() {
        return userService.getAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('user:read')")
    public UserResponse get(@PathVariable Long id) {
        return userService.getById(id);
    }

    @PutMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('user:update') and hasRole('ADMIN')")
    public UserResponse assignRoles(@PathVariable Long id,
                                    @Valid @RequestBody AssignRolesRequest req) {
        return userService.assignRoles(id, req.roleIds());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('user:delete')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
