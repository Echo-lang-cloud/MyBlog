package com.xch.myblog.service;

import com.xch.myblog.common.BusinessException;
import com.xch.myblog.dto.template.TemplateCreateRequest;
import com.xch.myblog.dto.template.TemplateDto;
import com.xch.myblog.dto.template.TemplateUpdateRequest;
import com.xch.myblog.entity.Template;
import com.xch.myblog.repository.TemplateRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class TemplateService {
    private final TemplateRepository templateRepository;

    public TemplateService(TemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    public Page<TemplateDto> list(String category, String keyword, Pageable pageable) {
        return templateRepository.search(category, keyword, pageable).map(this::toDto);
    }

    public TemplateDto get(Long id) {
        Template t = templateRepository.findById(id)
                .orElseThrow(() -> new BusinessException(4001, "模板不存在"));
        return toDto(t);
    }

    public TemplateDto create(TemplateCreateRequest req) {
        Template t = new Template();
        t.setName(req.getName().trim());
        t.setCategory(req.getCategory().trim());
        t.setLanguage(req.getLanguage().trim().toLowerCase());
        t.setCodeContent(req.getCodeContent());
        t.setDescription(req.getDescription());
        return toDto(templateRepository.save(t));
    }

    public TemplateDto update(Long id, TemplateUpdateRequest req) {
        Template t = templateRepository.findById(id)
                .orElseThrow(() -> new BusinessException(4001, "模板不存在"));
        t.setName(req.getName().trim());
        t.setCategory(req.getCategory().trim());
        t.setLanguage(req.getLanguage().trim().toLowerCase());
        t.setCodeContent(req.getCodeContent());
        t.setDescription(req.getDescription());
        return toDto(templateRepository.save(t));
    }

    public void delete(Long id) {
        if (!templateRepository.existsById(id)) throw new BusinessException(4001, "模板不存在");
        templateRepository.deleteById(id);
    }

    private TemplateDto toDto(Template t) {
        TemplateDto dto = new TemplateDto();
        dto.setId(t.getId());
        dto.setName(t.getName());
        dto.setCategory(t.getCategory());
        dto.setLanguage(t.getLanguage());
        dto.setDescription(t.getDescription());
        dto.setCodeContent(t.getCodeContent());
        dto.setCreatedAt(t.getCreatedAt());
        return dto;
    }
}

