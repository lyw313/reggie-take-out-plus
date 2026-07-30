package com.itheima.reggie.websocket;

import com.alibaba.fastjson.JSON;
import com.itheima.reggie.entity.ChatMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    // 用户连接: userId -> WebSocketSession
    private static final Map<Long, WebSocketSession> userSessionMap = new ConcurrentHashMap<>();

    // 客服连接: employeeId -> WebSocketSession（店铺员工）
    private static final Map<Long, WebSocketSession> adminSessionMap = new ConcurrentHashMap<>();

    // 聊天室: sessionId -> {wsSessionId -> WebSocketSession}
    private static final Map<Long, Map<String, WebSocketSession>> chatRoomMap = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = getLongAttribute(session, "userId");
        Long adminId = getLongAttribute(session, "adminId");
        Long chatSessionId = getLongAttribute(session, "chatSessionId");

        if (userId != null) {
            userSessionMap.put(userId, session);
            log.info("用户 {} 已连接", userId);
        }
        if (adminId != null) {
            adminSessionMap.put(adminId, session);
            log.info("客服 {} 已连接", adminId);
        }
        if (chatSessionId != null) {
            chatRoomMap.computeIfAbsent(chatSessionId, k -> new ConcurrentHashMap<>())
                    .put(session.getId(), session);
            log.info("加入聊天室: sessionId={}", chatSessionId);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        log.debug("收到消息: {}", payload);

        try {
            Map<String, Object> msg = JSON.parseObject(payload, Map.class);
            String type = (String) msg.get("type");

            switch (type) {
                case "TYPING":
                    // 正在输入，广播给对方
                    Long sessionId = getLongAttribute(session, "chatSessionId");
                    broadcastToSession(sessionId, msg, session.getId());
                    break;
                case "READ":
                    // 已读回执
                    Long sid = getLongAttribute(session, "chatSessionId");
                    broadcastToSession(sid, msg, session.getId());
                    break;
                case "PING":
                    session.sendMessage(new TextMessage("{\"type\":\"PONG\"}"));
                    break;
            }
        } catch (Exception e) {
            log.error("处理消息失败: {}", e.getMessage());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long userId = getLongAttribute(session, "userId");
        Long adminId = getLongAttribute(session, "adminId");

        if (userId != null) {
            userSessionMap.remove(userId);
            log.info("用户 {} 断开", userId);
        }
        if (adminId != null) {
            adminSessionMap.remove(adminId);
            log.info("客服 {} 断开", adminId);
        }

        chatRoomMap.values().forEach(room -> room.remove(session.getId()));
    }

    /**
     * 发送聊天消息到会话
     */
    public void sendMessageToSession(Long sessionId, ChatMessage message) {
        Map<String, Object> dto = new ConcurrentHashMap<>();
        dto.put("type", "CHAT");
        dto.put("sessionId", sessionId);
        dto.put("senderType", message.getSenderType());
        dto.put("senderId", message.getSenderId());
        dto.put("content", message.getContent());
        dto.put("msgType", message.getMsgType());
        dto.put("messageId", message.getId());
        dto.put("timestamp", LocalDateTime.now().toString());

        broadcastToSession(sessionId, dto, null);
    }

    private void broadcastToSession(Long sessionId, Map<String, Object> message, String excludeSessionId) {
        Map<String, WebSocketSession> room = chatRoomMap.get(sessionId);
        if (room == null) return;

        String msgStr = JSON.toJSONString(message);
        room.values().forEach(session -> {
            if (excludeSessionId != null && excludeSessionId.equals(session.getId())) {
                return;
            }
            try {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(msgStr));
                }
            } catch (IOException e) {
                log.error("发送失败: {}", e.getMessage());
            }
        });
    }

    /**
     * 给店铺所有在线客服发通知（新用户咨询）
     */
    public void notifyStore(Long storeId, String message) {
        // 这里简化处理，实际可以通过 storeId 查到所有员工ID再通知
        // 或者前端客服页面一打开就连接 WebSocket，自动接收该店铺的消息
    }

    private Long getLongAttribute(WebSocketSession session, String name) {
        Object value = session.getAttributes().get(name);
        if (value == null) return null;
        if (value instanceof Long) return (Long) value;
        try {
            return Long.valueOf(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}