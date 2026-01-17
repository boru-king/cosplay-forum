package com.cosforum.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("role_permission")
public class RolePermission implements Serializable {
    @TableId(value = "role_id", type = IdType.INPUT)
    private Long roleId;
    private Long permissionId;
    private LocalDateTime createdAt;
}

