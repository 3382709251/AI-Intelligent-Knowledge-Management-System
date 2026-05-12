package com.knowledgebase.modules.user.dto;

import lombok.Data;

@Data
public class ProfileUpdateRequest {
    private String nickname;
    private String avatar;
    private String learningDirection;
}
