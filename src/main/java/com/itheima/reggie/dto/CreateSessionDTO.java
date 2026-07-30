package com.itheima.reggie.dto;

import lombok.Data;

@Data
public class CreateSessionDTO {
    /** 店铺ID */
    private Long storeId;

    /** 初始消息 */
    private String initialMessage;
}