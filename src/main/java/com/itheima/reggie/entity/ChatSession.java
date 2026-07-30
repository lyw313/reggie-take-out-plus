package com.itheima.reggie.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("chat_session")
public class ChatSession {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 店铺ID（直接关联店铺，不需要客服ID） */
    private Long storeId;

    /** 状态: 0-进行中 1-已关闭 */
    private Integer status;

    /** 会话标题 */
    private String title;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    private LocalDateTime closeTime;

    @TableLogic
    private Integer isDeleted;
}