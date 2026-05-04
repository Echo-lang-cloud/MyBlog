package com.xch.myblog.controller;

import com.xch.myblog.common.ApiResponse;
import com.xch.myblog.dto.auth.AuthLoginRequest;
import com.xch.myblog.dto.auth.AuthRegisterRequest;
import com.xch.myblog.dto.auth.AuthResponse;
import com.xch.myblog.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody AuthRegisterRequest req) {
        return ApiResponse.success(authService.register(req));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody AuthLoginRequest req) {
        return ApiResponse.success(authService.login(req.getUsername(), req.getPassword()));
    }
}

