package com.cosforum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cosforum.common.ErrorCode;
import com.cosforum.common.exception.BusinessException;
import com.cosforum.dto.*;
import com.cosforum.entity.Post;
import com.cosforum.entity.PostLike;
import com.cosforum.entity.FavoriteItem;
import com.cosforum.entity.User;
import com.cosforum.mapper.PostMapper;
import com.cosforum.mapper.PostLikeMapper;
import com.cosforum.mapper.FavoriteItemMapper;
import com.cosforum.mapper.UserMapper;
import com.cosforum.security.JwtUtil;
import com.cosforum.service.AuthUserService;
import com.cosforum.service.RoleService;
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
    private final PostLikeMapper postLikeMapper;
    private final FavoriteItemMapper favoriteItemMapper;

    public AuthUserServiceImpl(
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            RoleService roleService,
            PostMapper postMapper,
            PostLikeMapper postLikeMapper,
            FavoriteItemMapper favoriteItemMapper) {
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.roleService = roleService;
        this.postMapper = postMapper;
        this.postLikeMapper = postLikeMapper;
        this.favoriteItemMapper = favoriteItemMapper;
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
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setStatus(0);
        this.save(user);
        return user.getId();
    }

    @Override
    public String login(LoginRequest request) {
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
        return jwtUtil.generateToken(user.getUsername(), Map.of("uid", user.getId()));
    }

    @Override
    public UserProfileResponse getProfile(String username) {
        User user = this.getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .intro(user.getIntro())
                .gender(user.getGender())
                .birthday(user.getBirthday())
                .status(user.getStatus())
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
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .intro(user.getIntro())
                .gender(user.getGender())
                .birthday(user.getBirthday())
                .status(user.getStatus())
                .build();
    }

    @Override
    public UserProfileResponse updateProfile(String username, UpdateProfileRequest request) {
        User user = this.getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND);
        }
        
        // 更新字段（只更新非空字段）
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
        if (StringUtils.hasText(request.getPhone())) {
            user.setPhone(request.getPhone());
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
        
        this.updateById(user);
        return getProfile(username);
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
        
        return UserHomePageResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .intro(user.getIntro())
                .gender(user.getGender())
                .birthday(user.getBirthday())
                .tags(user.getTags())
                .createdAt(user.getCreatedAt())
                .postCount(postCount)
                .likeCount(likeCount)
                .favoriteCount(favoriteCount)
                .followerCount(followerCount)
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
        
        // 加载用户角色和权限
        List<String> roleCodes = roleService.getUserRoleCodes(user.getId());
        List<String> permissions = roleService.getUserPermissions(user.getId());
        
        List<SimpleGrantedAuthority> authorities = roleCodes.stream()
                .map(code -> new SimpleGrantedAuthority("ROLE_" + code))
                .collect(Collectors.toList());
        authorities.addAll(permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList()));
        
        // 如果没有角色，默认给USER角色
        if (authorities.isEmpty()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        }
        
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPasswordHash(),
                authorities
        );
    }
}

