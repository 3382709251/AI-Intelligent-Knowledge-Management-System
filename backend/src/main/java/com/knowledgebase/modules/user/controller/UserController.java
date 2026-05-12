package com.knowledgebase.modules.user.controller;

import com.knowledgebase.common.response.Result;
import com.knowledgebase.common.util.SecurityUtils;
import com.knowledgebase.modules.user.dto.PasswordChangeRequest;
import com.knowledgebase.modules.user.dto.ProfileUpdateRequest;
import com.knowledgebase.modules.user.service.UserService;
import com.knowledgebase.modules.user.vo.UserInfoVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public Result<UserInfoVO> getCurrentUser() {
        return Result.success(userService.getCurrentUser(SecurityUtils.getCurrentUserId()));
    }

    @PutMapping("/me")
    public Result<UserInfoVO> updateProfile(@RequestBody ProfileUpdateRequest request) {
        return Result.success(userService.updateProfile(SecurityUtils.getCurrentUserId(), request));
    }

    @PutMapping("/me/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        userService.changePassword(SecurityUtils.getCurrentUserId(), request);
        return Result.success();
    }
}
