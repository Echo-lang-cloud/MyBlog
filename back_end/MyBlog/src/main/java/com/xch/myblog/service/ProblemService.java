package com.xch.myblog.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xch.myblog.common.BusinessException;
import com.xch.myblog.dto.problem.*;
import com.xch.myblog.entity.ProblemLink;
import com.xch.myblog.entity.UserProblemLog;
import com.xch.myblog.repository.ProblemLinkRepository;
import com.xch.myblog.repository.UserProblemLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class ProblemService {
    private final ProblemLinkRepository problemLinkRepository;
    private final UserProblemLogRepository userProblemLogRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ProblemService(ProblemLinkRepository problemLinkRepository, UserProblemLogRepository userProblemLogRepository) {
        this.problemLinkRepository = problemLinkRepository;
        this.userProblemLogRepository = userProblemLogRepository;
    }

    public Page<ProblemLinkDto> list(String platform, String difficulty, String keyword, String tag, Pageable pageable) {
        Page<ProblemLink> p = problemLinkRepository.search(platform, difficulty, keyword, pageable);
        return p.map(this::toDto);
    }

    public ProblemLinkDto get(Long id) {
        ProblemLink p = problemLinkRepository.findById(id)
                .orElseThrow(() -> new BusinessException(3001, "题目不存在"));
        return toDto(p);
    }

    public ProblemLinkDto create(ProblemLinkCreateRequest req) {
        validateExternalUrl(req.getExternalUrl());

        ProblemLink p = new ProblemLink();
        p.setTitle(req.getTitle().trim());
        p.setExternalUrl(req.getExternalUrl().trim());
        p.setSourcePlatform(req.getSourcePlatform().trim());
        p.setDifficulty(req.getDifficulty().trim().toUpperCase());
        p.setTags(toTagsJson(req.getTags()));
        p.setRelatedArticleId(req.getRelatedArticleId());
        p.setDescriptionSummary(req.getDescriptionSummary());
        ProblemLink saved = problemLinkRepository.save(p);
        return toDto(saved);
    }

    public ProblemLinkDto update(Long id, ProblemLinkUpdateRequest req) {
        ProblemLink p = problemLinkRepository.findById(id)
                .orElseThrow(() -> new BusinessException(3001, "题目不存在"));

        validateExternalUrl(req.getExternalUrl());

        p.setTitle(req.getTitle().trim());
        p.setExternalUrl(req.getExternalUrl().trim());
        p.setSourcePlatform(req.getSourcePlatform().trim());
        p.setDifficulty(req.getDifficulty().trim().toUpperCase());
        p.setTags(toTagsJson(req.getTags()));
        p.setRelatedArticleId(req.getRelatedArticleId());
        p.setDescriptionSummary(req.getDescriptionSummary());

        return toDto(problemLinkRepository.save(p));
    }

    public void delete(Long id) {
        if (!problemLinkRepository.existsById(id)) throw new BusinessException(3001, "题目不存在");
        problemLinkRepository.deleteById(id);
    }

    public void updateStatus(Long userId, Long problemLinkId, ProblemStatusUpdateRequest req) {
        if (req.getStatus() < 0 || req.getStatus() > 2) throw new BusinessException(3002, "状态参数错误");

        ProblemLink p = problemLinkRepository.findById(problemLinkId)
                .orElseThrow(() -> new BusinessException(3001, "题目不存在"));

        UserProblemLog log = userProblemLogRepository.findByUserIdAndProblemLinkId(userId, problemLinkId)
                .orElseGet(() -> {
                    UserProblemLog l = new UserProblemLog();
                    l.setUserId(userId);
                    l.setProblemLinkId(problemLinkId);
                    return l;
                });

        log.setStatus(req.getStatus());
        log.setNote(req.getNote());
        log.setLastVisited(LocalDateTime.now());
        if (req.getStatus() == 2) {
            log.setCompletedAt(LocalDateTime.now());
        }
        userProblemLogRepository.save(log);
    }

    public long countByStatus(Long userId, int status) {
        return userProblemLogRepository.findByUserId(userId, Pageable.unpaged()).stream().filter(l -> l.getStatus() == status).count();
    }

    public Page<UserProblemLogDto> listMyLogs(Long userId, Integer status, Pageable pageable) {
        Page<UserProblemLog> p = userProblemLogRepository.search(userId, status, pageable);
        return p.map(l -> {
            ProblemLink pl = problemLinkRepository.findById(l.getProblemLinkId()).orElse(null);
            UserProblemLogDto dto = new UserProblemLogDto();
            dto.setId(l.getId());
            dto.setProblemLinkId(l.getProblemLinkId());
            if (pl != null) {
                dto.setTitle(pl.getTitle());
                dto.setSourcePlatform(pl.getSourcePlatform());
                dto.setDifficulty(pl.getDifficulty());
            }
            dto.setStatus(l.getStatus());
            dto.setNote(l.getNote());
            dto.setLastVisited(l.getLastVisited());
            dto.setCompletedAt(l.getCompletedAt());
            return dto;
        });
    }

    private ProblemLinkDto toDto(ProblemLink p) {
        ProblemLinkDto dto = new ProblemLinkDto();
        dto.setId(p.getId());
        dto.setTitle(p.getTitle());
        dto.setExternalUrl(p.getExternalUrl());
        dto.setSourcePlatform(p.getSourcePlatform());
        dto.setDifficulty(p.getDifficulty());
        dto.setRelatedArticleId(p.getRelatedArticleId());
        dto.setDescriptionSummary(p.getDescriptionSummary());
        dto.setCreatedAt(p.getCreatedAt());
        dto.setTags(parseTags(p.getTags()));
        return dto;
    }

    private void validateExternalUrl(String url) {
        if (url == null) throw new BusinessException(3003, "外部链接不能为空");
        String u = url.trim();
        String lower = u.toLowerCase();
        if (lower.startsWith("javascript:")) throw new BusinessException(3004, "不允许使用 javascript: 协议");
        if (!(lower.startsWith("http://") || lower.startsWith("https://"))) {
            throw new BusinessException(3005, "外部链接必须以 http(s):// 开头");
        }
    }

    private String toTagsJson(List<String> tags) {
        if (tags == null) return "[]";
        try {
            return objectMapper.writeValueAsString(tags);
        } catch (Exception e) {
            return "[]";
        }
    }

    private List<String> parseTags(String tagsJson) {
        if (tagsJson == null || tagsJson.isBlank()) return Collections.emptyList();
        try {
            return objectMapper.readValue(tagsJson, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}

