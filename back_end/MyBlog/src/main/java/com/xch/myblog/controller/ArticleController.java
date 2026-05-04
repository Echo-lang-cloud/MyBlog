package com.xch.myblog.controller;

import com.xch.myblog.common.ApiResponse;
import com.xch.myblog.common.PageResult;
import com.xch.myblog.dto.article.ArticleCreateRequest;
import com.xch.myblog.dto.article.ArticleDto;
import com.xch.myblog.dto.article.ArticleUpdateRequest;
import com.xch.myblog.dto.article.CommentCreateRequest;
import com.xch.myblog.dto.article.CommentDto;
import com.xch.myblog.security.JwtPrincipal;
import com.xch.myblog.service.ArticleService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ArticleController {
    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/articles")
    public ApiResponse<PageResult<ArticleDto>> listArticles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String subCategory,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "new") String sort
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), pageSize);
        Page<ArticleDto> p = articleService.listPublicDto(category, subCategory, keyword, sort, pageable);
        PageResult<ArticleDto> r = new PageResult<>(p.getContent(), p.getTotalElements(), page, pageSize);
        return ApiResponse.success(r);
    }

    @GetMapping("/articles/{id}")
    public ApiResponse<ArticleDto> getArticle(@PathVariable Long id) {
        return ApiResponse.success(articleService.getPublicDetail(id));
    }

    // -------------------- 文章阅读进度 --------------------
    @PostMapping("/me/articles/{id}/read")
    public ApiResponse<Object> markRead(
            @AuthenticationPrincipal JwtPrincipal principal,
            @PathVariable("id") Long id
    ) {
        articleService.markRead(principal.getUid(), id);
        return ApiResponse.success(null);
    }

    @GetMapping("/me/articles/reads")
    public ApiResponse<PageResult<Object>> listMyReads(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), pageSize);
        var p = articleService.listMyReads(principal.getUid(), pageable);
        // 为了前端渲染简单：直接把 read log + articleId 返回
        PageResult<Object> r = new PageResult<>(p.getContent().stream().map(x -> {
            java.util.HashMap<String, Object> obj = new java.util.HashMap<>();
            obj.put("id", x.getId());
            obj.put("articleId", x.getArticleId());
            obj.put("lastReadAt", x.getLastReadAt());
            return (Object) obj;
        }).toList(), p.getTotalElements(), page, pageSize);
        return ApiResponse.success(r);
    }

    @GetMapping("/me/articles/read-count")
    public ApiResponse<Long> countMyReads(@AuthenticationPrincipal JwtPrincipal principal) {
        return ApiResponse.success(articleService.countMyReads(principal.getUid()));
    }

    // -------------------- 评论 --------------------
    @GetMapping("/articles/{id}/comments")
    public ApiResponse<PageResult<CommentDto>> listComments(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), pageSize);
        var p = articleService.listComments(id, pageable);
        PageResult<CommentDto> r = new PageResult<>(p.getContent().stream().map(c -> {
            CommentDto dto = new CommentDto();
            dto.setId(c.getId());
            dto.setArticleId(c.getArticleId());
            dto.setUserId(c.getUserId());
            dto.setContent(c.getContent());
            dto.setCreatedAt(c.getCreatedAt());
            return dto;
        }).toList(), p.getTotalElements(), page, pageSize);
        return ApiResponse.success(r);
    }

    @PostMapping("/articles/{id}/comments")
    public ApiResponse<CommentDto> addComment(
            @AuthenticationPrincipal JwtPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody CommentCreateRequest req
    ) {
        return ApiResponse.success(articleService.addComment(principal.getUid(), id, req));
    }

}

