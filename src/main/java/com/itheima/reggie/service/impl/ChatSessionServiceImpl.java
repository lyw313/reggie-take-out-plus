package com.itheima.reggie.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.reggie.dto.ChatMessageDTO;
import com.itheima.reggie.dto.CreateSessionDTO;
import com.itheima.reggie.entity.ChatSession;
import com.itheima.reggie.mapper.ChatSessionMapper;
import com.itheima.reggie.service.ChatMessageService;
import com.itheima.reggie.service.ChatSessionService;
import com.itheima.reggie.vo.ChatSessionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class ChatSessionServiceImpl extends ServiceImpl<ChatSessionMapper, ChatSession> implements ChatSessionService {

    @Autowired
    private ChatSessionMapper chatSessionMapper;

    @Autowired
    private ChatMessageService chatMessageService;

    @Override
    @Transactional
    public ChatSessionVO getOrCreateSession(Long userId, CreateSessionDTO dto) {
        // 1. 检查是否已有进行中的会话
        ChatSession existing = chatSessionMapper.selectActiveSession(userId, dto.getStoreId());
        if (existing != null) {
            List<ChatSessionVO> sessions = chatSessionMapper.selectUserSessions(userId);
            return sessions.stream()
                    .filter(s -> s.getId().equals(existing.getId()))
                    .findFirst()
                    .orElse(null);
        }

        // 2. 创建新会话
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setStoreId(dto.getStoreId());
        session.setStatus(0); // 直接进行中
        session.setTitle(dto.getInitialMessage() != null ?
                dto.getInitialMessage().substring(0, Math.min(20, dto.getInitialMessage().length())) + "..." : "新咨询");
        session.setCreateTime(LocalDateTime.now());
        session.setUpdateTime(LocalDateTime.now());
        save(session);

        // 3. 保存初始消息
        if (dto.getInitialMessage() != null && !dto.getInitialMessage().trim().isEmpty()) {
            ChatMessageDTO messageDTO = new ChatMessageDTO();
            messageDTO.setSessionId(session.getId());
            messageDTO.setContent(dto.getInitialMessage());
            messageDTO.setMsgType(0);
            chatMessageService.sendMessage(userId, 0, messageDTO);
        }

        // 4. 返回会话VO
        List<ChatSessionVO> sessions = chatSessionMapper.selectUserSessions(userId);
        return sessions.stream()
                .filter(s -> s.getId().equals(session.getId()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<ChatSessionVO> getUserSessions(Long userId) {
        return chatSessionMapper.selectUserSessions(userId);
    }

    @Override
    public List<ChatSessionVO> getStoreSessions(Long storeId) {
        return chatSessionMapper.selectStoreSessions(storeId);
    }

    @Override
    public boolean closeSession(Long sessionId) {
        return chatSessionMapper.closeSession(sessionId) > 0;
    }
}