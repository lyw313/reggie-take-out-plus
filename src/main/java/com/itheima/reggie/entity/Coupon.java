package com.itheima.reggie.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券实体类
 */
@Data
@TableName("coupon")
public class Coupon implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 优惠券名称
     */
    private String name;

    /**
     * 优惠券类型：1-满减券，2-折扣券
     */
    private Integer couponType;

    /**
     * 满减门槛金额（仅满减券使用）
     */
    private BigDecimal fullMoney;

    /**
     * 减免金额（仅满减券使用）
     */
    private BigDecimal reduceMoney;

    /**
     * 折扣率（仅折扣券使用，如0.8表示8折）
     */
    private BigDecimal discount;

    /**
     * 有效期天数
     */
    private Integer validDay;

    /**
     * 库存数量
     */
    private Integer stock;

    /**
     * 状态：0-停用，1-启用
     */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(fill = FieldFill.INSERT)
    private Long createUser;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updateUser;
}
