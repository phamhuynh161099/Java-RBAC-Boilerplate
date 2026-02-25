package com.sakata.boilerplate.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sakata.boilerplate.dto.Role.AssignPermissionsRequest;
import com.sakata.boilerplate.dto.Role.CreateRoleRequest;
import com.sakata.boilerplate.dto.Role.RoleResponse;
import com.sakata.boilerplate.service.RoleService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping
    @PreAuthorize("hasAuthority('role:read')")
    public List<RoleResponse> list() {
        return roleService.getAll();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('role:write')")
    public RoleResponse create(@Valid @RequestBody CreateRoleRequest req) {
        return roleService.create(req);
    }

    @PutMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('role:update')")
    public RoleResponse assignPermissions(@PathVariable Long id,
            @RequestBody AssignPermissionsRequest req) {
        return roleService.assignPermissions(id, req.permissionIds());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('role:delete')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
