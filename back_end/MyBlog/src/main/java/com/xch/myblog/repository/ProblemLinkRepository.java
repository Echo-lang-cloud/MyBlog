package com.xch.myblog.repository;

import com.xch.myblog.entity.ProblemLink;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProblemLinkRepository extends JpaRepository<ProblemLink, Long> {

    @Query("""
            SELECT p FROM ProblemLink p
            WHERE (:platform IS NULL OR p.sourcePlatform = :platform)
              AND (:difficulty IS NULL OR p.difficulty = :difficulty)
              AND (
                :keyword IS NULL OR
                LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
            ORDER BY p.createdAt DESC
            """)
    Page<ProblemLink> search(
            @Param("platform") String platform,
            @Param("difficulty") String difficulty,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}

