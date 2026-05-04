package com.xch.myblog.controller;

import com.xch.myblog.common.ApiResponse;
import com.xch.myblog.common.PageResult;
import com.xch.myblog.dto.article.ArticleCreateRequest;
import com.xch.myblog.dto.article.ArticleDto;
import com.xch.myblog.dto.article.ArticleUpdateRequest;
import com.xch.myblog.security.JwtPrincipal;
import com.xch.myblog.service.ArticleService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/admin/articles")
public class AdminArticleController {
    private final ArticleService articleService;

    public AdminArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    public ApiResponse<PageResult<ArticleDto>> listAdmin(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean published
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), pageSize);
        Page<ArticleDto> p = articleService.listAdminDto(keyword, published, pageable);
        return ApiResponse.success(new PageResult<>(p.getContent(), p.getTotalElements(), page, pageSize));
    }

    @GetMapping("/{id}")
    public ApiResponse<ArticleDto> getOne(@PathVariable Long id) {
        return ApiResponse.success(articleService.getAdminDetail(id));
    }

    @PostMapping
    public ApiResponse<ArticleDto> create(
            @AuthenticationPrincipal JwtPrincipal principal,
            @Valid @RequestBody ArticleCreateRequest req
    ) {
        return ApiResponse.success(articleService.create(principal.getUid(), req));
    }

    @PutMapping("/{id}")
    public ApiResponse<ArticleDto> update(
            @AuthenticationPrincipal JwtPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody ArticleUpdateRequest req
    ) {
        return ApiResponse.success(articleService.update(principal.getUid(), id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Object> delete(@PathVariable Long id) {
        articleService.delete(id);
        return ApiResponse.success(null);
    }
}

