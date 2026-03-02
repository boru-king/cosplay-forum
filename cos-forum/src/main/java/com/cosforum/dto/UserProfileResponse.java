package com.cosforum.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private Long id;
    private String username;
    private String email;
    private String nickname;
    private String avatar;
    private String intro;
    private Integer gender;
    private LocalDate birthday;
    private Integer status;
    private Boolean muted;
    private Integer warnCount; // 当前警告次数
    private String tags; // JSON格式的兴趣标签
    private String homepageConfig; // JSON格式的个人主页配置
    private List<String> roles; // 用户角色列表
}
