package com.itheima.reggie.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.reggie.dto.ChatMessageDTO;
import com.itheima.reggie.entity.ChatMessage;
import com.itheima.reggie.mapper.ChatMessageMapper;
import com.itheima.reggie.service.ChatMessageService;
import com.itheima.reggie.vo.ChatMessageVO;
import com.itheima.reggie.websocket.ChatWebSocketHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class ChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    @Autowired
    private ChatWebSocketHandler webSocketHandler;

    @Override
    public ChatMessageVO sendMessage(Long senderId, Integer senderType, ChatMessageDTO dto) {
        // 1. 保存消息到数据库
        ChatMessage message = new ChatMessage();
        message.setSessionId(dto.getSessionId());
        message.setSenderType(senderType);
        message.setSenderId(senderId);
        message.setContent(dto.getContent());
        message.setMsgType(dto.getMsgType() != null ? dto.getMsgType() : 0);
        message.setIsRead(0);
        message.setCreateTime(LocalDateTime.now());
        // 打印所有字段
        System.out.println("=== ChatMessage 对象 ===");
        System.out.println("id: " + message.getId());
        System.out.println("sessionId: " + message.getSessionId());
        System.out.println("senderType: " + message.getSenderType());
        System.out.println("senderId: " + message.getSenderId());
        System.out.println("content: " + message.getContent());
        System.out.println("msgType: " + message.getMsgType());
        System.out.println("isRead: " + message.getIsRead());
        System.out.println("createTime: " + message.getCreateTime());

        // 尝试用 mapper 直接插入
        chatMessageMapper.insert(message);
        // 或者 save(message);

        System.out.println("插入后 id: " + message.getId());

        // 2. 通过 WebSocket 推送给会话参与者
        webSocketHandler.sendMessageToSession(dto.getSessionId(), message);

        // 3. 返回VO（重新查询获取完整信息）
        List<ChatMessageVO> messages = chatMessageMapper.selectMessagesBySession(dto.getSessionId());
        return messages.stream()
                .filter(m -> m.getId().equals(message.getId()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<ChatMessageVO> getMessages(Long sessionId) {
        return chatMessageMapper.selectMessagesBySession(sessionId);
    }

    @Override
    public boolean markRead(Long sessionId, Integer senderType) {
        // 标记对方发送的消息为已读
        // 如果我是用户(senderType=0)，就把客服(senderType=1)发的消息标记已读
        int oppositeType = senderType == 0 ? 1 : 0;
        return chatMessageMapper.markAsRead(sessionId, oppositeType) >= 0;
    }

    @Override
    public int getUnreadCount(Long sessionId, Integer senderType) {
        // 统计对方发送的未读消息
        int oppositeType = senderType == 0 ? 1 : 0;
        return chatMessageMapper.countUnread(sessionId, oppositeType);
    }
}