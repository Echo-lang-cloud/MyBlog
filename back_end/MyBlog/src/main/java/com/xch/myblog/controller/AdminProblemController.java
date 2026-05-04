package com.xch.myblog.controller;

import com.xch.myblog.common.ApiResponse;
import com.xch.myblog.common.PageResult;
import com.xch.myblog.dto.problem.*;
import com.xch.myblog.security.JwtPrincipal;
import com.xch.myblog.service.ProblemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/admin/problems")
public class AdminProblemController {
    private final ProblemService problemService;

    public AdminProblemController(ProblemService problemService) {
        this.problemService = problemService;
    }

    @GetMapping
    public ApiResponse<PageResult<ProblemLinkDto>> listAdmin(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String tag
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), pageSize);
        Page<ProblemLinkDto> p = problemService.list(platform, difficulty, keyword, tag, pageable);
        PageResult<ProblemLinkDto> r = new PageResult<>(p.getContent(), p.getTotalElements(), page, pageSize);
        return ApiResponse.success(r);
    }

    @PostMapping
    public ApiResponse<ProblemLinkDto> create(
            @AuthenticationPrincipal JwtPrincipal principal,
            @Valid @RequestBody ProblemLinkCreateRequest req
    ) {
        // principal 目前未用于权限细分；保留接口扩展点
        return ApiResponse.success(problemService.create(req));
    }

    @PutMapping("/{id}")
    public ApiResponse<ProblemLinkDto> update(
            @AuthenticationPrincipal JwtPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody ProblemLinkUpdateRequest req
    ) {
        return ApiResponse.success(problemService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> delete(@PathVariable Long id) {
        problemService.delete(id);
        return ApiResponse.success(null);
    }
}

