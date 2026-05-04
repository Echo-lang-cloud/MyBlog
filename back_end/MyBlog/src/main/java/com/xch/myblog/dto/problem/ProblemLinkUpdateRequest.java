package com.xch.myblog.dto.problem;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public class ProblemLinkUpdateRequest {
    @NotBlank
    @Size(max = 200)
    private String title;

    @NotBlank
    @Size(max = 500)
    private String externalUrl;

    @NotBlank
    @Size(max = 50)
    private String sourcePlatform;

    @NotBlank
    @Size(max = 20)
    private String difficulty;

    private List<@Size(max = 30) String> tags;

    private Long relatedArticleId;

    @Size(max = 2000)
    private String descriptionSummary;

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

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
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
}

