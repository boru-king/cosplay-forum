package com.cosforum.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String nickname;
    private String avatar;
    private String intro;
    private Integer gender;
    private LocalDate birthday;
    private Integer status; // 0正常 1封禁
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private List<String> roles; // 用户角色列表
    private List<PunishResponse> activePunishes; // 当前有效的处罚记录
}
