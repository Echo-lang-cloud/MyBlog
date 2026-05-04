package com.xch.myblog.repository;

import com.xch.myblog.entity.Template;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TemplateRepository extends JpaRepository<Template, Long> {

    @Query("""
            SELECT t FROM Template t
            WHERE (:category IS NULL OR t.category = :category)
              AND (
                :keyword IS NULL OR
                LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
            ORDER BY t.createdAt DESC
            """)
    Page<Template> search(
            @Param("category") String category,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}

