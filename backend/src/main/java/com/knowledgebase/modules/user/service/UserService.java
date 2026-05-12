package com.knowledgebase.modules.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.knowledgebase.modules.user.dto.*;
import com.knowledgebase.modules.user.entity.User;
import com.knowledgebase.modules.user.vo.TokenResponse;
import com.knowledgebase.modules.user.vo.UserInfoVO;

public interface UserService extends IService<User> {

    TokenResponse register(RegisterRequest request);

    TokenResponse login(LoginRequest request);

    TokenResponse refreshToken(String refreshToken);

    UserInfoVO getCurrentUser(Long userId);

    UserInfoVO updateProfile(Long userId, ProfileUpdateRequest request);

    void changePassword(Long userId, PasswordChangeRequest request);
}
