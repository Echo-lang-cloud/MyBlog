package com.xch.myblog.repository;

import com.xch.myblog.entity.UserProblemLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserProblemLogRepository extends JpaRepository<UserProblemLog, Long> {
    Optional<UserProblemLog> findByUserIdAndProblemLinkId(Long userId, Long problemLinkId);

    Page<UserProblemLog> findByUserId(Long userId, Pageable pageable);

    @Query("""
            SELECT l FROM UserProblemLog l
            WHERE l.userId = :userId
              AND (:status IS NULL OR l.status = :status)
            ORDER BY l.lastVisited DESC NULLS LAST
            """)
    Page<UserProblemLog> search(
            @Param("userId") Long userId,
            @Param("status") Integer status,
            Pageable pageable
    );
}

