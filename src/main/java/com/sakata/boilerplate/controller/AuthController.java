package com.sakata.boilerplate.controller;

import com.sakata.boilerplate.dto.*;
import com.sakata.boilerplate.dto.Auth.LoginRequest;
import com.sakata.boilerplate.dto.Auth.RegisterRequest;
import com.sakata.boilerplate.dto.Auth.TokenResponse;
import com.sakata.boilerplate.dto.User.UserResponse;
import com.sakata.boilerplate.security.JwtUtil;
import com.sakata.boilerplate.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest req) {
        System.out.println(">>>req: " + req);
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password()));

        // System.out.println(">>>auth: " + auth);
        return ResponseEntity.ok(new TokenResponse(jwtUtil.generate(auth)));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.ok(userService.register(req));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(Authentication auth) {
        return ResponseEntity.ok(userService.getByUsername(auth.getName()));
    }
}
