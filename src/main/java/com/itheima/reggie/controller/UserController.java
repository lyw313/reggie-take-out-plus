package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.reggie.common.R;
import com.itheima.reggie.entity.User;
import com.itheima.reggie.service.UserService;
import com.itheima.reggie.utils.SMSUtils;
import com.itheima.reggie.utils.TokenUtil;
import com.itheima.reggie.utils.ValidateCodeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private TokenUtil tokenUtil;

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 发送手机短信验证码 - 改造为 Redis 存储
     */
    @PostMapping("/sendMsg")
    public R<String> sendMsg(@RequestBody User user) {
        String phone = user.getPhone();

        if (StringUtils.isEmpty(phone)) {
            return R.error("手机号不能为空");
        }

        // 生成随机的4位验证码
        String code = ValidateCodeUtils.generateValidateCode(4).toString();
        log.info("向 {} 发送验证码：{}", phone, code);

        // 调用阿里云提供的短信服务API完成发送短信
        // SMSUtils.sendMessage("瑞吉外卖","",phone,code);

        // 将验证码保存到 Redis，有效期 5 分钟（替代 Session）
        redisTemplate.opsForValue().set("reggie:sms:code:" + phone, code, 5, TimeUnit.MINUTES);

        return R.success("手机验证码短信发送成功");
    }

    /**
     * 用户登录 - 改造为 Redis Token
     */
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody Map<String, String> map) {
        log.info("用户登录参数：{}", map);

        String phone = map.get("phone");
        String code = map.get("code");

        if (phone == null || code == null) {
            return R.error("手机号或验证码不能为空");
        }

        // 从 Redis 获取验证码（替代 Session）
        String cacheCode = redisTemplate.opsForValue().get("reggie:sms:code:" + phone);

        // 验证码比对
        if (cacheCode == null || !cacheCode.equals(code)) {
            return R.error("验证码错误或已过期");
        }

        // 查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, phone);
        User user = userService.getOne(queryWrapper);

        // 新用户自动注册
        if (user == null) {
            user = new User();
            user.setPhone(phone);
            user.setStatus(1);
            userService.save(user);
        }

        // 生成 Token 存入 Redis（替代 Session）
        String token = tokenUtil.generateUserToken(user.getId());

        // 登录成功后删除验证码（防止重复使用）
        redisTemplate.delete("reggie:sms:code:" + phone);

        // 返回 Token 和用户信息
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("id", user.getId());
        result.put("phone", user.getPhone());

        log.info("用户登录成功，id：{}，token：{}", user.getId(), token);
        return R.success(result);
    }

    /**
     * 前端检查登录状态 - 改造为从 Token 判断
     */
    @GetMapping("/status")
    public R<Long> status(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        String token = extractToken(authHeader);
        if (token != null && tokenUtil.validateToken(token, false)) {
            Long userId = tokenUtil.getUserId(token);
            return R.success(userId);
        }
        return R.error("NOTLOGIN");
    }

    /**
     * 移动端用户退出登录 - 改造为删除 Redis Token
     */
    @PostMapping("/loginout")
    public R<String> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        String token = extractToken(authHeader);
        if (token != null) {
            tokenUtil.removeToken(token, false);
            log.info("用户退出登录，token：{}", token);
        }
        return R.success("退出成功");
    }

    /**
     * 从 Authorization Header 中提取 Token
     */
    private String extractToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
}