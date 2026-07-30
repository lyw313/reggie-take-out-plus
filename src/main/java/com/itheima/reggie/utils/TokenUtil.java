package com.itheima.reggie.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class TokenUtil {

    @Autowired
    private RedisTemplate redisTemplate;

    // Token 前缀，用于区分不同类型
    private static final String USER_TOKEN_PREFIX = "reggie:user:token:";
    private static final String EMPLOYEE_TOKEN_PREFIX = "reggie:employee:token:";

    // Token 有效期：24小时
    private static final long TOKEN_EXPIRE_HOURS = 24;

    /**
     * 生成用户端 Token
     */
    public String generateUserToken(Long userId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        String key = USER_TOKEN_PREFIX + token;
        redisTemplate.opsForValue().set(key, userId, TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);
        return token;
    }

    /**
     * 生成员工端 Token
     */
    public String generateEmployeeToken(Long empId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        String key = EMPLOYEE_TOKEN_PREFIX + token;
        redisTemplate.opsForValue().set(key, empId, TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);
        return token;
    }

    /**
     * 获取用户ID
     */
    public Long getUserId(String token) {
        String key = USER_TOKEN_PREFIX + token;
        Object userId = redisTemplate.opsForValue().get(key);
        return userId != null ? Long.valueOf(userId.toString()) : null;
    }

    /**
     * 获取员工ID
     */
    public Long getEmployeeId(String token) {
        String key = EMPLOYEE_TOKEN_PREFIX + token;
        Object empId = redisTemplate.opsForValue().get(key);
        return empId != null ? Long.valueOf(empId.toString()) : null;
    }

    /**
     * 刷新 Token 有效期
     */
    public void refreshToken(String token, boolean isEmployee) {
        String prefix = isEmployee ? EMPLOYEE_TOKEN_PREFIX : USER_TOKEN_PREFIX;
        String key = prefix + token;
        redisTemplate.expire(key, TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);
    }

    /**
     * 删除 Token（退出登录）
     */
    public void removeToken(String token, boolean isEmployee) {
        String prefix = isEmployee ? EMPLOYEE_TOKEN_PREFIX : USER_TOKEN_PREFIX;
        redisTemplate.delete(prefix + token);
    }

    /**
     * 验证 Token 是否有效
     */
    public boolean validateToken(String token, boolean isEmployee) {
        String prefix = isEmployee ? EMPLOYEE_TOKEN_PREFIX : USER_TOKEN_PREFIX;
        return Boolean.TRUE.equals(redisTemplate.hasKey(prefix + token));
    }
}