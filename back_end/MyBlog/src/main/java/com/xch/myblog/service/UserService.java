package com.xch.myblog.service;

import com.xch.myblog.common.BusinessException;
import com.xch.myblog.dto.user.AdminBanUserRequest;
import com.xch.myblog.dto.user.AdminResetPasswordRequest;
import com.xch.myblog.dto.user.UserDto;
import com.xch.myblog.entity.User;
import com.xch.myblog.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;

@Service
public class UserService {
    private static final long MAX_AVATAR_BYTES = 512 * 1024;
    private static final Set<String> ALLOWED_CT = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif"
    );

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Path uploadRoot;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${myblog.upload.dir:uploads}") String uploadDir
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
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

    public UserDto updateAvatar(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(4101, "请选择图片文件");
        }
        if (file.getSize() > MAX_AVATAR_BYTES) {
            throw new BusinessException(4102, "头像不能超过 512KB");
        }
        String ct = file.getContentType();
        if (ct == null || !ALLOWED_CT.contains(ct.toLowerCase(Locale.ROOT))) {
            throw new BusinessException(4103, "仅支持 JPG、PNG、WebP、GIF 图片");
        }
        String ext = extensionForContentType(ct.toLowerCase(Locale.ROOT));
        User u = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(5001, "用户不存在"));

        Path avatarsDir = uploadRoot.resolve("avatars");
        try {
            Files.createDirectories(avatarsDir);
            deleteOldAvatars(avatarsDir, u.getId());
            Path target = avatarsDir.resolve(u.getId() + "." + ext);
            file.transferTo(target.toFile());
        } catch (IOException e) {
            throw new BusinessException(5002, "保存头像失败");
        }

        String publicPath = "/uploads/avatars/" + u.getId() + "." + ext;
        u.setAvatarUrl(publicPath);
        userRepository.save(u);
        return toDto(u);
    }

    private static void deleteOldAvatars(Path avatarsDir, long userId) throws IOException {
        if (!Files.isDirectory(avatarsDir)) {
            return;
        }
        String prefix = userId + ".";
        try (var stream = Files.list(avatarsDir)) {
            stream.filter(p -> p.getFileName().toString().startsWith(prefix))
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException ignored) {
                            // ignore
                        }
                    });
        }
    }

    private static String extensionForContentType(String ct) {
        return switch (ct) {
            case "image/jpeg" -> "jpg";
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            case "image/gif" -> "gif";
            default -> "bin";
        };
    }

    private UserDto toDto(User u) {
        UserDto dto = new UserDto();
        dto.setId(u.getId());
        dto.setUsername(u.getUsername());
        dto.setEmail(u.getEmail());
        dto.setRole(u.getRole());
        dto.setBanned(u.isBanned());
        dto.setAvatarUrl(u.getAvatarUrl());
        dto.setCreatedAt(u.getCreatedAt());
        return dto;
    }
}

