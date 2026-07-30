package com.itheima.reggie.dto;

import lombok.Data;

@Data
public class ChatMessageDTO {
    private Long sessionId;
    private String content;
    private Integer msgType; // 0-文本 1-图片
}