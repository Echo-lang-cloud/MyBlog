package com.xch.myblog.service;

import com.xch.myblog.common.BusinessException;
import com.xch.myblog.dto.auth.AuthRegisterRequest;
import com.xch.myblog.dto.auth.AuthResponse;
import com.xch.myblog.entity.User;
import com.xch.myblog.repository.UserRepository;
import com.xch.myblog.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(AuthRegisterRequest req) {
        Optional<User> u1 = userRepository.findByUsername(req.getUsername());
        if (u1.isPresent()) throw new BusinessException(1001, "用户名已存在");

        Optional<User> u2 = userRepository.findByEmail(req.getEmail());
        if (u2.isPresent()) throw new BusinessException(1002, "邮箱已存在");

        User u = new User();
        u.setUsername(req.getUsername().trim());
        u.setEmail(req.getEmail().trim());
        u.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        u.setRole("USER");
        u.setBanned(false);
        userRepository.save(u);

        AuthResponse r = new AuthResponse();
        r.setUid(u.getId());
        r.setUsername(u.getUsername());
        r.setRole(u.getRole());
        r.setToken(jwtService.generateToken(u.getId(), u.getUsername(), u.getRole()));
        return r;
    }

    public AuthResponse login(String username, String password) {
        User u = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(1003, "用户名或密码错误"));

        if (u.isBanned()) throw new BusinessException(1004, "该账号已被封禁");

        if (!passwordEncoder.matches(password, u.getPasswordHash())) {
            throw new BusinessException(1003, "用户名或密码错误");
        }

        AuthResponse r = new AuthResponse();
        r.setUid(u.getId());
        r.setUsername(u.getUsername());
        r.setRole(u.getRole());
        r.setToken(jwtService.generateToken(u.getId(), u.getUsername(), u.getRole()));
        return r;
    }
}

