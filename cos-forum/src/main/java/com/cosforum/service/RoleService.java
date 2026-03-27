package com.cosforum.service;

import com.cosforum.entity.Role;

import java.util.List;

public interface RoleService {
    List<Role> getUserRoles(Long userId);

    void assignRoleToUser(Long userId, Long roleId);

    void removeRoleFromUser(Long userId, Long roleId);

    List<String> getUserRoleCodes(Long userId);
}