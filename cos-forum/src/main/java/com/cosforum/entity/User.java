package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;
    private String email;
    private String phone;
    private String passwordHash;
    private String nickname;
    private String avatar;
    private String intro;
    private Integer gender;
    private LocalDate birthday;
    private String tags;
    private String homepageConfig;
    private Integer status;
    private String lastLoginIp;
    private LocalDateTime lastLoginAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}

