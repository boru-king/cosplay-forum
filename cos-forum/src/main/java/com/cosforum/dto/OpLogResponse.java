package com.cosforum.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpLogResponse {
    private Long id;
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private String action;
    private String ip;
    private String ua;
    private Map<String, Object> detail;
    private LocalDateTime createdAt;
    private Long targetUserId;
    private String targetUserName;
    private String targetUserNickname;
    private Long targetPostId;
    private String targetPostTitle;
    private Long targetAppealId;
}
