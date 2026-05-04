package com.xch.myblog.repository;

import com.xch.myblog.entity.ArticleComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArticleCommentRepository extends JpaRepository<ArticleComment, Long> {
    Page<ArticleComment> findByArticleIdOrderByCreatedAtDesc(Long articleId, Pageable pageable);
}

