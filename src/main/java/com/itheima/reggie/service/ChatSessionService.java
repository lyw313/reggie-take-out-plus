package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.dto.CreateSessionDTO;
import com.itheima.reggie.entity.ChatSession;
import com.itheima.reggie.vo.ChatSessionVO;

import java.util.List;

public interface ChatSessionService extends IService<ChatSession> {

    /**
     * 获取或创建会话
     */
    ChatSessionVO getOrCreateSession(Long userId, CreateSessionDTO dto);

    /**
     * 获取用户会话列表
     */
    List<ChatSessionVO> getUserSessions(Long userId);

    /**
     * 获取店铺会话列表
     */
    List<ChatSessionVO> getStoreSessions(Long storeId);

    /**
     * 关闭会话
     */
    boolean closeSession(Long sessionId);
}