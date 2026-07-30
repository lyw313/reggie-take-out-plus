package com.itheima.reggie.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DishComment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 所属订单评价ID */
    private Long commentId;

    /** 菜品ID */
    private Long dishId;

    /** 菜品评分 */
    private BigDecimal dishScore;

    /** 菜品评价内容 */
    private String dishContent;

    private LocalDateTime createTime;
}