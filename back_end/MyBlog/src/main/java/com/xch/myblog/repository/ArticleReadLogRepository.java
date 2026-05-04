package com.xch.myblog.repository;

import com.xch.myblog.entity.ArticleReadLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ArticleReadLogRepository extends JpaRepository<ArticleReadLog, Long> {
    Optional<ArticleReadLog> findByUserIdAndArticleId(Long userId, Long articleId);
    Page<ArticleReadLog> findByUserId(Long userId, Pageable pageable);
}

