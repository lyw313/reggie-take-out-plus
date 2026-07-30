package com.itheima.reggie.websocket;

import com.itheima.reggie.common.BaseContext;

import com.itheima.reggie.utils.TokenUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Slf4j
@Component
public class ChatHandshakeInterceptor implements HandshakeInterceptor {

    @Autowired
    private TokenUtil tokenUtil;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {

        if (request instanceof ServletServerHttpRequest) {
            HttpServletRequest servletRequest = ((ServletServerHttpRequest) request).getServletRequest();

            String token = servletRequest.getParameter("token");
            String type = servletRequest.getParameter("type"); // "user" 或 "admin"
            String sessionId = servletRequest.getParameter("sessionId"); // 聊天会话ID

            if (token == null || token.isEmpty()) {
                log.warn("缺少 token");
                return false;
            }

            try {
                if ("user".equals(type)) {
                    Long userId = tokenUtil.getUserId(token);
                    if (userId != null) {
                        attributes.put("userId", userId);
                        if (sessionId != null) {
                            attributes.put("chatSessionId", Long.valueOf(sessionId));
                        }
                        log.info("用户 {} 握手成功", userId);
                        return true;
                    }

                } else if ("admin".equals(type)) {
                    Long empId = tokenUtil.getEmployeeId(token);
                    if (empId != null) {
                        attributes.put("adminId", empId);
                        if (sessionId != null) {
                            attributes.put("chatSessionId", Long.valueOf(sessionId));
                        }
                        log.info("客服 {} 握手成功", empId);
                        return true;
                    }
                }

            } catch (Exception e) {
                log.error("token 校验失败: {}", e.getMessage());
                return false;
            }
        }

        return false;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        BaseContext.removeCurrentId();
    }
}