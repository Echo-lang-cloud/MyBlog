package com.xch.myblog.controller;

import com.xch.myblog.common.ApiResponse;
import com.xch.myblog.dto.user.UserDto;
import com.xch.myblog.security.JwtPrincipal;
import com.xch.myblog.service.UserService;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/me")
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<UserDto> uploadAvatar(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam("file") MultipartFile file
    ) {
        return ApiResponse.success(userService.updateAvatar(principal.getUid(), file));
    }
}
