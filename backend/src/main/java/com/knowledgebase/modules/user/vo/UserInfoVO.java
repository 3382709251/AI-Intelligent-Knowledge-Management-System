package com.knowledgebase.modules.user.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserInfoVO {
    private Long id;
    private String username;
    private String email;
    private String nickname;
    private String avatar;
    private String learningDirection;
    private LocalDateTime createTime;
}
