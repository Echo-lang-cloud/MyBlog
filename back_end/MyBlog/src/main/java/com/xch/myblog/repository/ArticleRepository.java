package com.xch.myblog.repository;

import com.xch.myblog.entity.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    @Query("""
            SELECT a FROM Article a
            WHERE a.isPublished = true
              AND (:category IS NULL OR a.category = :category)
              AND (:subCategory IS NULL OR a.subCategory = :subCategory)
              AND (
                :keyword IS NULL OR
                LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
            """)
    Page<Article> searchPublished(
            @Param("category") String category,
            @Param("subCategory") String subCategory,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query("""
            SELECT a FROM Article a
            WHERE a.isPublished = true
              AND (:category IS NULL OR a.category = :category)
              AND (:subCategory IS NULL OR a.subCategory = :subCategory)
              AND (
                :keyword IS NULL OR
                LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
            ORDER BY a.viewCount DESC, a.createdAt DESC
            """)
    Page<Article> searchPublishedHot(
            @Param("category") String category,
            @Param("subCategory") String subCategory,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Query("""
            SELECT a FROM Article a
            WHERE (:keyword IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:published IS NULL OR a.isPublished = :published)
            ORDER BY a.createdAt DESC
            """)
    Page<Article> searchAdmin(
            @Param("keyword") String keyword,
            @Param("published") Boolean published,
            Pageable pageable
    );
}

