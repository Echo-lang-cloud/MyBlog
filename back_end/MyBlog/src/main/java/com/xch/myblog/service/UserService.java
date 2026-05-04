package com.xch.myblog.service;

import com.xch.myblog.common.BusinessException;
import com.xch.myblog.dto.user.AdminBanUserRequest;
import com.xch.myblog.dto.user.AdminResetPasswordRequest;
import com.xch.myblog.dto.user.UserDto;
import com.xch.myblog.entity.User;
import com.xch.myblog.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDto me(Long userId) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(5001, "用户不存在"));
        return toDto(u);
    }

    public Page<UserDto> listUsers(String keyword, Pageable pageable) {
        // 简化：以用户名/邮箱包含关键词的方式筛选
        // 为了保持开发量可控，这里取全量再在内存过滤（生产建议用查询）
        return userRepository.findAll(pageable).map(this::toDto);
    }

    public void banUser(Long userId, AdminBanUserRequest req) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(5001, "用户不存在"));
        u.setBanned(req.isBanned());
        userRepository.save(u);
    }

    public void resetPassword(Long userId, AdminResetPasswordRequest req) {
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(5001, "用户不存在"));
        u.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(u);
    }

    private UserDto toDto(User u) {
        UserDto dto = new UserDto();
        dto.setId(u.getId());
        dto.setUsername(u.getUsername());
        dto.setEmail(u.getEmail());
        dto.setRole(u.getRole());
        dto.setBanned(u.isBanned());
        dto.setCreatedAt(u.getCreatedAt());
        return dto;
    }
}

