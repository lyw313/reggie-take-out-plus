package com.itheima.reggie.controller;

import com.itheima.reggie.common.BaseContext;
import com.itheima.reggie.common.R;
import com.itheima.reggie.dto.ChatMessageDTO;
import com.itheima.reggie.dto.CreateSessionDTO;
import com.itheima.reggie.service.ChatMessageService;
import com.itheima.reggie.service.ChatSessionService;
import com.itheima.reggie.vo.ChatMessageVO;
import com.itheima.reggie.vo.ChatSessionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/chat")
public class ChatController {

    @Autowired
    private ChatSessionService chatSessionService;

    @Autowired
    private ChatMessageService chatMessageService;

    /**
     * 进入店铺页面时调用：获取或创建会话
     */
    @PostMapping("/session")
    public R<ChatSessionVO> getOrCreateSession(@RequestBody CreateSessionDTO dto) {
        Long userId = BaseContext.getCurrentId();
        ChatSessionVO session = chatSessionService.getOrCreateSession(userId, dto);
        return R.success(session);
    }

    @GetMapping("/sessions")
    public R<List<ChatSessionVO>> getMySessions() {
        Long userId = BaseContext.getCurrentId();
        List<ChatSessionVO> list = chatSessionService.getUserSessions(userId);
        return R.success(list);
    }

    @GetMapping("/message/{sessionId}")
    public R<List<ChatMessageVO>> getMessages(@PathVariable Long sessionId) {
        List<ChatMessageVO> messages = chatMessageService.getMessages(sessionId);
        chatMessageService.markRead(sessionId, 0); // 标记客服发的消息为已读
        return R.success(messages);
    }

    @PostMapping("/message/send")
    public R<ChatMessageVO> sendMessage(@RequestBody ChatMessageDTO dto) {
        Long userId = BaseContext.getCurrentId();
        ChatMessageVO message = chatMessageService.sendMessage(userId, 0, dto);
        return R.success(message);
    }

    @PostMapping("/close/{sessionId}")
    public R<String> closeSession(@PathVariable Long sessionId) {
        chatSessionService.closeSession(sessionId);
        return R.success("会话已关闭");
    }
}