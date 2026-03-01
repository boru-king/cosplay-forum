package com.cosforum.util;

import com.cosforum.entity.OpLog;
import com.cosforum.mapper.OpLogMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志工具类
 */
@Component
public class OpLogUtil {

    private final OpLogMapper opLogMapper;
    private final ObjectMapper objectMapper;

    public OpLogUtil(OpLogMapper opLogMapper, ObjectMapper objectMapper) {
        this.opLogMapper = opLogMapper;
        this.objectMapper = objectMapper;
    }

    /**
     * 记录操作日志
     */
    public void log(Long userId, String action, Map<String, Object> detail) {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                    .getRequest();
            
            OpLog opLog = new OpLog();
            opLog.setUserId(userId);
            opLog.setAction(action);
            opLog.setIp(getClientIp(request));
            opLog.setUa(request.getHeader("User-Agent"));
            
            if (detail != null && !detail.isEmpty()) {
                opLog.setDetail(objectMapper.writeValueAsString(detail));
            }
            
            opLogMapper.insert(opLog);
        } catch (Exception e) {
            // 日志记录失败不影响主流程
            e.printStackTrace();
        }
    }

    /**
     * 记录操作日志（简化版）
     */
    public void log(Long userId, String action) {
        log(userId, action, null);
    }

    /**
     * 记录操作日志（带单个详情）
     */
    public void log(Long userId, String action, String key, Object value) {
        Map<String, Object> detail = new HashMap<>();
        detail.put(key, value);
        log(userId, action, detail);
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty()) {
            // 代理链取第一个真实IP
            int comma = ip.indexOf(',');
            if (comma > 0) {
                ip = ip.substring(0, comma).trim();
            }
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip;
    }
}
