package com.xch.myblog.controller;

import com.xch.myblog.common.ApiResponse;
import com.xch.myblog.common.PageResult;
import com.xch.myblog.dto.template.TemplateDto;
import com.xch.myblog.service.TemplateService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TemplateController {
    private final TemplateService templateService;

    public TemplateController(TemplateService templateService) {
        this.templateService = templateService;
    }

    @GetMapping("/templates")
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

    @GetMapping("/templates/{id}")
    public ApiResponse<TemplateDto> get(@PathVariable Long id) {
        return ApiResponse.success(templateService.get(id));
    }
}

