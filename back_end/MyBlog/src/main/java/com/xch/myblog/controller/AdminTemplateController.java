package com.xch.myblog.controller;

import com.xch.myblog.common.ApiResponse;
import com.xch.myblog.common.PageResult;
import com.xch.myblog.dto.template.TemplateCreateRequest;
import com.xch.myblog.dto.template.TemplateDto;
import com.xch.myblog.dto.template.TemplateUpdateRequest;
import com.xch.myblog.security.JwtPrincipal;
import com.xch.myblog.service.TemplateService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/admin/templates")
public class AdminTemplateController {
    private final TemplateService templateService;

    public AdminTemplateController(TemplateService templateService) {
        this.templateService = templateService;
    }

    @GetMapping
    public ApiResponse<PageResult<TemplateDto>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), pageSize);
        Page<TemplateDto> p = templateService.list(category, keyword, pageable);
        return ApiResponse.success(new PageResult<>(p.getContent(), p.getTotalElements(), page, pageSize));
    }

    @PostMapping
    public ApiResponse<TemplateDto> create(
            @AuthenticationPrincipal JwtPrincipal principal,
            @Valid @RequestBody TemplateCreateRequest req
    ) {
        return ApiResponse.success(templateService.create(req));
    }

    @PutMapping("/{id}")
    public ApiResponse<TemplateDto> update(
            @AuthenticationPrincipal JwtPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody TemplateUpdateRequest req
    ) {
        return ApiResponse.success(templateService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> delete(@PathVariable Long id) {
        templateService.delete(id);
        return ApiResponse.success(null);
    }
}

