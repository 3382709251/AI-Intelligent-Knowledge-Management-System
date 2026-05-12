package com.knowledgebase.modules.user.controller;

import com.knowledgebase.common.response.Result;
import com.knowledgebase.modules.user.dto.LoginRequest;
import com.knowledgebase.modules.user.dto.RegisterRequest;
import com.knowledgebase.modules.user.service.UserService;
import com.knowledgebase.modules.user.vo.TokenResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public Result<TokenResponse> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(userService.register(request));
    }

    @PostMapping("/login")
    public Result<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(userService.login(request));
    }

    @PostMapping("/refresh")
    public Result<TokenResponse> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        return Result.success(userService.refreshToken(refreshToken));
    }
}
