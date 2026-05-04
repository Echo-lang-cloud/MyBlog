package com.xch.myblog.controller;

import com.xch.myblog.common.ApiResponse;
import com.xch.myblog.common.PageResult;
import com.xch.myblog.dto.problem.ProblemLinkDto;
import com.xch.myblog.dto.problem.ProblemStatusUpdateRequest;
import com.xch.myblog.dto.problem.UserProblemLogDto;
import com.xch.myblog.security.JwtPrincipal;
import com.xch.myblog.service.ProblemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ProblemController {
    private final ProblemService problemService;

    public ProblemController(ProblemService problemService) {
        this.problemService = problemService;
    }

    @GetMapping("/problems")
    public ApiResponse<PageResult<ProblemLinkDto>> listProblems(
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

    @GetMapping("/problems/{id}")
    public ApiResponse<ProblemLinkDto> getProblem(@PathVariable Long id) {
        return ApiResponse.success(problemService.get(id));
    }

    @PostMapping("/me/problem-logs/{id}")
    public ApiResponse<Object> updateStatus(
            @AuthenticationPrincipal JwtPrincipal principal,
            @PathVariable("id") Long problemLinkId,
            @Valid @RequestBody ProblemStatusUpdateRequest req
    ) {
        problemService.updateStatus(principal.getUid(), problemLinkId, req);
        return ApiResponse.success(null);
    }

    @GetMapping("/me/problem-logs")
    public ApiResponse<PageResult<UserProblemLogDto>> listMyLogs(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), pageSize);
        Page<UserProblemLogDto> p = problemService.listMyLogs(principal.getUid(), status, pageable);
        PageResult<UserProblemLogDto> r = new PageResult<>(p.getContent(), p.getTotalElements(), page, pageSize);
        return ApiResponse.success(r);
    }
}

