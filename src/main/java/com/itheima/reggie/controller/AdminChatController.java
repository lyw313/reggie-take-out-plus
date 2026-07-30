package com.itheima.reggie.controller;

import com.itheima.reggie.common.BaseContext;
import com.itheima.reggie.common.R;
import com.itheima.reggie.dto.ChatMessageDTO;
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
@RequestMapping("/admin/chat")
public class AdminChatController {

    @Autowired
    private ChatSessionService chatSessionService;

    @Autowired
    private ChatMessageService chatMessageService;

    /**
     * 获取店铺的所有进行中会话
     */
    @GetMapping("/sessions")
    public R<List<ChatSessionVO>> getStoreSessions(@RequestParam Long storeId) {
        List<ChatSessionVO> list = chatSessionService.getStoreSessions(storeId);
        return R.success(list);
    }

    @GetMapping("/message/{sessionId}")
    public R<List<ChatMessageVO>> getMessages(@PathVariable Long sessionId) {
        List<ChatMessageVO> messages = chatMessageService.getMessages(sessionId);
        chatMessageService.markRead(sessionId, 1); // 标记用户发的消息为已读
        return R.success(messages);
    }

    @PostMapping("/message/send")
    public R<ChatMessageVO> sendMessage(@RequestBody ChatMessageDTO dto) {
        Long adminId = BaseContext.getCurrentId();
        ChatMessageVO message = chatMessageService.sendMessage(adminId, 1, dto);
        return R.success(message);
    }

    @PostMapping("/close/{sessionId}")
    public R<String> closeSession(@PathVariable Long sessionId) {
        chatSessionService.closeSession(sessionId);
        return R.success("会话已关闭");
    }
}