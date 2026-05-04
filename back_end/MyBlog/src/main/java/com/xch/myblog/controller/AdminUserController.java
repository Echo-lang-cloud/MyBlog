package com.xch.myblog.controller;

import com.xch.myblog.common.ApiResponse;
import com.xch.myblog.common.PageResult;
import com.xch.myblog.dto.user.AdminBanUserRequest;
import com.xch.myblog.dto.user.AdminResetPasswordRequest;
import com.xch.myblog.dto.user.UserDto;
import com.xch.myblog.security.JwtPrincipal;
import com.xch.myblog.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {
    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<PageResult<UserDto>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), pageSize);
        // UserService 内部目前不做关键词过滤（开发简化）
        Page<UserDto> p = userService.listUsers(keyword, pageable);
        return ApiResponse.success(new PageResult<>(p.getContent(), p.getTotalElements(), page, pageSize));
    }

    @PostMapping("/{id}/ban")
    public ApiResponse<Object> ban(
            @AuthenticationPrincipal JwtPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody AdminBanUserRequest req
    ) {
        userService.banUser(id, req);
        return ApiResponse.success(null);
    }

    @PostMapping("/{id}/reset-password")
    public ApiResponse<Object> resetPassword(
            @AuthenticationPrincipal JwtPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody AdminResetPasswordRequest req
    ) {
        userService.resetPassword(id, req);
        return ApiResponse.success(null);
    }
}

