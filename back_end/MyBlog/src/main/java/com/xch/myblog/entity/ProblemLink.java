package com.xch.myblog.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "problem_links")
public class ProblemLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "external_url", nullable = false, length = 500)
    private String externalUrl;

    @Column(name = "source_platform", nullable = false, length = 50)
    private String sourcePlatform;

    @Column(nullable = false, length = 20)
    private String difficulty; // EASY/MEDIUM/HARD

    // JSON array string (MySQL JSON / TEXT 兼容)
    @Column(columnDefinition = "text")
    private String tags;

    @Column(name = "related_article_id")
    private Long relatedArticleId;

    @Column(name = "description_summary", columnDefinition = "TEXT")
    private String descriptionSummary;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (difficulty == null) difficulty = "EASY";
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (tags == null) tags = "[]";
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getExternalUrl() {
        return externalUrl;
    }

    public void setExternalUrl(String externalUrl) {
        this.externalUrl = externalUrl;
    }

    public String getSourcePlatform() {
        return sourcePlatform;
    }

    public void setSourcePlatform(String sourcePlatform) {
        this.sourcePlatform = sourcePlatform;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Long getRelatedArticleId() {
        return relatedArticleId;
    }

    public void setRelatedArticleId(Long relatedArticleId) {
        this.relatedArticleId = relatedArticleId;
    }

    public String getDescriptionSummary() {
        return descriptionSummary;
    }

    public void setDescriptionSummary(String descriptionSummary) {
        this.descriptionSummary = descriptionSummary;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

