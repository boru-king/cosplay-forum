package com.cosforum.config;

import com.cosforum.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(@Lazy JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:5173", "http://127.0.0.1:5173"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/posts", "/api/posts/**").permitAll() // GET 请求允许匿名
                        .requestMatchers(HttpMethod.GET, "/api/comments/**").permitAll() // GET 评论允许匿名
                        .requestMatchers(HttpMethod.GET, "/api/topics", "/api/topics/**").permitAll() // GET 话题允许匿名
                        .requestMatchers(HttpMethod.GET, "/api/follows/followers/**", "/api/follows/following/**", "/api/follows/stats/**").permitAll()
                        // 收藏夹相关配置
                        .requestMatchers("/api/favorites/folders/default").authenticated() // 默认收藏夹需要登录
                        .requestMatchers(HttpMethod.GET, "/api/favorites/folders").authenticated() // 我的收藏夹列表需要登录
                        .requestMatchers(HttpMethod.GET, "/api/favorites/folders/user/**").permitAll() // 查看他人收藏夹允许匿名
                        .requestMatchers(HttpMethod.GET, "/api/favorites/folders/**").permitAll() // 查看特定收藏夹允许匿名
                        // 搜索相关配置
                        .requestMatchers(HttpMethod.GET, "/api/search/**").permitAll() // 搜索历史/热门搜索允许匿名
                        .requestMatchers(
                                "/api/auth/**",
                                "/api/tags/**",
                                "/api/upload",
                                "/api/appeals/account",  // 账号申诉（无需登录）
                                "/api/test/**",  // 测试工具（仅开发环境）
                                "/uploads/**",
                                "/v3/api-docs/**",
                                "/swagger-ui.html",
                                "/swagger-ui/**"
                        ).permitAll()
                        .anyRequest().authenticated() // POST/PUT/DELETE 需要认证
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
