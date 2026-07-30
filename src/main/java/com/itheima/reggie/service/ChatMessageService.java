package com.itheima.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.reggie.dto.ChatMessageDTO;
import com.itheima.reggie.entity.ChatMessage;
import com.itheima.reggie.vo.ChatMessageVO;

import java.util.List;

/**
 * 消息Service
 */
public interface ChatMessageService extends IService<ChatMessage> {

    /**
     * 发送消息
     * @param senderId 发送者ID
     * @param senderType 发送者类型: 0-用户 1-客服
     * @param dto 消息DTO
     * @return 消息VO
     */
    ChatMessageVO sendMessage(Long senderId, Integer senderType, ChatMessageDTO dto);

    /**
     * 获取会话消息列表
     * @param sessionId 会话ID
     * @return 消息VO列表
     */
    List<ChatMessageVO> getMessages(Long sessionId);

    /**
     * 标记消息为已读
     * @param sessionId 会话ID
     * @param senderType 当前用户类型（标记对方发的消息为已读）
     * @return 是否成功
     */
    boolean markRead(Long sessionId, Integer senderType);

    /**
     * 获取未读消息数
     * @param sessionId 会话ID
     * @param senderType 当前用户类型
     * @return 未读数量
     */
    int getUnreadCount(Long sessionId, Integer senderType);
}