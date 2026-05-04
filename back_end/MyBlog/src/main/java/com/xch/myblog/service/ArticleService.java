package com.xch.myblog.service;

import com.xch.myblog.common.BusinessException;
import com.xch.myblog.dto.article.*;
import com.xch.myblog.entity.*;
import com.xch.myblog.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ArticleService {
    private final ArticleRepository articleRepository;
    private final ArticleReadLogRepository articleReadLogRepository;
    private final ArticleCommentRepository articleCommentRepository;

    public ArticleService(
            ArticleRepository articleRepository,
            ArticleReadLogRepository articleReadLogRepository,
            ArticleCommentRepository articleCommentRepository
    ) {
        this.articleRepository = articleRepository;
        this.articleReadLogRepository = articleReadLogRepository;
        this.articleCommentRepository = articleCommentRepository;
    }

    public Page<Article> listPublic(String category, String subCategory, String keyword, String sort, Pageable pageable) {
        if ("hot".equalsIgnoreCase(sort)) {
            return articleRepository.searchPublishedHot(category, subCategory, keyword, pageable);
        }
        return articleRepository.searchPublished(category, subCategory, keyword, pageable);
    }

    public Page<ArticleDto> listPublicDto(String category, String subCategory, String keyword, String sort, Pageable pageable) {
        return listPublic(category, subCategory, keyword, sort, pageable).map(a -> toDto(a, false));
    }

    /**
     * 需在单事务内完成：open-in-view=false 时，若仅依赖 Repository 默认短事务，
     * 返回后再访问 @Lob content 可能触发 LazyInitializationException（客户端表现为 500）。
     */
    @Transactional
    public ArticleDto getPublicDetail(Long id) {
        Article a = articleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(2001, "文章不存在"));
        if (!a.isPublished()) throw new BusinessException(2002, "文章未发布");
        // 访问量 +1（尽量用事务外触发也行，这里保持简单）
        a.setViewCount(a.getViewCount() + 1);
        articleRepository.save(a);
        return toDto(a, true);
    }

    @Transactional(readOnly = true)
    public ArticleDto getAdminDetail(Long id) {
        Article a = articleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(2001, "文章不存在"));
        return toDto(a, true);
    }

    public ArticleDto create(Long authorId, ArticleCreateRequest req) {
        Article a = new Article();
        a.setTitle(req.getTitle().trim());
        a.setContent(req.getContent());
        a.setCategory(req.getCategory().trim());
        a.setSubCategory(req.getSubCategory() == null ? null : req.getSubCategory().trim());
        a.setAuthorId(authorId);
        a.setViewCount(0);
        a.setPublished(req.isPublished());
        Article saved = articleRepository.save(a);
        return toDto(saved, false);
    }

    public ArticleDto update(Long authorId, Long id, ArticleUpdateRequest req) {
        Article a = articleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(2001, "文章不存在"));
        // 简化：这里不强制作者只能改自己的文章（后台也允许管理员）
        a.setTitle(req.getTitle().trim());
        a.setContent(req.getContent());
        a.setCategory(req.getCategory().trim());
        a.setSubCategory(req.getSubCategory() == null ? null : req.getSubCategory().trim());
        a.setPublished(req.isPublished());
        Article saved = articleRepository.save(a);
        return toDto(saved, false);
    }

    public void delete(Long id) {
        if (!articleRepository.existsById(id)) throw new BusinessException(2001, "文章不存在");
        articleRepository.deleteById(id);
    }

    public Page<Article> listAdmin(String keyword, Boolean published, Pageable pageable) {
        return articleRepository.searchAdmin(keyword, published, pageable);
    }

    public Page<ArticleDto> listAdminDto(String keyword, Boolean published, Pageable pageable) {
        return listAdmin(keyword, published, pageable).map(a -> toDto(a, false));
    }

    public void markRead(Long userId, Long articleId) {
        Article a = articleRepository.findById(articleId)
                .orElseThrow(() -> new BusinessException(2001, "文章不存在"));
        if (!a.isPublished()) throw new BusinessException(2002, "文章未发布");

        ArticleReadLog log = articleReadLogRepository.findByUserIdAndArticleId(userId, articleId)
                .orElseGet(() -> {
                    ArticleReadLog l = new ArticleReadLog();
                    l.setUserId(userId);
                    l.setArticleId(articleId);
                    return l;
                });
        log.setLastReadAt(LocalDateTime.now());
        articleReadLogRepository.save(log);
    }

    public Page<ArticleReadLog> listMyReads(Long userId, Pageable pageable) {
        return articleReadLogRepository.findByUserId(userId, pageable);
    }

    public long countMyReads(Long userId) {
        return articleReadLogRepository.findAll().stream().filter(x -> x.getUserId().equals(userId)).count();
    }

    public Page<ArticleComment> listComments(Long articleId, Pageable pageable) {
        return articleCommentRepository.findByArticleIdOrderByCreatedAtDesc(articleId, pageable);
    }

    public CommentDto addComment(Long userId, Long articleId, CommentCreateRequest req) {
        Article a = articleRepository.findById(articleId)
                .orElseThrow(() -> new BusinessException(2001, "文章不存在"));
        if (!a.isPublished()) throw new BusinessException(2002, "文章未发布");

        ArticleComment c = new ArticleComment();
        c.setArticleId(articleId);
        c.setUserId(userId);
        c.setContent(req.getContent());
        c = articleCommentRepository.save(c);
        return toCommentDto(c);
    }

    private ArticleDto toDto(Article a, boolean includeContent) {
        ArticleDto dto = new ArticleDto();
        dto.setId(a.getId());
        dto.setTitle(a.getTitle());
        dto.setCategory(a.getCategory());
        dto.setSubCategory(a.getSubCategory());
        dto.setAuthorId(a.getAuthorId());
        dto.setViewCount(a.getViewCount());
        dto.setPublished(a.isPublished());
        dto.setCreatedAt(a.getCreatedAt());
        dto.setUpdatedAt(a.getUpdatedAt());
        dto.setContent(includeContent ? a.getContent() : null);
        return dto;
    }

    private CommentDto toCommentDto(ArticleComment c) {
        CommentDto dto = new CommentDto();
        dto.setId(c.getId());
        dto.setArticleId(c.getArticleId());
        dto.setUserId(c.getUserId());
        dto.setContent(c.getContent());
        dto.setCreatedAt(c.getCreatedAt());
        return dto;
    }
}

