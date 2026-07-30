package com.itheima.reggie.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * Orders 的 DTO，包含订单明细和统计字段，供前端使用
 */
@Data
public class OrdersDto extends Orders implements Serializable {

    private static final long serialVersionUID = 1L;

    // 订单明细
    private List<OrderDetail> orderDetails;

    // 菜品总数
    private Integer sumNum;

}

