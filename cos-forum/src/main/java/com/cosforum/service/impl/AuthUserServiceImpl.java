package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.dto.*;
import com.cosforum.entity.Post;
import com.cosforum.entity.FavoriteItem;
import com.cosforum.entity.User;
import com.cosforum.entity.Role;
import com.cosforum.mapper.PostMapper;
import com.cosforum.mapper.FavoriteItemMapper;
import com.cosforum.mapper.UserMapper;
import com.cosforum.mapper.RoleMapper;
import com.cosforum.security.JwtUtil;
import com.cosforum.service.AuthUserService;
import com.cosforum.service.FavoriteFolderService;
import com.cosforum.service.RoleService;
import com.cosforum.util.SensitiveWordFilter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class AuthUserServiceImpl extends ServiceImpl<UserMapper, User> implements AuthUserService {

    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RoleService roleService;
    private final PostMapper postMapper;
    private final FavoriteItemMapper favoriteItemMapper;
    private final FavoriteFolderService favoriteFolderService;
    private final SensitiveWordFilter sensitiveWordFilter;
    private final com.cosforum.mapper.PunishMapper punishMapper;
    private final RoleMapper roleMapper;

    public AuthUserServiceImpl(
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            RoleService roleService,
            PostMapper postMapper,
            FavoriteItemMapper favoriteItemMapper,
            FavoriteFolderService favoriteFolderService,
            SensitiveWordFilter sensitiveWordFilter,
            com.cosforum.mapper.PunishMapper punishMapper,
            RoleMapper roleMapper) {
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.roleService = roleService;
        this.postMapper = postMapper;
        this.favoriteItemMapper = favoriteItemMapper;
        this.favoriteFolderService = favoriteFolderService;
        this.sensitiveWordFilter = sensitiveWordFilter;
        this.punishMapper = punishMapper;
        this.roleMapper = roleMapper;
    }

    @Override
    public Long register(RegisterRequest request) {
        // check existing
        long exists = this.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername())
                .or()
                .eq(User::getEmail, request.getEmail()));
        if (exists > 0) {
            throw new BusinessException(ErrorCode.ACCOUNT_EXISTS);
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        
        // 处理昵称：如果未填写，则截取用户名作为昵称，确保不超过6个字符
        String nickname = request.getNickname();
        if (!StringUtils.hasText(nickname)) {
            nickname = request.getUsername();
            if (nickname.length() > 6) {
                nickname = nickname.substring(0, 6);
            }
        }
        user.setNickname(nickname);
        
        user.setStatus(0);
        this.save(user);
        
        // 为新用户分配默认角色 (USER)
        try {
            Role userRole = roleMapper.selectOne(
                    new LambdaQueryWrapper<Role>().eq(Role::getCode, "USER"));
            if (userRole != null) {
                roleService.assignRoleToUser(user.getId(), userRole.getId());
            }
        } catch (Exception e) {
            System.err.println("分配默认角色失败: " + e.getMessage());
        }
        
        // 为新用户创建默认收藏夹
        try {
            favoriteFolderService.getDefaultFolder(user.getId());
        } catch (Exception e) {
            System.err.println("创建默认收藏夹失败: " + e.getMessage());
        }
        
        return user.getId();
    }

    @Override
    public String login(LoginRequest request, String ip, String ua) {
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getAccount())
                .or()
                .eq(User::getEmail, request.getAccount()));
        if (user == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        if (!Objects.equals(user.getStatus(), 0)) {
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.PASSWORD_INCORRECT);
        }
        user.setLastLoginAt(java.time.LocalDateTime.now());
        user.setLastLoginIp(ip);
        this.updateById(user);
        return jwtUtil.generateToken(user.getUsername(), Map.of("uid", user.getId()));
    }

    /**
     * 从intro中提取homepageConfig
     */
    private String extractHomepageConfig(String intro) {
        if (intro == null || !intro.contains("<!--HOMEPAGE_CONFIG:")) {
            return null;
        }
        int start = intro.indexOf("<!--HOMEPAGE_CONFIG:") + "<!--HOMEPAGE_CONFIG:".length();
        int end = intro.indexOf("-->", start);
        if (end > start) {
            return intro.substring(start, end);
        }
        return null;
    }

    /**
     * 从intro中移除homepageConfig标记，返回纯文本
     */
    private String cleanIntro(String intro) {
        if (intro == null) {
            return null;
        }
        if (intro.contains("<!--HOMEPAGE_CONFIG:")) {
            return intro.substring(0, intro.indexOf("<!--HOMEPAGE_CONFIG:"));
        }
        return intro;
    }

    @Override
    public UserProfileResponse getProfile(String username) {
        User user = this.getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }

        String homepageConfig = user.getHomepageConfig();
        if (!StringUtils.hasText(homepageConfig)) {
            homepageConfig = extractHomepageConfig(user.getIntro());
        }
        String cleanIntro = cleanIntro(user.getIntro());

        // 加载用户角色
        List<String> roles = roleService.getUserRoleCodes(user.getId());

        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .intro(cleanIntro)
                .gender(user.getGender())
                .birthday(user.getBirthday())
                .status(user.getStatus())
                .muted(isUserMuted(user.getId()))
                .warnCount(getWarnCount(user.getId()))
                .tags(user.getTags())
                .homepageConfig(homepageConfig)
                .roles(roles)
                .build();
    }

    @Override
    public UserProfileResponse getProfileByAccount(String account) {
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, account)
                .or()
                .eq(User::getEmail, account));
        if (user == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        
        String homepageConfig = user.getHomepageConfig();
        if (!StringUtils.hasText(homepageConfig)) {
            homepageConfig = extractHomepageConfig(user.getIntro());
        }
        String cleanIntro = cleanIntro(user.getIntro());
        
        // 加载用户角色
        List<String> roles = roleService.getUserRoleCodes(user.getId());
        
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .intro(cleanIntro)
                .gender(user.getGender())
                .birthday(user.getBirthday())
                .status(user.getStatus())
                .muted(isUserMuted(user.getId()))
                .warnCount(getWarnCount(user.getId()))
                .tags(user.getTags())
                .homepageConfig(homepageConfig)
                .roles(roles)
                .build();
    }

    private boolean isUserMuted(Long userId) {
        java.util.List<com.cosforum.entity.Punish> activeMutes = punishMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.cosforum.entity.Punish>()
                        .eq(com.cosforum.entity.Punish::getUserId, userId)
                        .eq(com.cosforum.entity.Punish::getType, "mute")
                        .and(w -> w.isNull(com.cosforum.entity.Punish::getEndAt)
                                .or().gt(com.cosforum.entity.Punish::getEndAt, java.time.LocalDateTime.now())));
        return !activeMutes.isEmpty();
    }

    private Integer getWarnCount(Long userId) {
        Long count = punishMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.cosforum.entity.Punish>()
                        .eq(com.cosforum.entity.Punish::getUserId, userId)
                        .eq(com.cosforum.entity.Punish::getType, "warn")
                        .and(w -> w.isNull(com.cosforum.entity.Punish::getEndAt)
                                .or().gt(com.cosforum.entity.Punish::getEndAt, java.time.LocalDateTime.now())));
        return count != null ? count.intValue() : 0;
    }

    @Override
    public UserProfileResponse updateProfile(String username, UpdateProfileRequest request) {
        User user = this.getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }

        java.util.List<String> sensitiveWords = new java.util.ArrayList<>();
        if (org.springframework.util.StringUtils.hasText(request.getNickname())) {
            sensitiveWords.addAll(sensitiveWordFilter.findSensitiveWords(request.getNickname()));
        }
        if (request.getIntro() != null && org.springframework.util.StringUtils.hasText(request.getIntro())) {
            sensitiveWords.addAll(sensitiveWordFilter.findSensitiveWords(request.getIntro()));
        }
        if (org.springframework.util.StringUtils.hasText(request.getTags())) {
            sensitiveWords.addAll(sensitiveWordFilter.findSensitiveWords(request.getTags()));
        }
        if (!sensitiveWords.isEmpty()) {
            java.util.List<String> uniqueWords = sensitiveWords.stream().distinct().collect(java.util.stream.Collectors.toList());
            uniqueWords.forEach(sensitiveWordFilter::recordHit);
            throw new BusinessException(ErrorCode.VALIDATION_FAILED.getCode(), "资料修改失败，包含违禁词：" + String.join(", ", uniqueWords));
        }
        
        if (StringUtils.hasText(request.getNickname())) {
            user.setNickname(request.getNickname());
        }
        if (StringUtils.hasText(request.getEmail())) {
            // 检查邮箱是否已被其他用户使用
            long exists = this.count(new LambdaQueryWrapper<User>()
                    .eq(User::getEmail, request.getEmail())
                    .ne(User::getId, user.getId()));
            if (exists > 0) {
                throw new BusinessException(ErrorCode.ACCOUNT_EXISTS);
            }
            user.setEmail(request.getEmail());
        }
        if (request.getIntro() != null) {
            user.setIntro(request.getIntro());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getBirthday() != null) {
            user.setBirthday(request.getBirthday());
        }
        if (StringUtils.hasText(request.getAvatar())) {
            user.setAvatar(request.getAvatar());
        }
        if (StringUtils.hasText(request.getTags())) {
            user.setTags(request.getTags());
        }
        
        if (StringUtils.hasText(request.getHomepageConfig())) {
            user.setHomepageConfig(request.getHomepageConfig());
        }
        
        this.updateById(user);
        return getProfile(username);
    }

    @Override
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = this.getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.PASSWORD_INCORRECT);
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST.getCode(), "New password cannot be the same as old password");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        this.updateById(user);
    }

    @Override
    public void resetPassword(String email, String newPassword) {
        User user = this.getOne(new LambdaQueryWrapper<User>().eq(User::getEmail, email));
        if (user == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        this.updateById(user);
    }

    @Override
    public UserHomePageResponse getUserHomePage(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        
        // 统计作品数（已发布的正常作品）
        long postCount = postMapper.selectCount(
                new LambdaQueryWrapper<Post>()
                        .eq(Post::getAuthorId, userId)
                        .eq(Post::getStatus, 0)
                        .eq(Post::getAuditStatus, 1));

        // 统计获得的点赞数（用户所有作品的likeCount之和）
        List<Post> userPosts = postMapper.selectList(
                new LambdaQueryWrapper<Post>()
                        .eq(Post::getAuthorId, userId)
                        .eq(Post::getStatus, 0)
                        .eq(Post::getAuditStatus, 1));
        long likeCount = userPosts.stream()
                .mapToLong(Post::getLikeCount)
                .sum();

        // 统计收藏数（用户收藏的作品数）
        long favoriteCount = favoriteItemMapper.selectCount(
                new LambdaQueryWrapper<FavoriteItem>()
                        .eq(FavoriteItem::getUserId, userId));

        // 粉丝数（暂时设为0，因为数据库中没有关注表）
        long followerCount = 0L;
        
        // 提取个人主页配置
        String homepageConfig = user.getHomepageConfig();
        if (!StringUtils.hasText(homepageConfig)) {
            homepageConfig = extractHomepageConfig(user.getIntro());
        }
        String cleanIntro = cleanIntro(user.getIntro());
        
        return UserHomePageResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .intro(cleanIntro)
                .gender(user.getGender())
                .birthday(user.getBirthday())
                .email(user.getEmail()) // 添加邮箱字段
                .tags(user.getTags())
                .createdAt(user.getCreatedAt())
                .postCount(postCount)
                .likeCount(likeCount)
                .favoriteCount(favoriteCount)
                .followerCount(followerCount)
                .homepageConfig(homepageConfig)
                .build();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = this.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .or()
                .eq(User::getEmail, username));
        if (user == null) {
            throw new UsernameNotFoundException("user not found");
        }

        // 加载用户角色
        List<String> roleCodes = roleService.getUserRoleCodes(user.getId());

        List<SimpleGrantedAuthority> authorities = roleCodes.stream()
                .map(code -> new SimpleGrantedAuthority("ROLE_" + code))
                .collect(Collectors.toList());

        // 如果没有角色，默认给USER角色
        if (authorities.isEmpty()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        }

        // 核心修复：根据用户 status 字段设置账号状态
        // 假设 status 为 0 表示正常，其他值表示封禁或禁用
        boolean enabled = (user.getStatus() == 0);

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPasswordHash(),
                enabled,      // 账号是否可用
                true,         // 账号是否未过期
                true,         // 凭证是否未过期
                true,         // 账号是否未锁定
                authorities
        );
    }
}